package com.example.lightingupcompose.demos

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.lighting.DirectionalLight
import androidx.compose.ui.lighting.Light
import androidx.compose.ui.lighting.LightPosition
import androidx.compose.ui.lighting.PointLight
import androidx.compose.ui.lighting.SpotLight
import androidx.compose.ui.lighting.SurfaceGeometrySpec
import androidx.compose.ui.lighting.SurfaceMaterial
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.lightingupcompose.Choices
import com.example.lightingupcompose.ColorChoices
import com.example.lightingupcompose.DemoLayout
import com.example.lightingupcompose.LabeledSlider
import com.example.lightingupcompose.LightColor
import com.example.lightingupcompose.LitSurface
import com.example.lightingupcompose.Toggle
import com.example.lightingupcompose.trackPointer

private enum class LightType(val caption: String) {
    Directional("Infinitely far away, like the sun. It has no position, only a direction pointing towards the light."),
    Point("A bare bulb. Touch the surface to move it. It fades to nothing at the falloff radius."),
    Spot("A bulb that only lights a cone. Touch the surface to move it, then aim it with the sliders."),
}

@Composable
fun LightTypesDemo() {
    var type by remember { mutableStateOf(LightType.Point) }
    var fromAngles by remember { mutableStateOf(false) }
    var color by remember { mutableStateOf(LightColor.Warm) }
    var intensity by remember { mutableFloatStateOf(1f) }

    // DirectionalLight, as a vector
    var directionX by remember { mutableFloatStateOf(-1f) }
    var directionY by remember { mutableFloatStateOf(-1f) }
    var directionZ by remember { mutableFloatStateOf(0.6f) }

    // DirectionalLight and SpotLight, as angles
    var planeAngle by remember { mutableFloatStateOf(225f) }
    var elevationAngle by remember { mutableFloatStateOf(45f) }

    // PointLight and SpotLight
    var position by remember { mutableStateOf(DpOffset(120.dp, 100.dp)) }
    var elevation by remember { mutableFloatStateOf(80f) }
    var falloff by remember { mutableFloatStateOf(280f) }

    // SpotLight
    var targetX by remember { mutableFloatStateOf(60f) }
    var targetY by remember { mutableFloatStateOf(30f) }
    var cone by remember { mutableFloatStateOf(35f) }
    var penumbra by remember { mutableFloatStateOf(0.4f) }

    // Only called from inside the illuminate block, so slider changes redraw the surface.
    fun currentLight(): Light = when (type) {
        LightType.Directional ->
            if (fromAngles) {
                DirectionalLight.fromAngles(
                    color = color.color,
                    planeAngleDegrees = planeAngle,
                    elevationDegrees = elevationAngle,
                    intensity = intensity,
                )
            } else {
                DirectionalLight(
                    color = color.color,
                    directionX = directionX,
                    directionY = directionY,
                    directionZ = directionZ,
                    intensity = intensity,
                )
            }

        LightType.Point -> PointLight(
            color = color.color,
            position = LightPosition.Local(position),
            elevation = elevation.dp,
            falloffRadius = falloff.dp,
            intensity = intensity,
        )

        LightType.Spot ->
            if (fromAngles) {
                SpotLight.fromAngles(
                    color = color.color,
                    position = LightPosition.Local(position),
                    planeAngleDegrees = planeAngle,
                    elevationDegrees = elevationAngle,
                    elevation = elevation.dp,
                    falloffRadius = falloff.dp,
                    coneAngleDegrees = cone,
                    intensity = intensity,
                    penumbra = penumbra,
                )
            } else {
                SpotLight(
                    color = color.color,
                    position = LightPosition.Local(position),
                    targetOffset = DpOffset(targetX.dp, targetY.dp),
                    elevation = elevation.dp,
                    falloffRadius = falloff.dp,
                    coneAngleDegrees = cone,
                    intensity = intensity,
                    penumbra = penumbra,
                )
            }
    }

    val shape = RoundedCornerShape(32.dp)
    val material = remember {
        SurfaceMaterial.diffuse(Color.White.copy(alpha = 0.7f)).specular(Color.White.copy(alpha = 0.5f), shininess = 40f)
    }
    val geometry = remember { SurfaceGeometrySpec.convex(shape, thickness = 12.dp, bevelWidth = 28.dp) }
    val density = LocalDensity.current

    DemoLayout(
        caption = type.caption,
        stage = {
            LitSurface(
                shape = shape,
                modifier = Modifier.fillMaxSize().padding(8.dp).trackPointer {
                    position = with(density) { DpOffset(it.x.toDp(), it.y.toDp()) }
                },
                lighting = {
                    lights = listOf(currentLight())
                    surfaceMaterial = material
                    surfaceGeometrySpec = geometry
                },
            )
        },
    ) {
        Choices(LightType.entries, type, { it.name }) { type = it }
        ColorChoices(color) { color = it }
        LabeledSlider("Intensity", intensity, 0f..3f, decimals = 2) { intensity = it }

        if (type != LightType.Point) {
            Toggle("Build with fromAngles()", fromAngles) { fromAngles = it }
        }
        if (type != LightType.Point && fromAngles) {
            LabeledSlider("Plane angle (0 right, 90 below)", planeAngle, 0f..360f) { planeAngle = it }
            // SpotLight.fromAngles rejects 0, so stay a little above it.
            LabeledSlider("Elevation angle", elevationAngle, 5f..90f) { elevationAngle = it }
        }
        if (type == LightType.Directional && !fromAngles) {
            LabeledSlider("directionX", directionX, -1f..1f, decimals = 2) { directionX = it }
            LabeledSlider("directionY", directionY, -1f..1f, decimals = 2) { directionY = it }
            LabeledSlider("directionZ (towards you)", directionZ, 0f..1f, decimals = 2) { directionZ = it }
        }
        if (type == LightType.Spot && !fromAngles) {
            LabeledSlider("Target offset x (dp)", targetX, -200f..200f) { targetX = it }
            LabeledSlider("Target offset y (dp)", targetY, -200f..200f) { targetY = it }
        }
        if (type == LightType.Spot) {
            LabeledSlider("Cone half angle", cone, 0f..90f) { cone = it }
            LabeledSlider("Penumbra", penumbra, 0f..1f, decimals = 2) { penumbra = it }
        }
        if (type != LightType.Directional) {
            LabeledSlider("Elevation (dp)", elevation, 13f..200f) { elevation = it }
            LabeledSlider("Falloff radius (dp), 0 turns falloff off", falloff, 0f..500f) { falloff = it }
        }
        if (intensity == 0f) Text("Intensity 0 emits no light.")
    }
}
