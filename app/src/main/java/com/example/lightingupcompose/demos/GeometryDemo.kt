package com.example.lightingupcompose.demos

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.lighting.LightPosition
import androidx.compose.ui.lighting.PointLight
import androidx.compose.ui.lighting.SurfaceGeometrySpec
import androidx.compose.ui.lighting.SurfaceMaterial
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.lightingupcompose.Choices
import com.example.lightingupcompose.DemoLayout
import com.example.lightingupcompose.LabeledSlider
import com.example.lightingupcompose.LitSurface
import com.example.lightingupcompose.trackPointer

private enum class Profile(val caption: String) {
    Flat("A sheet facing you. Every point has the same normal, so there is no edge to catch the light. Drag from the surface to move it."),
    Convex("Bulges towards you. With the light off the top-left corner, that edge is bright and the far edge is dark. Drag from the surface to move it."),
    Concave("Dishes away from you. With the light off the top-left corner, that edge is dark and the far edge is bright. Drag from the surface to move it."),
}

private enum class DemoShape(val label: String, val shape: Shape) {
    Rectangle("Rectangle", RectangleShape),
    Rounded("Rounded", RoundedCornerShape(40.dp)),
    Circle("Circle", CircleShape),
    Mixed("Mixed corners", RoundedCornerShape(topStart = 80.dp, topEnd = 8.dp, bottomEnd = 80.dp, bottomStart = 8.dp)),
    Cut("Cut corners", CutCornerShape(32.dp)),
}

@Composable
fun GeometryDemo() {
    var profile by remember { mutableStateOf(Profile.Convex) }
    var shape by remember { mutableStateOf(DemoShape.Rounded) }
    var thickness by remember { mutableFloatStateOf(16f) }
    var bevel by remember { mutableFloatStateOf(36f) }
    var position by remember { mutableStateOf(DpOffset((-30).dp, (-30).dp)) }

    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val canBeLit = shape.shape.canBeLit(density, layoutDirection)
    val material = remember {
        SurfaceMaterial.diffuse(Color.White.copy(alpha = 0.6f)).specular(Color.White.copy(alpha = 0.6f), shininess = 40f)
    }
    val geometry = remember(profile, shape, thickness, bevel) {
        when (profile) {
            Profile.Flat -> SurfaceGeometrySpec.flat(shape.shape, thickness.dp)
            Profile.Convex -> SurfaceGeometrySpec.convex(shape.shape, thickness.dp, bevel.dp)
            Profile.Concave -> SurfaceGeometrySpec.concave(shape.shape, thickness.dp, bevel.dp)
        }
    }

    DemoLayout(
        caption = profile.caption,
        stage = {
            LitSurface(
                shape = shape.shape,
                modifier = Modifier.size(220.dp).trackPointer {
                    position = with(density) { DpOffset(it.x.toDp(), it.y.toDp()) }
                },
                lighting = {
                    // An unsupported shape would throw while drawing, so leave the surface unlit.
                    if (canBeLit) {
                        lights = listOf(
                            PointLight(
                                color = Color(0xFFFFD9A0),
                                position = LightPosition.Local(position),
                                elevation = 110.dp,
                                falloffRadius = 360.dp,
                                intensity = 2.5f,
                            ),
                        )
                        surfaceMaterial = material
                        surfaceGeometrySpec = geometry
                    }
                },
            )
        },
    ) {
        Choices(Profile.entries, profile, { it.name.lowercase() }) { profile = it }
        Choices(DemoShape.entries, shape, { it.label }) { shape = it }
        if (!canBeLit) {
            Text(
                "Lighting only supports rectangles and rounded rectangles with circular corners. " +
                    "This shape would throw IllegalArgumentException, so the demo skips it.",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
        LabeledSlider("Thickness (dp), lifts the surface to the light", thickness, 0f..100f) { thickness = it }
        if (profile != Profile.Flat) {
            LabeledSlider("Bevel width (dp)", bevel, 0f..110f) { bevel = it }
        }
    }
}

/** Mirrors the check illuminate() makes on the outline when it draws. */
private fun Shape.canBeLit(density: Density, layoutDirection: LayoutDirection): Boolean =
    when (val outline = createOutline(Size(500f, 500f), layoutDirection, density)) {
        is Outline.Rectangle -> true
        is Outline.Rounded -> with(outline.roundRect) {
            listOf(topLeftCornerRadius, topRightCornerRadius, bottomRightCornerRadius, bottomLeftCornerRadius)
                .all { it.x == it.y }
        }
        is Outline.Generic -> false
    }
