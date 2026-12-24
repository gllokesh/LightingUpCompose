package com.example.lightingupcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.lighting.DirectionalLight
import androidx.compose.ui.lighting.IlluminationScope
import androidx.compose.ui.lighting.SurfaceGeometrySpec
import androidx.compose.ui.lighting.SurfaceMaterial
import androidx.compose.ui.unit.dp
import com.example.lightingupcompose.demos.BlendModesDemo
import com.example.lightingupcompose.demos.GeometryDemo
import com.example.lightingupcompose.demos.LightPositionsDemo
import com.example.lightingupcompose.demos.LightTypesDemo
import com.example.lightingupcompose.demos.MaterialsDemo
import com.example.lightingupcompose.demos.MotionDemo
import com.example.lightingupcompose.demos.ShowcaseDemo

enum class Demo(val title: String, val summary: String, val content: @Composable () -> Unit) {
    LightTypes("Light types", "DirectionalLight, PointLight, SpotLight and fromAngles", { LightTypesDemo() }),
    Positions("Light positions", "Local, Global, Anchored and Modifier.lightAnchor", { LightPositionsDemo() }),
    Materials("Surface materials", "diffuse, specular, fresnel and None", { MaterialsDemo() }),
    Geometry("Surface geometry", "flat, convex, concave and the shapes they accept", { GeometryDemo() }),
    Blending("Blend modes", "How the light is composited over your content", { BlendModesDemo() }),
    Motion("Moving lights", "The list overload against the block overload", { MotionDemo() }),
    Showcase("Showcase", "A desk panel lit by one draggable lamp", { ShowcaseDemo() }),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        setContent { App() }
    }
}

private val Colors = darkColorScheme(
    primary = Color(0xFFFFC56B),
    onPrimary = Color(0xFF3A2600),
    secondaryContainer = Color(0xFF4A3B1F),
    onSecondaryContainer = Color(0xFFFFE2B5),
    background = Color(0xFF0E1015),
    surface = Color(0xFF0E1015),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun App() {
    var current by rememberSaveable { mutableStateOf<Demo?>(null) }
    BackHandler(enabled = current != null) { current = null }

    MaterialTheme(colorScheme = Colors) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(current?.title ?: "Lighting Up Compose") },
                    navigationIcon = {
                        if (current != null) TextButton(onClick = { current = null }) { Text("Back") }
                    },
                )
            },
        ) { padding ->
            when (val demo = current) {
                null -> DemoList(padding, onOpen = { current = it })
                else -> Column(Modifier.fillMaxSize().padding(padding)) {
                    SupportNotice()
                    demo.content()
                }
            }
        }
    }
}

@Composable
private fun DemoList(padding: PaddingValues, onOpen: (Demo) -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    // The smallest useful setup: one light, one material, one geometry.
    val lights = remember {
        listOf(DirectionalLight(Color(0xFFFFD9A0), directionX = -1f, directionY = -1f, directionZ = 0.7f, intensity = 0.5f))
    }
    val material = remember { SurfaceMaterial.diffuse(Color.White.copy(alpha = 0.5f)) }
    val geometry = remember { SurfaceGeometrySpec.convex(shape, thickness = 8.dp, bevelWidth = 10.dp) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!IlluminationScope.isSupported()) item { SupportNotice() }
        items(Demo.entries) { demo ->
            LitSurface(
                lights = lights,
                surfaceMaterial = material,
                surfaceGeometrySpec = geometry,
                shape = shape,
                modifier = Modifier.fillMaxWidth().clip(shape).clickable { onOpen(demo) },
            ) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text(demo.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        demo.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** illuminate() silently draws plain content where it is unsupported, so tell the user why. */
@Composable
private fun SupportNotice() {
    if (!IlluminationScope.isSupported()) {
        Text(
            "Lighting needs Android 13 (API 33) or newer. On this device the content is drawn unlit.",
            modifier = Modifier.padding(16.dp),
            color = MaterialTheme.colorScheme.error,
        )
    }
}
