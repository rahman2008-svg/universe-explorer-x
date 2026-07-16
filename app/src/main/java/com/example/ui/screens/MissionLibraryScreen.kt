package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SpaceMissionEntity
import com.example.viewmodel.SpaceViewModel

@Composable
fun MissionLibraryScreen(viewModel: SpaceViewModel) {
    var activeSubTab by remember { mutableStateOf("missions") } // missions, news, museum

    val missions by viewModel.missions.collectAsState()
    val news = viewModel.spaceNews
    val dailyFacts = viewModel.dailyFacts
    var currentFactIndex by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF040212), Color(0xFF130E26), Color(0xFF06040C))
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
            SubTabItem("🚀 Mission Library", active = activeSubTab == "missions") { activeSubTab = "missions" }
            SubTabItem("📰 Space News", active = activeSubTab == "news") { activeSubTab = "news" }
            SubTabItem("🏛️ Space Museum", active = activeSubTab == "museum") { activeSubTab = "museum" }
        }

        when (activeSubTab) {
            "missions" -> {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    // Daily Fact banner
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0x33FFFFFF)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("📖 Daily Space Facts", color = Color(0xFFE91E63), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    IconButton(
                                        onClick = { currentFactIndex = (currentFactIndex + 1) % dailyFacts.size },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = "Next Fact", tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = dailyFacts[currentFactIndex],
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }

                    item {
                        Text("🚀 Space Mission Academy", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Complete historical space missions to earn rewards and level up your rank.", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))
                    }

                    items(missions) { mission ->
                        MissionRow(mission = mission) {
                            viewModel.completeMission(mission)
                        }
                    }

                    // Historical Space Timeline
                    item {
                        Spacer(modifier = Modifier.height(18.dp))
                        Text("📜 Space Exploration Timeline", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Major historical landmarks that shaped human knowledge.", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))

                        TimelineItem("1957", "Sputnik 1 Launch", "Soviet Union launches the first artificial satellite, igniting the Space Age.")
                        TimelineItem("1969", "Apollo 11 Moon Landing", "Neil Armstrong and Buzz Aldrin walk on the Moon.")
                        TimelineItem("1990", "Hubble Space Telescope", "Deployed in low orbit, capturing pristine deep space visuals.")
                        TimelineItem("2000", "ISS Crew Occupancy", "First permanent astronaut crew docks with the International Space Station.")
                        TimelineItem("2021", "James Webb Space Telescope", "Launched infrared observatory peering into first stars/galaxies.")
                        TimelineItem("2026", "Artemis Program Launches", "Securing permanent moon base logistics and gateway orbiters.")
                    }
                }
            }
            "news" -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        Text("📰 Space News Desk", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Latest live reports from agencies and flight providers.", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))
                    }

                    items(news) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0x22FFFFFF))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(item.source, color = Color(0xFFE91E63), fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    Text(item.timeAgo, color = Color.LightGray, fontSize = 9.sp)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(item.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(item.description, color = Color.LightGray, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
            "museum" -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        Text("🏛️ Space & Planetary Museum", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Explore structural mockups of legendary lunar and asteroidal rock targets.", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 16.dp))
                    }

                    item {
                        MuseumCard("🌙 Moon Rock Fragment", "Collected during Apollo 15 mission in 1971 from Hadley Rille. Composed of anorthosite rock rich in calcium-aluminum silicates.", "Age: ~4.5 Billion years")
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    item {
                        MuseumCard("☄️ Martian Meteorite Zagami", "Fell in Nigeria in 1962. Crystallized basalt volcanic rock ejected from Martian surface via asteroid collision.", "Type: Shergottite")
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    item {
                        MuseumCard("🛰️ Sputnik 1 Structural Model", "Prismatic spherical aluminum shell measuring 58cm diameter with four external dual whisker antennas.", "Mission length: 3 months")
                    }
                }
            }
        }
    }
}

@Composable
fun MissionRow(mission: SpaceMissionEntity, onComplete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x22FFFFFF))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(mission.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                if (mission.isCompleted) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Done", tint = Color.Green, modifier = Modifier.size(18.dp))
                } else {
                    Button(
                        onClick = onComplete,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(24.dp)
                    ) {
                        Text("Fly Mission", fontSize = 9.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(mission.description, color = Color.LightGray, fontSize = 10.sp, lineHeight = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Rewards: 🪙 ${mission.coinsReward} | ⚙️ ${mission.partsReward} parts",
                    color = Color(0xFFFFD54F),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (mission.isCompleted) "Completed" else "Available",
                    color = if (mission.isCompleted) Color.Green else Color.LightGray,
                    fontSize = 9.sp
                )
            }
        }
    }
}

@Composable
fun TimelineItem(year: String, event: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(50.dp)
        ) {
            Text(year, color = Color(0xFFE91E63), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(30.dp)
                    .background(Color.White.copy(alpha = 0.2f))
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(event, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(desc, color = Color.LightGray, fontSize = 10.sp)
        }
    }
}

@Composable
fun MuseumCard(title: String, description: String, stat: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0x15FFFFFF))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(description, color = Color.LightGray, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(stat, color = Color(0xFFE91E63), fontWeight = FontWeight.Bold, fontSize = 10.sp)
        }
    }
}
