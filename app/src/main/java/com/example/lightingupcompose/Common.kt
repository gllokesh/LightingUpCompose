package com.example.lightingupcompose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.lighting.IlluminationScope
import androidx.compose.ui.lighting.Light
import androidx.compose.ui.lighting.SurfaceGeometrySpec
import androidx.compose.ui.lighting.SurfaceMaterial
import androidx.compose.ui.lighting.illuminate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import java.util.Locale

val SurfaceColor = Color(0xFF1D212B)

enum class LightColor(val label: String, val color: Color) {
    Warm("Warm", Color(0xFFFFC56B)),
    White("White", Color.White),
    Cyan("Cyan", Color(0xFF4DD8FF)),
    Magenta("Magenta", Color(0xFFFF5CCB)),
    Green("Green", Color(0xFF6BFF9C)),
}

/**
 * A lit background with [content] on top.
 *
 * illuminate() draws light over everything it wraps, so text inside it gets washed out. Lighting a
 * sibling behind the content keeps labels crisp. Uses the block overload of illuminate().
 */
@Composable
fun LitSurface(
    shape: Shape,
    modifier: Modifier = Modifier,
    color: Color = SurfaceColor,
    blendMode: BlendMode = BlendMode.SrcOver,
    lighting: IlluminationScope.() -> Unit,
    content: @Composable BoxScope.() -> Unit = {},
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(Modifier.matchParentSize().background(color, shape).illuminate(blendMode, lighting))
        content()
    }
}

/** Same as above for lighting that does not change. Uses the list overload of illuminate(). */
@Composable
fun LitSurface(
    lights: List<Light>,
    surfaceMaterial: SurfaceMaterial,
    surfaceGeometrySpec: SurfaceGeometrySpec,
    shape: Shape,
    modifier: Modifier = Modifier,
    color: Color = SurfaceColor,
    content: @Composable BoxScope.() -> Unit = {},
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .matchParentSize()
                .background(color, shape)
                .illuminate(lights, surfaceMaterial, surfaceGeometrySpec),
        )
        content()
    }
}

/** Pins [stage] at the top and scrolls [controls] underneath it. */
@Composable
fun DemoLayout(
    caption: String,
    stage: @Composable BoxScope.() -> Unit,
    controls: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Box(Modifier.fillMaxWidth().height(260.dp), contentAlignment = Alignment.Center, content = stage)
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Caption(caption)
            controls()
        }
    }
}

@Composable
fun Caption(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
fun <T> Choices(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            FilterChip(selected = option == selected, onClick = { onSelect(option) }, label = { Text(label(option)) })
        }
    }
}

@Composable
fun Toggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    FilterChip(selected = checked, onClick = { onChange(!checked) }, label = { Text(label) })
}

@Composable
fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    decimals: Int = 0,
    onChange: (Float) -> Unit,
) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(String.format(Locale.US, "%.${decimals}f", value), style = MaterialTheme.typography.labelLarge)
        }
        val state = remember(range, steps) { SliderState(value, steps, range) }
        state.value = value
        Slider(
            state = state,
            onValueChange = onChange,
            modifier = Modifier.semantics { contentDescription = label },
        )
    }
}

@Composable
fun ColorChoices(selected: LightColor, onSelect: (LightColor) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LightColor.entries.forEach { option ->
            val ring = if (option == selected) MaterialTheme.colorScheme.onSurface else Color.Transparent
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .selectable(option == selected, role = Role.RadioButton) { onSelect(option) }
                    .border(2.dp, ring, CircleShape)
                    .padding(8.dp)
                    .background(option.color, CircleShape)
                    .semantics { contentDescription = option.label },
            )
        }
    }
}

/** Reports the pointer position in pixels, for both taps and drags. */
fun Modifier.trackPointer(onMove: (Offset) -> Unit): Modifier = this
    .pointerInput(onMove) { detectTapGestures(onPress = { onMove(it) }) }
    .pointerInput(onMove) { detectDragGestures { change, _ -> onMove(change.position) } }
