# Lighting Up Compose: Inside Modifier.illuminate and the New Lights API

A sample app covering the public API of `androidx.compose.ui.lighting`, new in Compose UI 1.14.0
(alpha, so names and behaviour may still change).

## Run it

Open the folder in Android Studio and run `app`, or use `./gradlew installDebug`.

- Compiling needs Android SDK Platform 37.2 and AGP 9.4 or newer.
- The app installs on API 24+, but lighting is only drawn on **API 33+**. Older devices show plain content.

## Where each API is used

| API | Demo |
|---|---|
| `Modifier.illuminate(lights, surfaceMaterial, surfaceGeometrySpec, blendMode)` | Blend modes, Moving lights, home list |
| `Modifier.illuminate(blendMode) { }` and `IlluminationScope` (`lights`, `surfaceMaterial`, `surfaceGeometrySpec`) | All other demos |
| `IlluminationScope.isSupported()` | Notice in `MainActivity` |
| `IlluminationScope.MaxLightsAllowed` | Moving lights |
| `DirectionalLight`, `DirectionalLight.fromAngles` | Light types, Showcase |
| `PointLight` | Light types, and most others |
| `SpotLight`, `SpotLight.fromAngles` | Light types, Showcase |
| `LightPosition.Local`, `Global`, `Anchored` | Light positions |
| `LightAnchorState`, `Modifier.lightAnchor` | Light positions, Showcase |
| `SurfaceMaterial.None`, `diffuse`, `specular`, `fresnel` (factories and chained copies) | Surface materials |
| `SurfaceGeometrySpec.flat`, `convex`, `concave` | Surface geometry |

## Things worth knowing

- **Light is drawn over the content**, so it can wash out text. `LitSurface` in `Common.kt` lights a
  sibling behind the content instead. The Blend modes demo shows the other option.
- **Use the block overload for anything that moves.** State read inside it only triggers a redraw. The
  Moving lights demo counts compositions for both overloads.
- **At most 4 lights per surface.** A fifth throws when the surface is drawn.
- **Only rectangles and rounded rectangles with circular corners can be lit.** `CutCornerShape` and
  other path shapes throw when drawn. The Surface geometry demo checks the outline first.
- **Keep a light's elevation above the surface thickness**, and its falloff radius larger than the
  gap between them. Otherwise nothing is lit.
- **Surfaces don't cast shadows on each other.** Each one is shaded on its own.
