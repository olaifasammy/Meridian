package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.game.MeridianUiState
import com.example.game.TransportMode
import com.example.game.UnitStatus
import com.example.game.WorldCatalog
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SignalEmerald
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

class GlobeMapController {
    internal var webView: WebView? = null
    internal var isReady: Boolean = false
    internal var pendingFlyTo: Triple<Double, Double, Double>? = null

    fun flyTo(lon: Double, lat: Double, zoom: Double = 7.0) {
        val view = webView
        if (view == null || !isReady) {
            pendingFlyTo = Triple(lon, lat, zoom)
            return
        }
        view.post {
            view.evaluateJavascript("window.flyToLocation($lon, $lat, $zoom);", null)
        }
    }

    fun resetGlobe() {
        webView?.post {
            webView?.evaluateJavascript("window.resetGlobeView();", null)
        }
    }

    fun setStyleKey(styleKey: String) {
        webView?.post {
            webView?.evaluateJavascript("window.setMapStyle('$styleKey');", null)
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MeridianGlobeWebView(
    uiState: MeridianUiState,
    controller: GlobeMapController,
    onUnitClicked: (String) -> Unit,
    onZoomChanged: (Double) -> Unit,
    onRendererCrashed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var mapLoaded by remember { mutableStateOf(false) }
    var lastPushMs by remember { mutableLongStateOf(0L) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var failed by remember { mutableStateOf(false) }

    val unitClickState by rememberUpdatedState(onUnitClicked)
    val zoomState by rememberUpdatedState(onZoomChanged)
    val failState by rememberUpdatedState(onRendererCrashed)
    val latestUiState by rememberUpdatedState(uiState)

    // Pre-read HTML asset and serve with HTTPS base URL to avoid file:// CORS & tile blocking
    val htmlContent = remember(context) {
        runCatching {
            context.assets.open("meridian_globe.html").bufferedReader().use { it.readText() }
        }.getOrNull()
    }

    // Watchdog: if external tile/map engine doesn't signal ready within 15s, fall back cleanly
    LaunchedEffect(mapLoaded, failed) {
        if (!mapLoaded && !failed) {
            delay(15000L)
            if (!mapLoaded && !failed) {
                failed = true
                failState()
            }
        }
    }

    // Throttle live state pushes to ~1s, and push immediately on division switch
    LaunchedEffect(
        uiState.activeDivision,
        uiState.fleet,
        uiState.floatingPayouts,
        uiState.selectedUnitId,
        mapLoaded,
    ) {
        if (!mapLoaded || failed) return@LaunchedEffect
        val now = System.currentTimeMillis()
        if (now - lastPushMs < 950L) return@LaunchedEffect
        lastPushMs = now
        val view = webViewRef ?: return@LaunchedEffect
        val escaped = JSONObject.quote(buildMapStateJson(uiState))
        view.evaluateJavascript("window.updateMeridianState($escaped);", null)
    }

    LaunchedEffect(uiState.activeDivision, mapLoaded) {
        if (!mapLoaded || failed) return@LaunchedEffect
        val view = webViewRef ?: return@LaunchedEffect
        lastPushMs = System.currentTimeMillis()
        val escaped = JSONObject.quote(buildMapStateJson(uiState))
        view.evaluateJavascript("window.updateMeridianState($escaped);", null)
    }

    DisposableEffect(Unit) {
        onDispose {
            controller.isReady = false
            controller.webView = null
            runCatching { webViewRef?.destroy() }
            webViewRef = null
        }
    }

    Box(modifier = modifier.background(ObsidianCanvas)) {
        if (!failed && htmlContent != null) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        setBackgroundColor(AndroidColor.parseColor("#060A12"))
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                        settings.userAgentString = "MeridianLogisticsSim/1.0 (Android)"
                        settings.setSupportZoom(false)
                        webChromeClient = WebChromeClient()
                        webViewClient = object : WebViewClient() {
                            override fun onRenderProcessGone(
                                view: WebView?,
                                detail: RenderProcessGoneDetail?,
                            ): Boolean {
                                failed = true
                                controller.isReady = false
                                controller.webView = null
                                runCatching { view?.destroy() }
                                webViewRef = null
                                failState()
                                return true
                            }
                        }
                        addJavascriptInterface(
                            object {
                                @JavascriptInterface
                                fun onMapReady() {
                                    post {
                                        mapLoaded = true
                                        controller.isReady = true
                                        lastPushMs = System.currentTimeMillis()
                                        val escaped = JSONObject.quote(buildMapStateJson(latestUiState))
                                        evaluateJavascript("window.updateMeridianState($escaped);", null)
                                        controller.pendingFlyTo?.let { (lon, lat, zoom) ->
                                            controller.pendingFlyTo = null
                                            evaluateJavascript("window.flyToLocation($lon, $lat, $zoom);", null)
                                        }
                                    }
                                }

                                @JavascriptInterface
                                fun onMapError(message: String) {
                                    post {
                                        controller.isReady = false
                                        failed = true
                                        failState()
                                    }
                                }

                                @JavascriptInterface
                                fun onUnitClick(unitId: String) {
                                    post { unitClickState(unitId) }
                                }

                                @JavascriptInterface
                                fun onZoomChanged(zoom: Double) {
                                    post { zoomState(zoom) }
                                }
                            },
                            "MeridianBridge",
                        )
                        loadDataWithBaseURL(
                            "https://meridian.local/",
                            htmlContent,
                            "text/html",
                            "UTF-8",
                            null,
                        )
                        webViewRef = this
                        controller.webView = this
                    }
                },
            )
        }

        AnimatedVisibility(
            visible = !mapLoaded && !failed,
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianCanvas),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircularProgressIndicator(
                        color = uiState.activeDivision.accent,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(30.dp),
                    )
                    Text(
                        text = "LOADING LIVE GPS MAP",
                        style = MonoSmall.copy(color = InkSecondary),
                    )
                    Text(
                        text = "Syncing real-world roads & satellite tiles",
                        style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary.copy(alpha = 0.7f)),
                    )
                }
            }
        }
    }
}

private fun buildMapStateJson(state: MeridianUiState): String {
    val root = JSONObject()
    val hubsArr = JSONArray()
    WorldCatalog.hubs.forEach { hub ->
        hubsArr.put(
            JSONObject().apply {
                put("code", hub.code)
                put("lat", hub.lat)
                put("lon", hub.lon)
            },
        )
    }
    root.put("hubs", hubsArr)

    val unitsArr = JSONArray()
    state.divisionFleet.forEach { u ->
        val hub = WorldCatalog.hubsByCode[u.currentHubCode]
        val colorHex = when (u.mode) {
            TransportMode.ROAD -> "#F5A623"
            TransportMode.SEA -> "#29B6F6"
            TransportMode.AIR -> "#10D98D"
        }
        unitsArr.put(
            JSONObject().apply {
                put("id", u.id)
                put("callsign", u.callsign)
                put("mode", u.mode.name)
                put("status", u.status.name)
                put("color", colorHex)
                put("lat", hub?.lat ?: 51.92)
                put("lon", hub?.lon ?: 4.48)
                put("selected", u.id == state.selectedUnitId)
                put("active", u.status == UnitStatus.EN_ROUTE || u.status == UnitStatus.DELAYED)
                u.assignment?.let { asg ->
                    put("origin", asg.originCode)
                    put("dest", asg.destCode)
                    put("progress", asg.progress.toDouble())
                }
            },
        )
    }
    root.put("units", unitsArr)

    val payoutsArr = JSONArray()
    state.floatingPayouts.forEach { fp ->
        payoutsArr.put(
            JSONObject().apply {
                put("id", fp.id)
                put("text", fp.text)
                put("lon", (fp.mapX - 0.5) * 320.0)
                put("lat", (0.52 - fp.mapY) * 140.0)
            },
        )
    }
    root.put("payouts", payoutsArr)
    return root.toString()
}
