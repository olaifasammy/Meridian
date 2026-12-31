# Vehicle & Trailer Rig Scaling Pipeline (`Meridian`)

This guide documents the exact asset standards, pixel-measurement workflow, and geometric invariants required whenever new **Tractor Heads** or **Semi-Trailers** are added to the catalog. Following these rules guarantees that `ModularRigStage`, `RigHardwareOverlays` (`4×2`, `6×2`, `6×4`, `8×4`, and animated `600L / 1,000L / 1,450L` tanks), and hitched trailer couplings align seamlessly across every truck × trailer × chassis combination.

---

## 1. Required Sprite Specifications (WebP Cutouts)

Place all vehicle sprites in `app/src/main/res/drawable/` as transparent-background orthographic side-profile `.webp` files (`rig_head_<brand>.webp` and `rig_trailer_<type>.webp`).

### Tractor Heads (`rig_head_<brand>.webp`)
1. **Orientation & Base Axle Layout**:
   - Pure orthographic **side profile facing RIGHT** (front bumper on the right, fifth-wheel plate and rear frame on the left).
   - Must be rendered as a **4×2** base tractor (1 rear drive axle + 1 front steer axle). Extra axles (`6×2`, `6×4`, `8×4`) are composited dynamically at runtime by `RigHardwareOverlays.kt`.
2. **Open Fuel Bay & Split Rail**:
   - Keep a clear horizontal side fuel-tank bay (`tankStartX..tankEndX`) between the rear mudguard and the exhaust/AdBlue box or cab steps.
   - Keep a flat, uncovered horizontal steel ladder-frame rail (`railTopY..railBottomY`, empty sky above `railTopY`) between the fifth-wheel ramp and the cab back wall (`cabBackXFraction`). `8×4` chassis configurations split and telescope forward at `chassisSplitX` along this flat rail.
3. **Rearmost Tire Rule (CRITICAL)**:
   - **Never add chassis axles behind `rearWheelX`.** Any wheel placed behind the baked rear drive tire will extend into the landing-gear / side-skirt zone of hitched trailers.
   - All `6×2` (mid-lift pusher), `6×4` (twin-drive tandem), and `8×4` (telescoping heavy ballast tridem) axles deploy **forward** of `rearWheelX` (`forwardPusherAxleX` and `forwardPusherAxleX + ballastStretchRatio`).
4. **Canvas Trim**:
   - Trim transparent margins tightly so the bottom of the tires sits near `y = 0.995` (`wheelCenterY + wheelRadiusRatio ≈ 0.995`).

### Semi-Trailers (`rig_trailer_<type>.webp`)
1. **Orientation**:
   - Pure orthographic **side profile facing RIGHT** (rear doors on the LEFT, kingpin / gooseneck nose on the RIGHT).
2. **Gooseneck Cutout & Landing Gear Clearance**:
   - Leave an unobstructed transparent gooseneck undercut (`y > apronBottomY`) from the front nose (`x = 1.0`) back to `legEndX` (where landing legs or side pallet boxes begin).
   - Ensure the open apron span `(1.0 - legEndX) * trW` is wide enough (`>= 0.55 * headH`) to clear both the tractor cab (`cabBackXFraction`) and the tractor's rear drive tire (`rearTireLeftX`) simultaneously.
3. **Canvas Trim**:
   - Measure exact tire bottom (`wheelBottomY`) and front skid-plate underside (`apronBottomY`). Even if a sprite has bottom transparent padding (`wheelBottomY < 1.0`), `ModularRigStage` anchors tires to the floor via `trTopPx = floorY - trH * wheelBottomY`.

---

## 2. Exact Pixel Measurement Workflow

Python `PIL` is not installed in this container. Use ImageMagick (`identify` + `convert <file> rgba:-`) to extract exact normalized `[0..1]` pixel coordinates before editing `RigSpriteLibrary.kt`:

```bash
python3 -c '
import subprocess, glob, os

for p in sorted(glob.glob("app/src/main/res/drawable/rig_*.webp")):
    w, h = map(int, subprocess.check_output(["identify", "-format", "%w %h", p]).decode().split())
    raw = subprocess.check_output(["convert", p, "rgba:-"])
    print(os.path.basename(p), w, h, f"ar={w/h:.4f}")
'
```

### Measurements Needed per Tractor Head
1. **`rearWheelX`, `frontWheelX`, `wheelCenterY`, `wheelRadiusRatio`**:
   - Measure pixel centers of both baked wheels (`x / w`, `y / h`) and tire radius in height units (`r_px / h`).
   - Horizontal tire half-width in `headW` fraction is `tireHalfW = wheelRadiusRatio / aspectRatio`.
2. **`fifthWheelXFraction`, `fifthWheelHeightFromBottom`, `cabBackXFraction`**:
   - Scan top-edge `y / h` across `x = 0.15..0.40` to locate the flat fifth-wheel saddle top plateau (`saddleTopY`). Set `fifthWheelHeightFromBottom = 1f - saddleTopY`.
   - Set `fifthWheelXFraction` at the center of that saddle jaw plateau.
   - Scan `x = 0.40..0.65` at `y = 0.35..0.65` to find the leftmost solid edge of the sleeper cab or rear aero deflector (`cabBackXFraction`).
3. **`railTopY`, `railBottomY`, `tankStartX`, `tankEndX`, `tankTopY`, `tankBottomY`**:
   - Measure the exact pixel rectangle of the fuel tank bay so `drawFuelTankOverlay` completely masks the baked tank when downsizing (`600L`), stretching (`8×4`), or clearing room for `forwardPusherAxleX`.
4. **`forwardPusherAxleX`, `chassisSplitX`, `ballastStretchRatio`**:
   - Compute `tireDiameterW = 2f * (wheelRadiusRatio / aspectRatio)`.
   - Set `forwardPusherAxleX = rearWheelX + tireDiameterW * 1.07f` (clean mudguard gap ahead of baked rear drive tire).
   - Set `ballastStretchRatio = tireDiameterW * 1.07f`.
   - Choose `chassisSplitX` right past `forwardPusherAxleX + tireHalfW * 1.05f` on a flat open rail column where no cab or exhaust tower sits above `railTopY` (so `8×4` telescoping creates zero visual seams).
5. **Powertrain Anchors (`cabRearWallX`, `grilleX`, `grilleTopY`, `grilleBottomY`, `hoodX`, `hoodY`, `hoodW`, `hoodH`)**:
   - `cabRearWallX`: leftmost solid sheetmetal X along `y = 0.20..0.50` so `640+ HP` V8 chrome exhaust stacks hug the upper cab wall cleanly inside the trailer air gap (`<= 0.035 * headW`).
   - `grilleX`, `grilleTopY`, `grilleBottomY`: front radiator intake vertical edge strictly above the headlight emitter (`headlightY`) and below the windshield.
   - `hoodX`, `hoodY`, `hoodW`, `hoodH`: lower-cowl engine bay directly above the front steer wheel arch (`wheelCenterY - wheelRadiusRatio * 1.15f`) for the temporary `1.5s` engine-swap X-ray cutaway.

### Measurements Needed per Semi-Trailer
1. **`wheelBottomY`**: Lowest opaque tire pixel (`y / h`) in the trailer axle zone.
2. **`apronBottomY`**: Median underside `y / h` of the front gooseneck plate (`x = 0.85..0.98`, ignoring any faint ground shadow lines).
3. **`legEndX`**: Rightmost X (`x / w`) where solid landing gear or side skirts exist in `y = 0.73..0.94`.

---

## 3. Coupling Verification Invariants (Must Pass for All Pairs)

Every `(Head, Trailer)` combination must satisfy **all three** invariants (using `saddleScale = head.fifthWheelHeightFromBottom / 0.323f`, `trH = relativeHeightToHead * saddleScale`, `trW = trH * trailerAspect`):

1. **Flush Saddle Engagement (Vertical)**:
   ```text
   apronHeight = (wheelBottomY - apronBottomY) * relativeHeightToHead
   0.004 <= (0.323 - apronHeight) <= 0.028
   ```
   *(Seeds the trailer kingpin skid plate ~1–2% into the fifth-wheel saddle rim without hovering or sinking into tires.)*
2. **Cab-to-Bulkhead Air Gap (Front X)**:
   ```text
   cabGap = (cabBackXFraction - fifthWheelXFraction) * headAspect - kingpinFromRightFraction * trW >= 0.08
   ```
3. **Landing-Gear-to-Rear-Tire Clearance (Rear X)**:
   ```text
   rearTireLeft = rearWheelX - (wheelRadiusRatio / headAspect)
   legClear = (1 - kingpinFromRightFraction - legEndX) * trW - (fifthWheelXFraction - rearTireLeft) * headAspect >= 0.01
   ```

---

## 4. Code Registration Checklist for New Vehicles

1. **Sprites**: Add `rig_head_<id>.webp` or `rig_trailer_<type>.webp` in `app/src/main/res/drawable/`.
2. **Sprite Metadata**: Register the measured `RigHeadSprite` or `RigTrailerSprite` entry in `com/example/media/RigSpriteLibrary.kt`.
3. **World & Vehicle Catalog**:
   - New tractor trucks: add catalog entries in `WorldCatalog.kt` (`WorldCatalog.trucks`), verify `manufacturerId` matches `RigSpriteLibrary.headsByManufacturer`, and ensure any brand badge/theme helpers in `ShowroomComponents.kt` recognize the `manufacturerId`.
   - New trailer types: add enum/spec entries in `GameModels.kt` / `VehicleMechanics.kt` (`EquipmentType` and `RealTrailerCatalog`) and wire purchase prices in `StandaloneTrailerStore.kt`.
4. **Verify**: Run a quick Python check over all `Heads × Trailers` combinations against the Section 3 invariants, then run `compile_applet`.

---

## 5. Regional Fleet Expansion Guide: Asian & American Trucks

The existing anchor architecture (`RigHeadSprite` + `RigChassisAnchors`) is already brand- and silhouette-agnostic, so Asian and American trucks can achieve the exact same alignment as the 4 EU trucks if these regional rules are followed:

### Asian Trucks (`Fuso`, `Hino`, `Isuzu`, `UD`, `Sinotruk`, `FAW`)
1. **COE Architecture**: Most heavy Asian highway tractors share the flat European cab-over-engine (COE) layout—measure `wheelCenterY`, `fifthWheelXFraction`, `railTopY/BottomY`, `forwardPusherAxleX`, and `hoodX..hoodH` (under-cab cowl above the front steer arch) with the exact Section 2 script.
2. **Cab-Back Air Snorkels & Lower Roofs**: Watch for rear-mounted vertical intake snorkels or lower cab heights; set `cabBackXFraction` to the leftmost solid edge of any cab-back snorkel, and keep `stackTop` below the cab roofline if the sprite has a lower flat-roof profile.

### American Conventional ("Long-Nose") Trucks (`Peterbilt`, `Kenworth`, `Freightliner`, `Western Star`, `Mack`)
1. **CRITICAL — Base Sprite Must Still Be 4×2**: Real US tractors are usually `6×4` tandems, so AI image generators will draw dual rear axles by default unless explicitly directed to render a **single rear axle (`4×2`) day-cab or sleeper chassis**. Always keep the base WebP as a `4×2` so runtime `6×2`, `6×4`, and `8×4` axle + frame transitions work without colliding with baked tandem tires.
2. **Forward Engine Bay (`hoodX`, `hoodY`, `hoodW`, `hoodH`)**: Unlike Euro COE cabs, set `hoodX..hoodH` over the **actual forward engine hood** ahead of the windshield (`x ~ 0.72..0.93`, `y ~ 0.45..0.68`) and `grilleX/TopY/BottomY` along the tall vertical chrome front grille.
3. **Long Wheelbase & `chassisSplitX`**: Long-nose tractors have wider aspect ratios (`~1.85–2.25`). Place `chassisSplitX` on a clean vertical rail column between `forwardPusherAxleX + tireHalfW * 1.05f` and the front sleeper/fuel-tank steps so `8×4` telescoping creates zero torn fairings or steps.
4. **Baked Vertical Stacks & Fifth-Wheel Clearance**: If the US sprite already has vertical chrome stacks baked behind the sleeper/cab, set `cabBackXFraction` to the **leftmost solid edge of the stacks/cab** (ensuring `cabGap >= 0.08`), and add an optional `hasBakedExhaustStacks: Boolean = false` flag on `RigHeadSprite` so `drawPowertrainVisuals` suppresses duplicate procedural V8 stacks on trucks that already come with them.
5. **Trailer Coupling Parity**: Keep `fifthWheelHeightFromBottom` scaled cleanly (`~0.31–0.34`) and verify all `Heads × Trailers` pairs against Section 3 (`saddleEmbed`, `cabGap >= 0.08`, `legClear >= 0.01`). Note that US sleepers with extra-long fifth-wheel overhangs may require calibrating `fifthWheelXFraction` slightly further forward on the rear frame to preserve `legClear`.

