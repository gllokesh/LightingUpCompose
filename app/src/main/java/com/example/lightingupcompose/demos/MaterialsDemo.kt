package com.example.lightingupcompose.demos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.lighting.LightPosition
import androidx.compose.ui.lighting.PointLight
import androidx.compose.ui.lighting.SurfaceGeometrySpec
import androidx.compose.ui.lighting.SurfaceMaterial
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.lightingupcompose.Caption
import com.example.lightingupcompose.ColorChoices
import com.example.lightingupcompose.DemoLayout
import com.example.lightingupcompose.LabeledSlider
import com.example.lightingupcompose.LightColor
import com.example.lightingupcompose.LitSurface
import com.example.lightingupcompose.Toggle
import com.example.lightingupcompose.trackPointer

@Composable
fun MaterialsDemo() {
    var diffuseOn by remember { mutableStateOf(true) }
    var specularOn by remember { mutableStateOf(true) }
    var fresnelOn by remember { mutableStateOf(true) }
    var diffuseColor by remember { mutableStateOf(LightColor.Cyan) }
    var shininess by remember { mutableFloatStateOf(40f) }
    var reflectivity by remember { mutableFloatStateOf(0.04f) }
    var fresnelIntensity by remember { mutableFloatStateOf(1f) }
    var position by remember { mutableStateOf(DpOffset(110.dp, 80.dp)) }

    val shape = RoundedCornerShape(48.dp)
    val geometry = remember { SurfaceGeometrySpec.convex(shape, thickness = 16.dp, bevelWidth = 48.dp) }
    val density = LocalDensity.current

    // Each call returns a copy with one more component, so they chain in any order.
    fun currentMaterial(): SurfaceMaterial {
        var material = SurfaceMaterial.None
        // Color.Unspecified is how a component is switched off again.
        material = material.diffuse(if (diffuseOn) diffuseColor.color.copy(alpha = 0.7f) else Color.Unspecified)
        if (specularOn) material = material.specular(Color.White, shininess)
        if (fresnelOn) material = material.fresnel(reflectivity, fresnelIntensity)
        return material
    }

    DemoLayout(
        caption = "A material adds up to three reflections. Touch the surface to move the white light.",
        stage = {
            LitSurface(
                shape = shape,
                modifier = Modifier.fillMaxSize().padding(8.dp).trackPointer {
                    position = with(density) { DpOffset(it.x.toDp(), it.y.toDp()) }
                },
                lighting = {
                    lights = listOf(
                        PointLight(
                            color = Color.White,
                            position = LightPosition.Local(position),
                            elevation = 90.dp,
                            falloffRadius = 400.dp,
                            intensity = 1f,
                        ),
                    )
                    surfaceMaterial = currentMaterial()
                    surfaceGeometrySpec = geometry
                },
            )
        },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Toggle("diffuse", diffuseOn) { diffuseOn = it }
            Toggle("specular", specularOn) { specularOn = it }
            Toggle("fresnel", fresnelOn) { fresnelOn = it }
        }
        if (!diffuseOn && !specularOn && !fresnelOn) {
            Text("This is SurfaceMaterial.None: no light is drawn.")
        }
        if (diffuseOn) ColorChoices(diffuseColor) { diffuseColor = it }
        if (specularOn) {
            LabeledSlider("Shininess", shininess, 1f..200f) { shininess = it }
        }
        if (fresnelOn) {
            LabeledSlider("Reflectivity (0.04 plastic, near 1 metal)", reflectivity, 0f..1f, decimals = 2) { reflectivity = it }
            LabeledSlider("Fresnel intensity", fresnelIntensity, 0f..1f, decimals = 2) { fresnelIntensity = it }
        }
        Caption("Each factory on its own, under the same light")
        MaterialSwatches()
    }
}

@Composable
private fun MaterialSwatches() {
    val shape = RoundedCornerShape(20.dp)
    val swatches = remember {
        listOf(
            "None" to SurfaceMaterial.None,
            "diffuse" to SurfaceMaterial.diffuse(Color.White.copy(alpha = 0.7f)),
            "specular" to SurfaceMaterial.specular(Color.White, shininess = 25f),
            "fresnel" to SurfaceMaterial.fresnel(reflectivity = 0.2f, intensity = 1f),
        )
    }
    val lights = remember {
        listOf(
            PointLight(
                color = Color.White,
                position = LightPosition.Local(DpOffset((-30).dp, (-30).dp)),
                elevation = 60.dp,
                falloffRadius = 300.dp,
                intensity = 1.2f,
            ),
        )
    }
    val geometry = remember { SurfaceGeometrySpec.convex(shape, thickness = 8.dp, bevelWidth = 24.dp) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        swatches.forEach { (name, material) ->
            LitSurface(
                lights = lights,
                surfaceMaterial = material,
                surfaceGeometrySpec = geometry,
                shape = shape,
                modifier = Modifier.weight(1f).height(80.dp),
            ) { Text(name, style = MaterialTheme.typography.labelMedium) }
        }
    }
}
