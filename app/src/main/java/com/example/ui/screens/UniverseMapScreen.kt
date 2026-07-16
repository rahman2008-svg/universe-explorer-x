package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.PlanetData
import com.example.viewmodel.SpaceViewModel
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniverseMapScreen(viewModel: SpaceViewModel) {
    val selectedPlanet by viewModel.selectedPlanet
    val skyMapCategory by viewModel.skyMapCategory
    var subSection by remember { mutableStateOf("solar_system") } // solar_system, sky_map, cinema, planet_surface, labs

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF03001e), Color(0xFF7303c0), Color(0xFFec38bc))
                )
            )
            .padding(16.dp)
    ) {
        // Sub-navigation bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            SubTabItem("Solar System", active = subSection == "solar_system") { subSection = "solar_system" }
            SubTabItem("Sky Map", active = subSection == "sky_map") { subSection = "sky_map" }
            SubTabItem("Space Labs", active = subSection == "labs") { subSection = "labs" }
            SubTabItem("Space Cinema", active = subSection == "cinema") { subSection = "cinema" }
        }

        when (subSection) {
            "solar_system" -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    OrbitSimulator(viewModel = viewModel)

                    // Floating Planet Details Sheet
                    androidx.compose.animation.AnimatedVisibility(
                        visible = selectedPlanet != null,
                        enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp)
                    ) {
                        selectedPlanet?.let { planet ->
                            PlanetDetailCard(planet = planet, onDismiss = { viewModel.selectedPlanet.value = null }) {
                                subSection = "planet_surface"
                            }
                        }
                    }
                }
            }
            "sky_map" -> {
                SkyMapTab(category = skyMapCategory, onCategoryChange = { viewModel.skyMapCategory.value = it })
            }
            "labs" -> {
                SpaceLabsTab()
            }
            "cinema" -> {
                SpaceCinemaTab()
            }
            "planet_surface" -> {
                selectedPlanet?.let { planet ->
                    PlanetSurfaceExplorerView(planet = planet) {
                        subSection = "solar_system"
                    }
                } ?: run {
                    subSection = "solar_system"
                }
            }
        }
    }
}

@Composable
fun SubTabItem(label: String, active: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (active) Color(0x66FFFFFF) else Color(0x1AFFFFFF)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = label,
            color = Color.White,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun OrbitSimulator(viewModel: SpaceViewModel) {
    val planets = viewModel.planetsList
    var rotationAngle by remember { mutableStateOf(0f) }

    // Infinite animation loop for orbital rotation
    val infiniteTransition = rememberInfiniteTransition(label = "orbits")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(40000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbital_angle"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "🌌 Universe Open World Simulator",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "Interactive orbits. Tap a celestial body to explore its atmosphere, mass, and surface.",
            color = Color.LightGray,
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF02010a))
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        // Calculate tap collision
                        val centerX = size.width / 2f
                        val centerY = size.height / 2f
                        val radiusMultiplier = size.width / 2.2f

                        planets.forEachIndexed { index, planet ->
                            val currentAngle = (angle * (1.5f / (index + 1)) + index * 40) * (Math.PI / 180f)
                            val orbitRadius = radiusMultiplier * (0.15f + (index * 0.09f))
                            val planetX = centerX + orbitRadius * cos(currentAngle)
                            val planetY = centerY + orbitRadius * sin(currentAngle)

                            val distance = Math.hypot(offset.x - planetX, offset.y - planetY)
                            if (distance < 40f) {
                                viewModel.selectedPlanet.value = planet
                            }
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val centerX = size.width / 2f
                val centerY = size.height / 2f
                val radiusMultiplier = size.width / 2.2f

                // Draw background stars
                (1..30).forEach { i ->
                    val x = (Math.sin(i.toDouble()) * 0.5 + 0.5) * size.width
                    val y = (Math.cos(i.toDouble() * 3) * 0.5 + 0.5) * size.height
                    drawCircle(Color.White.copy(alpha = 0.4f), radius = 2f, center = Offset(x.toFloat(), y.toFloat()))
                }

                // Draw central Sun
                drawCircle(
                    color = Color(0xFFFFD700),
                    radius = 28f,
                    center = Offset(centerX, centerY)
                )
                drawCircle(
                    color = Color(0xFFFF5722).copy(alpha = 0.3f),
                    radius = 38f,
                    center = Offset(centerX, centerY)
                )

                // Draw Orbits & Planets
                planets.forEachIndexed { index, planet ->
                    val orbitRadius = radiusMultiplier * (0.15f + (index * 0.09f))

                    // Draw orbital line
                    drawCircle(
                        color = Color.White.copy(alpha = 0.12f),
                        radius = orbitRadius.toFloat(),
                        center = Offset(centerX, centerY),
                        style = Stroke(width = 1f)
                    )

                    // Calculate planet current position
                    val currentAngle = (angle * (1.5f / (index + 1)) + index * 40) * (Math.PI / 180f)
                    val planetX = centerX + orbitRadius * cos(currentAngle)
                    val planetY = centerY + orbitRadius * sin(currentAngle)

                    // Draw individual planet sphere
                    val parsedColor = Color(android.graphics.Color.parseColor(planet.colorHex))
                    drawCircle(
                        color = parsedColor,
                        radius = if (planet.name == "Jupiter") 14f else if (planet.name == "Saturn") 12f else 8f,
                        center = Offset(planetX.toFloat(), planetY.toFloat())
                    )

                    // Saturn's Rings
                    if (planet.name == "Saturn") {
                        drawCircle(
                            color = Color(0xAAFFCC80),
                            radius = 20f,
                            center = Offset(planetX.toFloat(), planetY.toFloat()),
                            style = Stroke(width = 3f)
                        )
                    }

                    // Planet shadow effect
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.5f),
                        radius = if (planet.name == "Jupiter") 14f else if (planet.name == "Saturn") 12f else 8f,
                        center = Offset(planetX.toFloat(), planetY.toFloat()),
                        style = Stroke(width = 2f)
                    )
                }
            }

            // Quick legend Overlay
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .background(Color(0x88000000), RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Text("Legend", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                planets.take(5).forEach { planet ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(android.graphics.Color.parseColor(planet.colorHex)))
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(planet.name, color = Color.LightGray, fontSize = 9.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun PlanetDetailCard(planet: PlanetData, onDismiss: () -> Unit, onExploreSurface: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("planet_detail_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xEE0D0B1A))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(android.graphics.Color.parseColor(planet.colorHex)))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "${planet.name} (${planet.bengaliName})",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = planet.type,
                            color = Color.LightGray,
                            fontSize = 11.sp
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Scrollable parameters
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ParameterCol("Mass", planet.mass)
                ParameterCol("Gravity", planet.gravity)
                ParameterCol("Temp", planet.temperature)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Atmosphere: ${planet.atmosphere}",
                color = Color(0xFF81D4FA),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = planet.facts.firstOrNull() ?: "",
                color = Color.White,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(
                    onClick = onExploreSurface,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).padding(end = 4.dp)
                ) {
                    Icon(Icons.Default.Landscape, contentDescription = "Surface")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Surface Tour", fontSize = 11.sp)
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FFFFFF)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).padding(start = 4.dp)
                ) {
                    Text("OK", fontSize = 11.sp, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun ParameterCol(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(Color(0x11FFFFFF), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Text(label, color = Color.LightGray, fontSize = 9.sp)
        Text(value, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

@Composable
fun SkyMapTab(category: String, onCategoryChange: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text("🗺️ Real Sky Map Explorer", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("Interactive deep space map. Observe constellation zodiac alignment and solar eclipses.", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))

        // Options Row
        LazyRow(modifier = Modifier.padding(bottom = 12.dp)) {
            val items = listOf("Constellations", "Major Stars", "Moon Phases", "Eclipse Details")
            items(items) { item ->
                Card(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .clickable { onCategoryChange(item) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (category == item) Color(0xFFE91E63) else Color(0x22FFFFFF)
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(item, color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }
        }

        // Sky Canvas Layout
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF01010a))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f

                // Draw concentric grid lines
                drawCircle(Color.White.copy(alpha = 0.05f), radius = cx * 0.4f, style = Stroke(width = 1f))
                drawCircle(Color.White.copy(alpha = 0.05f), radius = cx * 0.7f, style = Stroke(width = 1f))

                when (category) {
                    "Constellations" -> {
                        // Draw Ursa Major
                        val stars = listOf(
                            Offset(cx - 100, cy - 80),
                            Offset(cx - 60, cy - 70),
                            Offset(cx - 30, cy - 40),
                            Offset(cx - 20, cy),
                            Offset(cx + 40, cy + 10),
                            Offset(cx + 60, cy - 30),
                            Offset(cx + 20, cy - 40),
                            Offset(cx - 20, cy)
                        )
                        stars.forEach { drawCircle(Color.Cyan, radius = 4f, center = it) }
                        for (i in 0 until stars.size - 1) {
                            drawLine(Color.Cyan.copy(alpha = 0.3f), stars[i], stars[i + 1], strokeWidth = 2f)
                        }

                        // Orion Belt
                        val orion = listOf(
                            Offset(cx + 100, cy + 80),
                            Offset(cx + 120, cy + 85),
                            Offset(cx + 140, cy + 90)
                        )
                        orion.forEach { drawCircle(Color.White, radius = 5f, center = it) }
                    }
                    "Major Stars" -> {
                        // Polaris, Sirius, Betelgeuse, Alpha Centauri
                        drawCircle(Color(0xFF81D4FA), radius = 8f, center = Offset(cx - 40, cy - 90)) // Sirius
                        drawCircle(Color(0xFFFFCC80), radius = 7f, center = Offset(cx + 120, cy + 40)) // Betelgeuse
                        drawCircle(Color.White, radius = 6f, center = Offset(cx - 110, cy + 60)) // Rigel
                        drawCircle(Color(0xFFFFE082), radius = 5f, center = Offset(cx + 20, cy - 120)) // Polaris
                    }
                    "Moon Phases" -> {
                        // Draw full moon and crescent moons
                        drawCircle(Color(0xFFFFF9C4), radius = 40f, center = Offset(cx, cy))
                        // Draw shadow overlay for crescent
                        drawCircle(Color.Black.copy(alpha = 0.85f), radius = 38f, center = Offset(cx - 15, cy))
                    }
                    "Eclipse Details" -> {
                        // Solar Eclipse visual representation
                        drawCircle(Color(0xFFFFD54F), radius = 45f, center = Offset(cx, cy)) // Sun
                        drawCircle(Color(0xFF0A0A14), radius = 44f, center = Offset(cx - 4, cy)) // Moon obscuring
                        drawCircle(Color(0x88FFB74D), radius = 52f, center = Offset(cx, cy), style = Stroke(width = 3f)) // Corona Glow
                    }
                }
            }

            // Explanatory Floating Text Label
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
                    .background(Color(0xAA000000), RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Text(
                    text = when (category) {
                        "Constellations" -> "Viewing: Ursa Major & Orion's Belt. Visible in North Hemisphere."
                        "Major Stars" -> "Sirius (Alpha Canis Majoris) is the brightest star in the night sky."
                        "Moon Phases" -> "Current Phase: Waxing Crescent. 18% Illumination."
                        else -> "Solar Eclipse: Moon aligns between Earth and Sun. Direct eye safety mandatory!"
                    },
                    color = Color.White,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun SpaceLabsTab() {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Text("🔬 Interactive Laboratories", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Detailed diagrams and biological/physical layers of major objects.", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))
        }

        item {
            LaboratoryCard(
                title = "☀️ Sun Laboratory & Solar Winds",
                description = "Explore layers: Core (fusion engine), Radiative zone, Convective zone, Photosphere, Chromosphere, and Corona. Learn about sunspots and solar flare cycles.",
                details = listOf("Core: 15 Million °C", "Sunspots: Cooler magnetic knots", "Solar Winds: Charge streams warping Earth's magnetosphere.")
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        item {
            LaboratoryCard(
                title = "🌍 Earth Core & Oceans",
                description = "Anatomy of our sanctuary. Core, mantle, active crust plates, magnetic shield boundaries, ozone protection, and global oceans dynamic loops.",
                details = listOf("Outer Core: Liquid iron dynamo", "Tectonic Plates: Moving 2-5cm/yr", "Atmosphere Layers: Troposphere to Exosphere")
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        item {
            LaboratoryCard(
                title = "🕳️ Black Hole event horizon",
                description = "Gravity so heavy even light cannot escape. Learn about Singularity, Accretion Disk, Event Horizon (Schwarzschild radius), and famous targets like Sagittarius A*.",
                details = listOf("Singularity: Infinite density center", "Accretion Disk: Swirling glowing matter", "Hawking Radiation: Slow quantum evaporation")
            )
        }
    }
}

@Composable
fun LaboratoryCard(title: String, description: String, details: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x33FFFFFF))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(description, color = Color.LightGray, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
            Spacer(modifier = Modifier.height(8.dp))
            details.forEach { detail ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    Icon(Icons.Default.Adjust, contentDescription = "bullet", tint = Color(0xFFE91E63), modifier = Modifier.size(10.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(detail, color = Color.White, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
fun SpaceCinemaTab() {
    val videos = listOf(
        SpaceVideo("Grand Tour of the Solar System", "Voyage through gas giants and asteroid belts.", "12:45"),
        SpaceVideo("Mars Rover: 1000 Days on Mars", "Stunning panoramic high-resolution Martian soil clips.", "08:20"),
        SpaceVideo("James Webb Infrared Galaxy Tour", "Peering into the first cosmic dawn 13.5B years ago.", "15:30"),
        SpaceVideo("Inside a Black Hole", "Mathematical visualization of space-time warping.", "10:15")
    )

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Text("🎥 Space Cinema Room", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("High-fidelity immersive offline tours and documentaries.", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))
        }

        items(videos) { video ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0x22FFFFFF))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(video.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(video.desc, color = Color.LightGray, fontSize = 10.sp)
                    }
                    Text(
                        text = video.duration,
                        color = Color(0xFFE91E63),
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
        }
    }
}

data class SpaceVideo(val title: String, val desc: String, val duration: String)

@Composable
fun PlanetSurfaceExplorerView(planet: PlanetData, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text("Surface Explorer: ${planet.name}", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F0E1A))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Black, Color(android.graphics.Color.parseColor(planet.colorHex)).copy(alpha = 0.3f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Landscape,
                            contentDescription = "Panoramic",
                            tint = Color(android.graphics.Color.parseColor(planet.colorHex)),
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("360° Virtual Panoramic View", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Simulating atmospheric scattering and surface conditions", color = Color.LightGray, fontSize = 10.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Major Geological Features:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))

                planet.features.forEach { feature ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .background(Color(0x11FFFFFF), RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Explore, contentDescription = "Feature", tint = Color(0xFFE91E63))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(feature, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Surface geological anomaly of high scientific importance.", color = Color.LightGray, fontSize = 10.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Discovery History: ${planet.history}",
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}
