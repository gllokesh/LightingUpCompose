package com.example.lightingupcompose.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.lighting.LightAnchorState
import androidx.compose.ui.lighting.LightPosition
import androidx.compose.ui.lighting.PointLight
import androidx.compose.ui.lighting.SurfaceGeometrySpec
import androidx.compose.ui.lighting.SurfaceMaterial
import androidx.compose.ui.lighting.lightAnchor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import com.example.lightingupcompose.Caption
import com.example.lightingupcompose.Choices
import com.example.lightingupcompose.LitSurface
import com.example.lightingupcompose.Toggle

private enum class PositionMode(val caption: String) {
    Local("Each tile owns its light, 30dp from its top-left corner. Scroll: the shading never changes."),
    Global("One light fixed in the root. Drag the bulb, or scroll the tiles through it."),
    Anchored("The light follows the bulb through Modifier.lightAnchor. Remove the bulb and the light goes out."),
}

private val BulbSize = 48.dp

@Composable
fun LightPositionsDemo() {
    var mode by remember { mutableStateOf(PositionMode.Anchored) }
    var bulbVisible by remember { mutableStateOf(true) }
    val density = LocalDensity.current
    var bulbOffset by remember { mutableStateOf(with(density) { Offset(140.dp.toPx(), 180.dp.toPx()) }) }
    var areaInRoot by remember { mutableStateOf(Offset.Zero) }
    val anchor = remember { LightAnchorState() }

    val shape = RoundedCornerShape(20.dp)
    val material = remember {
        SurfaceMaterial.diffuse(Color.White.copy(alpha = 0.7f)).specular(Color.White.copy(alpha = 0.6f), shininess = 30f)
    }
    val geometry = remember { SurfaceGeometrySpec.convex(shape, thickness = 8.dp, bevelWidth = 16.dp) }
    val bulbCenter = DpOffset(BulbSize / 2, BulbSize / 2)

    // Read inside the illuminate block: dragging the bulb redraws the tiles without recomposing them.
    fun currentPosition(): LightPosition = when (mode) {
        PositionMode.Local -> LightPosition.Local(DpOffset(30.dp, 30.dp))
        PositionMode.Global -> with(density) {
            val inRoot = areaInRoot + bulbOffset
            LightPosition.Global(DpOffset(inRoot.x.toDp(), inRoot.y.toDp()) + bulbCenter)
        }
        PositionMode.Anchored -> LightPosition.Anchored(anchor, offset = bulbCenter)
    }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Choices(PositionMode.entries, mode, { it.name }) { mode = it }
            Caption(mode.caption)
            if (mode == PositionMode.Anchored) {
                Toggle("Bulb on screen", bulbVisible) { bulbVisible = it }
            }
        }
        Box(
            Modifier
                .fillMaxSize()
                .clipToBounds()
                .onGloballyPositioned { areaInRoot = it.positionInRoot() },
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items((1..20).toList()) { index ->
                    LitSurface(
                        shape = shape,
                        modifier = Modifier.height(120.dp),
                        lighting = {
                            lights = listOf(
                                PointLight(
                                    color = Color(0xFFFFC56B),
                                    position = currentPosition(),
                                    elevation = 60.dp,
                                    falloffRadius = 260.dp,
                                    intensity = 1.2f,
                                ),
                            )
                            surfaceMaterial = material
                            surfaceGeometrySpec = geometry
                        },
                    ) { Text("$index") }
                }
            }
            val showBulb = mode == PositionMode.Global || (mode == PositionMode.Anchored && bulbVisible)
            if (showBulb) {
                Box(
                    Modifier
                        .offset { bulbOffset.round() }
                        // After offset, so the anchor reports where the bulb actually is.
                        .lightAnchor(anchor)
                        .size(BulbSize)
                        .pointerInput(Unit) {
                            detectDragGestures { change, drag ->
                                change.consume()
                                bulbOffset += drag
                            }
                        }
                        .padding(10.dp)
                        .background(Color(0xFFFFE9C4), CircleShape),
                )
            }
        }
    }
}
