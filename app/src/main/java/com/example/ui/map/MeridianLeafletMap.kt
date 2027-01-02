package com.example.ui.map

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.game.MeridianUiState
import com.example.game.UnitStatus
import com.example.game.WorldCatalog
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Offline-resilient Leaflet.js dispatch map using bundled local Leaflet assets
 * plus baked Blue Marble + country borders fallback underneath switchable custom tiles
 * (Dark Matter, Voyager Road, Satellite Imagery).
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MeridianLeafletMap(
    uiState: MeridianUiState,
    controller: MeridianMapController,
    onUnitSelected: (String) -> Unit,
    onHubSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var pageReady by remember { mutableStateOf(false) }

    val payloadJson = remember(
        uiState.fleet,
        uiState.unlockedHubCodes,
        uiState.hqHubCode,
        uiState.selectedUnitId,
    ) {
        buildLeafletPayload(uiState)
    }

    LaunchedEffect(pageReady, payloadJson) {
        if (pageReady) {
            webViewRef?.evaluateJavascript(
                "window.MeridianLeaflet && window.MeridianLeaflet.updateState($payloadJson);",
                null,
            )
        }
    }

    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
                setBackgroundColor(0xFF0B1628.toInt())
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = true
                settings.allowContentAccess = true
                @Suppress("DEPRECATION")
                settings.allowFileAccessFromFileURLs = true
                @Suppress("DEPRECATION")
                settings.allowUniversalAccessFromFileURLs = true
                settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                settings.cacheMode = WebSettings.LOAD_DEFAULT
                settings.userAgentString =
                    "Mozilla/5.0 (Linux; Android 13; MeridianDispatch) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
                webChromeClient = WebChromeClient()
                addJavascriptInterface(
                    object {
                        @JavascriptInterface
                        fun onUnitSelected(id: String) {
                            post { onUnitSelected(id) }
                        }

                        @JavascriptInterface
                        fun onHubSelected(code: String) {
                            post { onHubSelected(code) }
                        }

                        @JavascriptInterface
                        fun onBackToGlobe() {
                            post { controller.projection = MapProjection.GLOBE_3D }
                        }
                    },
                    "MeridianBridge",
                )
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        pageReady = true
                        val z = controller.flatZoom.toInt().coerceIn(4, 9)
                        view?.postDelayed({
                            view.evaluateJavascript(
                                "window.MeridianLeaflet && window.MeridianLeaflet.onResize(${controller.centerLat}, ${controller.centerLon}, $z); window.MeridianLeaflet && window.MeridianLeaflet.updateState($payloadJson);",
                                null,
                            )
                        }, 180L)
                    }
                }
                val html = buildInlineLeafletHtml(context.assets)
                loadDataWithBaseURL("https://meridian-dispatch.app/", html, "text/html", "UTF-8", null)
                webViewRef = this
            }
        },
        update = { view ->
            if (pageReady) {
                view.evaluateJavascript(
                    "window.MeridianLeaflet && window.MeridianLeaflet.updateState($payloadJson);",
                    null,
                )
            }
        },
    )
}

private fun buildInlineLeafletHtml(assets: android.content.res.AssetManager): String {
    val template = assets.open("leaflet_map.html").bufferedReader().use { it.readText() }
    val css = runCatching { assets.open("leaflet/leaflet.css").bufferedReader().use { it.readText() } }.getOrDefault("")
    val js = runCatching { assets.open("leaflet/leaflet.js").bufferedReader().use { it.readText() } }.getOrDefault("")
    val borders = runCatching { assets.open("country_borders.json").bufferedReader().use { it.readText() } }.getOrDefault("[]")
    return template
        .replace("/*__LEAFLET_CSS__*/", css)
        .replace("/*__LEAFLET_JS__*/", js)
        .replace("/*__BORDERS_JSON__*/ []", borders)
}

private fun buildLeafletPayload(uiState: MeridianUiState): String {
    val root = JSONObject()

    val hubsArr = JSONArray()
    for (hub in WorldCatalog.hubs) {
        hubsArr.put(
            JSONObject().apply {
                put("code", hub.code)
                put("name", hub.name)
                put("lat", hub.lat)
                put("lon", hub.lon)
                put("owned", hub.code in uiState.unlockedHubCodes)
                put("isHq", hub.code == uiState.hqHubCode)
            },
        )
    }
    root.put("hubs", hubsArr)

    val routesArr = JSONArray()
    val unitsArr = JSONArray()
    val liveryPalette = listOf(
        "#10B981", "#38BDF8", "#F59E0B", "#EF4444", "#8B5CF6", "#EC4899", "#E2E8F0", "#14B8A6",
    )
    for (unit in uiState.fleet) {
        val asg = unit.assignment ?: continue
        if (unit.status == UnitStatus.IDLE) continue
        val origin = WorldCatalog.hubsByCode[asg.originCode] ?: continue
        val dest = WorldCatalog.hubsByCode[asg.destCode] ?: continue
        val ptsArr = JSONArray()
        ptsArr.put(JSONArray().put(origin.lat).put(origin.lon))
        ptsArr.put(JSONArray().put(dest.lat).put(dest.lon))
        routesArr.put(
            JSONObject().apply {
                put("mode", unit.mode.name)
                put("points", ptsArr)
            },
        )

        val progress = (asg.traveledKm / asg.totalDistanceKm.coerceAtLeast(1.0)).coerceIn(0.0, 1.0)
        val lat = origin.lat + (dest.lat - origin.lat) * progress
        val lon = origin.lon + (dest.lon - origin.lon) * progress
        val headingDeg = bearingDeg(origin.lat, origin.lon, dest.lat, dest.lon)
        val hexColor = liveryPalette[unit.liveryIndex.coerceAtLeast(0) % liveryPalette.size]
        unitsArr.put(
            JSONObject().apply {
                put("id", unit.id)
                put("lat", lat)
                put("lon", lon)
                put("heading", headingDeg)
                put("color", hexColor)
                put("mode", unit.mode.name)
            },
        )
    }
    root.put("routes", routesArr)
    root.put("units", unitsArr)
    return root.toString()
}

private fun bearingDeg(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val phi1 = Math.toRadians(lat1)
    val phi2 = Math.toRadians(lat2)
    val dLon = Math.toRadians(lon2 - lon1)
    val y = sin(dLon) * cos(phi2)
    val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLon)
    return (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
}
