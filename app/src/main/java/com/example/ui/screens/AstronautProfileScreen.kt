package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CustomPlanetEntity
import com.example.viewmodel.SpaceViewModel

@Composable
fun AstronautProfileScreen(viewModel: SpaceViewModel) {
    var activeSubTab by remember { mutableStateOf("profile") } // profile, planet_creator, achievements

    val profileState by viewModel.profile.collectAsState()
    val customPlanets by viewModel.customPlanets.collectAsState()
    val achievements by viewModel.achievements.collectAsState()

    val profile = profileState ?: return // wait for load

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF03001E), Color(0xFF1E1B3A), Color(0xFF02000A))
                )
            )
            .padding(16.dp)
    ) {
        // Toggle sub-navigation bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            SubTabItem("🧑‍🚀 Profile", active = activeSubTab == "profile") { activeSubTab = "profile" }
            SubTabItem("🪐 Planet Creator", active = activeSubTab == "planet_creator") { activeSubTab = "planet_creator" }
            SubTabItem("🏆 Achievements", active = activeSubTab == "achievements") { activeSubTab = "achievements" }
        }

        when (activeSubTab) {
            "profile" -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        Text("🧑‍🚀 Become an Astronaut Mode", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Complete missions to climb the astronaut career ladder.", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 16.dp))
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0x33FFFFFF))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFE91E63)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Face, contentDescription = "Avatar", tint = Color.White, modifier = Modifier.size(36.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(profile.username, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text("Rank: ${profile.role}", color = Color(0xFFFFD54F), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    ProfileStatItem("🪙 Coins", "${profile.coins}")
                                    ProfileStatItem("⛽ Fuel", "${profile.fuel}L")
                                    ProfileStatItem("⚙️ Parts", "${profile.rocketParts}")
                                    ProfileStatItem("🎯 Level", "${profile.level}")
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { viewModel.claimDailyReward() },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63))
                                ) {
                                    Icon(Icons.Default.CardGiftcard, contentDescription = "Gift")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Claim Daily Rewards (+🪙50, +⛽20)")
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(20.dp))
                        Text("🏆 Space Career Ladder Journey", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("Missions required to trigger rank promotion:", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))

                        val roles = listOf(
                            "Earth Student" to "0 Missions",
                            "Space Cadet" to "2 Missions",
                            "Mission Specialist" to "3 Missions",
                            "Astronaut" to "4 Missions",
                            "Space Commander" to "5+ Missions"
                        )

                        roles.forEach { (roleName, req) ->
                            val isCurrent = profile.role == roleName
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .background(
                                        if (isCurrent) Color(0x33E91E63) else Color(0x11FFFFFF),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(roleName, color = Color.White, fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal, fontSize = 12.sp)
                                Text(req, color = if (isCurrent) Color(0xFFFFD54F) else Color.LightGray, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
            "planet_creator" -> {
                var planetName by remember { mutableStateOf("") }
                var size by remember { mutableStateOf(1.0f) }
                var hasRings by remember { mutableStateOf(false) }
                var moonsCount by remember { mutableStateOf(0) }
                var selectedAtmosphere by remember { mutableStateOf("Oxygen-Rich") }
                var colorHex by remember { mutableStateOf("#2B65EC") } // Default Earth Blue

                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        Text("🪐 Planet Creator Forge", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Forge custom planets (Cost: 50 coins) and persist them in your pocket galaxy.", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0x22FFFFFF))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("New Planet Specifications:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = planetName,
                                    onValueChange = { planetName = it },
                                    label = { Text("Planet Name", color = Color.White) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color(0xFFE91E63),
                                        unfocusedBorderColor = Color.LightGray
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("planet_name_input")
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Size slider
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Planet Size (M⊕):", color = Color.LightGray, fontSize = 11.sp)
                                    Text("${String.format("%.1f", size)}x Earth Size", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                                Slider(
                                    value = size,
                                    onValueChange = { size = it },
                                    valueRange = 0.5f..5f,
                                    colors = SliderDefaults.colors(thumbColor = Color(0xFFE91E63), activeTrackColor = Color(0xFFE91E63))
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                // Moons count selection
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Number of Moons:", color = Color.LightGray, fontSize = 11.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { if (moonsCount > 0) moonsCount-- }) {
                                            Icon(Icons.Default.Remove, contentDescription = "Dec", tint = Color.White)
                                        }
                                        Text("$moonsCount", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        IconButton(onClick = { moonsCount++ }) {
                                            Icon(Icons.Default.Add, contentDescription = "Inc", tint = Color.White)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Rings switch
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Possesses Ice-Rock Rings:", color = Color.LightGray, fontSize = 11.sp)
                                    Switch(
                                        checked = hasRings,
                                        onCheckedChange = { hasRings = it },
                                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFFE91E63))
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Atmosphere dropdown replacement using row toggles
                                Text("Atmosphere Layer:", color = Color.LightGray, fontSize = 11.sp)
                                Row(modifier = Modifier.padding(vertical = 4.dp)) {
                                    val atmosList = listOf("Oxygen-Rich", "Carbon Oxide", "Methane Gas")
                                    atmosList.forEach { at ->
                                        Card(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(horizontal = 2.dp)
                                                .clickable { selectedAtmosphere = at },
                                            colors = CardDefaults.cardColors(containerColor = if (selectedAtmosphere == at) Color(0xFFE91E63) else Color(0x11FFFFFF))
                                        ) {
                                            Text(at, color = Color.White, fontSize = 9.sp, modifier = Modifier.padding(6.dp), textAlign = TextAlign.Center)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Color choosing
                                Text("Planet Visual Color Theme:", color = Color.LightGray, fontSize = 11.sp)
                                Row(modifier = Modifier.padding(vertical = 4.dp)) {
                                    val colors = listOf("#2B65EC" to "Cyan", "#C1440E" to "Rusty", "#E2BF7D" to "Saturn Gold", "#D1F3F5" to "Uranus Cyan")
                                    colors.forEach { (hex, name) ->
                                        Card(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(horizontal = 2.dp)
                                                .clickable { colorHex = hex },
                                            colors = CardDefaults.cardColors(containerColor = if (colorHex == hex) Color(0xFFE91E63) else Color(0x11FFFFFF))
                                        ) {
                                            Text(name, color = Color.White, fontSize = 9.sp, modifier = Modifier.padding(6.dp), textAlign = TextAlign.Center)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Button(
                                    onClick = {
                                        if (planetName.isNotBlank() && profile.coins >= 50) {
                                            viewModel.forgeCustomPlanet(
                                                name = planetName,
                                                size = size,
                                                colorHex = colorHex,
                                                rings = hasRings,
                                                atmosphere = selectedAtmosphere,
                                                moons = moonsCount,
                                                gravity = size * 9.8f
                                            )
                                            planetName = ""
                                        }
                                    },
                                    enabled = planetName.isNotBlank() && profile.coins >= 50,
                                    modifier = Modifier.fillMaxWidth().testTag("forge_planet_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63))
                                ) {
                                    Text("FORGE PLANET (Costs 🪙 50)")
                                }
                            }
                        }
                    }

                    // Display created custom planets
                    item {
                        Spacer(modifier = Modifier.height(18.dp))
                        Text("🌌 Your Forged Planets in Space Orbit:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    if (customPlanets.isEmpty()) {
                        item {
                            Text("No custom planets forged yet. Create specifications above!", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
                        }
                    } else {
                        items(customPlanets) { planet ->
                            CustomPlanetRow(planet = planet) {
                                viewModel.deleteCustomPlanet(planet)
                            }
                        }
                    }
                }
            }
            "achievements" -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Text("🏆 Universe Achievement Hall", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Your completed space milestones, trophies, and flight certificates.", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))

                    LazyColumn {
                        items(achievements) { ach ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (ach.isUnlocked) Color(0x33E91E63) else Color(0x11FFFFFF)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = ach.badgeIcon,
                                        fontSize = 28.sp,
                                        modifier = Modifier.padding(end = 12.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ach.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(ach.description, color = Color.LightGray, fontSize = 10.sp)
                                    }
                                    if (ach.isUnlocked) {
                                        Icon(Icons.Default.Stars, contentDescription = "Unlocked", tint = Color(0xFFFFD700))
                                    } else {
                                        Icon(Icons.Default.Lock, contentDescription = "Locked", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color.LightGray, fontSize = 11.sp)
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
fun CustomPlanetRow(planet: CustomPlanetEntity, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x11FFFFFF))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color(android.graphics.Color.parseColor(planet.colorHex)))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(planet.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    "Size: ${planet.size}x | Moons: ${planet.moonsCount} | Rings: ${if (planet.hasRings) "Yes" else "No"} | Atmos: ${planet.atmosphereType}",
                    color = Color.LightGray,
                    fontSize = 10.sp
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(18.dp))
            }
        }
    }
}
