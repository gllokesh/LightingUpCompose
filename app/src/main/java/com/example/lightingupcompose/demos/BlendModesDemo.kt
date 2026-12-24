package com.example.lightingupcompose.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.lighting.LightPosition
import androidx.compose.ui.lighting.PointLight
import androidx.compose.ui.lighting.SurfaceGeometrySpec
import androidx.compose.ui.lighting.SurfaceMaterial
import androidx.compose.ui.lighting.illuminate
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.lightingupcompose.Caption
import com.example.lightingupcompose.LabeledSlider

private val Modes = listOf(
    BlendMode.SrcOver, BlendMode.Plus, BlendMode.Screen, BlendMode.Overlay,
    BlendMode.Softlight, BlendMode.Hardlight, BlendMode.ColorDodge, BlendMode.Lighten,
)

@Composable
fun BlendModesDemo() {
    var intensity by remember { mutableFloatStateOf(1f) }
    val shape = RoundedCornerShape(24.dp)
    val content = remember { Brush.linearGradient(listOf(Color(0xFF3B4CCA), Color(0xFF8E2F7C))) }
    val material = remember { SurfaceMaterial.diffuse(Color.White) }
    val geometry = remember { SurfaceGeometrySpec.convex(shape, thickness = 8.dp, bevelWidth = 20.dp) }
    val lights = remember(intensity) {
        listOf(
            PointLight(
                color = Color(0xFFFFD9A0),
                position = LightPosition.Local(DpOffset(90.dp, 50.dp)),
                elevation = 50.dp,
                falloffRadius = 220.dp,
                intensity = intensity,
            ),
        )
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Caption(
            "Here the light falls on the text itself. SrcOver, the default, covers it with the " +
                "light's colour, while Plus and Screen brighten what is there. Raise the intensity to compare.",
        )
        LabeledSlider("Intensity", intensity, 0f..2f, decimals = 2) { intensity = it }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(Modes) { mode ->
                Box(
                    modifier = Modifier
                        .height(120.dp)
                        .illuminate(
                            lights = lights,
                            surfaceMaterial = material,
                            surfaceGeometrySpec = geometry,
                            blendMode = mode,
                        )
                        // After illuminate, so the background is part of the content being lit.
                        .background(content, shape),
                    contentAlignment = Alignment.Center,
                ) { Text(mode.toString(), style = MaterialTheme.typography.titleMedium, color = Color.White) }
            }
        }
    }
}
