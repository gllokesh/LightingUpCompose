package com.example.lightingupcompose.demos

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.lighting.DirectionalLight
import androidx.compose.ui.lighting.Light
import androidx.compose.ui.lighting.LightAnchorState
import androidx.compose.ui.lighting.LightPosition
import androidx.compose.ui.lighting.PointLight
import androidx.compose.ui.lighting.SpotLight
import androidx.compose.ui.lighting.SurfaceGeometrySpec
import androidx.compose.ui.lighting.SurfaceMaterial
import androidx.compose.ui.lighting.lightAnchor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import com.example.lightingupcompose.Caption
import com.example.lightingupcompose.ColorChoices
import com.example.lightingupcompose.LabeledSlider
import com.example.lightingupcompose.LightColor
import com.example.lightingupcompose.LitSurface

private val LampSize = 64.dp
private val PanelMaterial =
    SurfaceMaterial.diffuse(Color.White.copy(alpha = 0.45f)).specular(Color.White.copy(alpha = 0.5f), shininess = 50f).fresnel(0.05f)
private val KeyShape = RoundedCornerShape(20.dp)
private val PanelShape = RoundedCornerShape(28.dp)

/** Raised and pressed keys are the same surface with the geometry flipped. */
private val RaisedKey = SurfaceGeometrySpec.convex(KeyShape, thickness = 14.dp, bevelWidth = 12.dp)
private val PressedKey = SurfaceGeometrySpec.concave(KeyShape, thickness = 2.dp, bevelWidth = 12.dp)
private val Display = SurfaceGeometrySpec.concave(PanelShape, thickness = 0.dp, bevelWidth = 14.dp)
private val Knob = SurfaceGeometrySpec.convex(CircleShape, thickness = 20.dp, bevelWidth = 28.dp)

@Composable
fun ShowcaseDemo() {
    val density = LocalDensity.current
    val lamp = remember { LightAnchorState() }
    var lampOffset by remember { mutableStateOf(with(density) { Offset(40.dp.toPx(), 150.dp.toPx()) }) }
    var area by remember { mutableStateOf(IntSize.Zero) }
    var brightness by remember { mutableFloatStateOf(1.2f) }
    var lampColor by remember { mutableStateOf(LightColor.Warm) }
    val pressed = remember { mutableStateListOf(true, false, false, false, false, false) }

    // Animated as State and read while drawing.
    val color = animateColorAsState(lampColor.color, label = "lamp colour")
    val power = animateFloatAsState(if (pressed[0]) 1f else 0f, label = "lamp power")
    val moon = animateFloatAsState(if (pressed[1]) 0.35f else 0.08f, label = "moonlight")
    val spot = animateFloatAsState(if (pressed[2]) 1.5f else 0f, label = "spotlight")

    // One rig shared by every surface: all of them agree on where the light is.
    val center = remember(lamp) { LightPosition.Anchored(lamp, DpOffset(LampSize / 2, LampSize / 2)) }
    val rig: () -> List<Light> = remember(center) {
        {
            listOf(
                PointLight(color.value, center, elevation = 70.dp, falloffRadius = 420.dp, intensity = brightness * power.value),
                SpotLight(
                    color = Color.White,
                    position = center,
                    targetOffset = DpOffset(0.dp, 90.dp),
                    elevation = 90.dp,
                    falloffRadius = 500.dp,
                    coneAngleDegrees = 24f,
                    intensity = spot.value,
                    penumbra = 0.5f,
                ),
                DirectionalLight.fromAngles(Color(0xFF8FB4FF), planeAngleDegrees = 270f, elevationDegrees = 35f, intensity = moon.value),
            )
        }
    }

    Box(Modifier.fillMaxSize().onSizeChanged { area = it }) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Caption("Drag the lamp. Keys flip from convex to concave when you press them.")
            Panel(rig, Display, PanelShape, Modifier.fillMaxWidth().height(120.dp)) {
                Text(if (pressed[0]) "${lampColor.label} lamp on" else "Lamp off", style = MaterialTheme.typography.headlineSmall)
            }
            val keys = listOf("Lamp", "Moon", "Spot", "A", "B", "C")
            keys.indices.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { index ->
                        Panel(
                            rig = rig,
                            geometry = if (pressed[index]) PressedKey else RaisedKey,
                            shape = KeyShape,
                            modifier = Modifier
                                .weight(1f)
                                .height(84.dp)
                                .clip(KeyShape)
                                .toggleable(pressed[index], role = Role.Switch) { pressed[index] = it },
                        ) { Text(keys[index]) }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                repeat(3) { Panel(rig, Knob, CircleShape, Modifier.size(84.dp)) }
            }
            LabeledSlider("Lamp brightness", brightness, 0f..3f, decimals = 2) { brightness = it }
            ColorChoices(lampColor) { lampColor = it }
        }
        Box(
            Modifier
                .offset { lampOffset.round() }
                .lightAnchor(lamp)
                .size(LampSize)
                .pointerInput(Unit) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        val next = lampOffset + drag
                        lampOffset = Offset(
                            next.x.coerceIn(0f, (area.width - size.width).coerceAtLeast(0).toFloat()),
                            next.y.coerceIn(0f, (area.height - size.height).coerceAtLeast(0).toFloat()),
                        )
                    }
                }
                .padding(18.dp)
                .background(if (pressed[0]) lampColor.color else Color.DarkGray, CircleShape),
            contentAlignment = Alignment.Center,
        ) {}
    }
}

@Composable
private fun Panel(
    rig: () -> List<Light>,
    geometry: SurfaceGeometrySpec,
    shape: Shape,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit = {},
) {
    LitSurface(
        shape = shape,
        modifier = modifier,
        lighting = {
            lights = rig()
            surfaceMaterial = PanelMaterial
            surfaceGeometrySpec = geometry
        },
        content = content,
    )
}
