package com.example.lightingupcompose.demos

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.lighting.IlluminationScope
import androidx.compose.ui.lighting.Light
import androidx.compose.ui.lighting.LightPosition
import androidx.compose.ui.lighting.PointLight
import androidx.compose.ui.lighting.SurfaceGeometrySpec
import androidx.compose.ui.lighting.SurfaceMaterial
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.lightingupcompose.Caption
import com.example.lightingupcompose.LabeledSlider
import com.example.lightingupcompose.LightColor
import com.example.lightingupcompose.LitSurface
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.roundToInt

private val CardShape = RoundedCornerShape(28.dp)
private val CardMaterial =
    SurfaceMaterial.diffuse(Color.White.copy(alpha = 0.5f)).specular(Color.White, shininess = 60f).fresnel(0.04f)
private val CardGeometry = SurfaceGeometrySpec.convex(CardShape, thickness = 10.dp, bevelWidth = 20.dp)

@Composable
fun MotionDemo() {
    var lightCount by remember { mutableIntStateOf(IlluminationScope.MaxLightsAllowed) }
    val phase = rememberInfiniteTransition(label = "orbit").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 6000, easing = LinearEasing)),
        label = "phase",
    )

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Pass the State, not its value, so only the code that needs the value reads it.
        BlockOverloadCard(phase, lightCount)
        ListOverloadCard(phase, lightCount)
        LabeledSlider(
            label = "Lights (MaxLightsAllowed is ${IlluminationScope.MaxLightsAllowed})",
            value = lightCount.toFloat(),
            range = 0f..IlluminationScope.MaxLightsAllowed.toFloat(),
            steps = IlluminationScope.MaxLightsAllowed - 1,
        ) { lightCount = it.roundToInt() }
        Caption(
            "Both cards draw the same moving lights. The block reads the animation while drawing, so it " +
                "only redraws. The list has to be rebuilt in composition, so it recomposes every frame. " +
                "One light more than the maximum throws IllegalArgumentException.",
        )
    }
}

@Composable
private fun BlockOverloadCard(phase: State<Float>, lightCount: Int) {
    val compositions = compositionCount()
    LitSurface(
        shape = CardShape,
        modifier = Modifier.fillMaxWidth().height(170.dp),
        lighting = {
            lights = orbitingLights(phase.value, lightCount)
            surfaceMaterial = CardMaterial
            surfaceGeometrySpec = CardGeometry
        },
    ) { CardLabel("illuminate { }", compositions) }
}

@Composable
private fun ListOverloadCard(phase: State<Float>, lightCount: Int) {
    val compositions = compositionCount()
    LitSurface(
        lights = orbitingLights(phase.value, lightCount),
        surfaceMaterial = CardMaterial,
        surfaceGeometrySpec = CardGeometry,
        shape = CardShape,
        modifier = Modifier.fillMaxWidth().height(170.dp),
    ) { CardLabel("illuminate(lights, …)", compositions) }
}

@Composable
private fun CardLabel(title: String, compositions: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text("Compositions: $compositions")
    }
}

private class Counter(var value: Int = 0)

/** Counts how often the calling composable has composed. */
@Composable
private fun compositionCount(): Int {
    val counter = remember { Counter() }
    val count = counter.value + 1
    SideEffect { counter.value = count }
    return count
}

private fun orbitingLights(phase: Float, count: Int): List<Light> = List(count) { index ->
    val angle = 2 * PI.toFloat() * (phase + index.toFloat() / count)
    PointLight(
        color = LightColor.entries[index].color,
        position = LightPosition.Local(DpOffset(170.dp + 130.dp * cos(angle), 85.dp + 60.dp * sin(angle))),
        elevation = 45.dp,
        falloffRadius = 190.dp,
        intensity = 1f,
    )
}
