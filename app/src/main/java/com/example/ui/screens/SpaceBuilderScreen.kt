package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.SpaceViewModel

@Composable
fun SpaceBuilderScreen(viewModel: SpaceViewModel) {
    var builderTab by remember { mutableStateOf("rocket") } // rocket, mars_colony, space_station

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F0C20), Color(0xFF15102A), Color(0xFF05020A))
                )
            )
            .padding(16.dp)
    ) {
        // Toggle top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            SubTabItem("🚀 Rocket Builder", active = builderTab == "rocket") { builderTab = "rocket" }
            SubTabItem("🔴 Mars Colony", active = builderTab == "mars_colony") { builderTab = "mars_colony" }
            SubTabItem("🛰️ Station & Moon", active = builderTab == "space_station") { builderTab = "space_station" }
        }

        when (builderTab) {
            "rocket" -> RocketBuilderView(viewModel)
            "mars_colony" -> MarsColonyView(viewModel)
            "space_station" -> StationMoonBuilderView(viewModel)
        }
    }
}

@Composable
fun RocketBuilderView(viewModel: SpaceViewModel) {
    val design by viewModel.rocketDesign
    val launchState by viewModel.rocketLaunchState
    val progress by viewModel.launchProgress
    val speed by viewModel.launchSpeed
    val altitude by viewModel.launchAltitude
    val logs by viewModel.launchLog
    val profile by viewModel.profile.collectAsState()

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Text("🚀 Rocket Builder & Launch Simulation", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Customize your modules and launch into low orbit.", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))

            // Inventory warning or display
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .background(Color(0x11FFFFFF), RoundedCornerShape(8.dp))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Required to Launch: 15 Fuel (H-3) & 1 Spare Part", color = Color.LightGray, fontSize = 10.sp)
                Text(
                    "You: ⛽ ${profile?.fuel ?: 0} Fuel | ⚙️ ${profile?.rocketParts ?: 0} Parts",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (launchState == "Idle") {
            item {
                Text("Select Propulsion Engine:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(modifier = Modifier.padding(vertical = 6.dp)) {
                    val engines = listOf("Raptor-X v3", "Merlin 1D", "F-1 Liquid")
                    engines.forEach { eng ->
                        Spacer(modifier = Modifier.width(4.dp))
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.selectRocketEngine(eng) },
                            colors = CardDefaults.cardColors(containerColor = if (design.engine == eng) Color(0xFFE91E63) else Color(0x22FFFFFF))
                        ) {
                            Text(eng, color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(8.dp), textAlign = TextAlign.Center)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            item {
                Text("Select Fuel Tank Size:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(modifier = Modifier.padding(vertical = 6.dp)) {
                    val tanks = listOf("Small Deuterium", "Medium Deuterium", "Heavy Starship")
                    tanks.forEach { tank ->
                        Spacer(modifier = Modifier.width(4.dp))
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.selectRocketFuel(tank) },
                            colors = CardDefaults.cardColors(containerColor = if (design.fuelTank == tank) Color(0xFFE91E63) else Color(0x22FFFFFF))
                        ) {
                            Text(tank, color = Color.White, fontSize = 10.sp, modifier = Modifier.padding(8.dp), textAlign = TextAlign.Center)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            item {
                Text("Select Solid Boosters Layout:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(modifier = Modifier.padding(vertical = 6.dp)) {
                    val boosters = listOf(0, 2, 4)
                    boosters.forEach { count ->
                        Spacer(modifier = Modifier.width(4.dp))
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.selectRocketBoosters(count) },
                            colors = CardDefaults.cardColors(containerColor = if (design.boosters == count) Color(0xFFE91E63) else Color(0x22FFFFFF))
                        ) {
                            Text("$count Boosters", color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(8.dp), textAlign = TextAlign.Center)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            item {
                Text("Select Mission Payload:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(modifier = Modifier.padding(vertical = 6.dp)) {
                    val payloads = listOf("Crew Capsule II", "James Webb Sat", "Artemis Rover")
                    payloads.forEach { load ->
                        Spacer(modifier = Modifier.width(4.dp))
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.selectRocketPayload(load) },
                            colors = CardDefaults.cardColors(containerColor = if (design.payload == load) Color(0xFFE91E63) else Color(0x22FFFFFF))
                        ) {
                            Text(load, color = Color.White, fontSize = 10.sp, modifier = Modifier.padding(8.dp), textAlign = TextAlign.Center)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            item {
                Button(
                    onClick = { viewModel.launchRocket() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rocket_launch_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63))
                ) {
                    Icon(Icons.Default.RocketLaunch, contentDescription = "Launch")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("IGNITION & LAUNCH", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            // Live Launch telemetry representation
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF03010C))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Telemetry: $launchState",
                                color = if (launchState == "Success") Color.Green else if (launchState == "Failed") Color.Red else Color.Cyan,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            CircularProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.size(24.dp),
                                color = Color(0xFFE91E63),
                                trackColor = Color.DarkGray
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            TelemetryBox("Speed", "$speed km/h")
                            TelemetryBox("Altitude", "${String.format("%.1f", altitude)} km")
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Live Flight Command Log:", color = Color.LightGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black)
                                .padding(8.dp)
                        ) {
                            LazyColumn(reverseLayout = true) {
                                items(logs.reversed()) { log ->
                                    Text(
                                        text = "> $log",
                                        color = Color.Green,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (launchState == "Success" || launchState == "Failed") {
                            Button(
                                onClick = { viewModel.resetRocketLaunch() },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FFFFFF))
                            ) {
                                Text("Return to Assembly", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TelemetryBox(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(Color(0x11FFFFFF), RoundedCornerShape(8.dp))
            .padding(12.dp)
            .width(100.dp)
    ) {
        Text(label, color = Color.LightGray, fontSize = 10.sp)
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun MarsColonyView(viewModel: SpaceViewModel) {
    val colony by viewModel.marsColony
    val activeModule by viewModel.activeColonyModule
    val profile by viewModel.profile.collectAsState()

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Text("🔴 Mars Colony Tycoon Builder", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Manage basic life support systems and upgrade modules to grow colony population.", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))

            // Resource grid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .background(Color(0x11FFFFFF), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ColonyMetric("💧 Water", "${colony.water}L")
                ColonyMetric("🌾 Food", "${colony.food}kg")
                ColonyMetric("💨 Oxygen", "${colony.oxygen}m³")
                ColonyMetric("⚡ Energy", "${colony.energy}kW")
            }
        }

        item {
            // Population banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFC1440E))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Active Population:", color = Color.White, fontSize = 11.sp)
                        Text("${colony.population} Colonists", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                    Icon(Icons.Default.People, contentDescription = "Colonists", tint = Color.White, modifier = Modifier.size(36.dp))
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
            Text("Upgrade Life Support Modules:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text("Upgrading modules costs 40 Coins. Increases resources and attracts colonists.", color = Color.LightGray, fontSize = 10.sp, modifier = Modifier.padding(bottom = 8.dp))

            // Sub-selection for upgrade
            val modules = listOf("Habitation", "Greenhouse", "Solar Panel", "Water Extractor")
            LazyRow {
                items(modules) { mod ->
                    Card(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clickable { viewModel.activeColonyModule.value = mod },
                        colors = CardDefaults.cardColors(containerColor = if (activeModule == mod) Color(0xFFE91E63) else Color(0x22FFFFFF))
                    ) {
                        Text(mod, color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(10.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Detail and action for selected module upgrade
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0x33FFFFFF))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Module: $activeModule", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when (activeModule) {
                            "Greenhouse" -> "Hydroponic greenhouse arrays that generate organic vegetation and feed colonists."
                            "Solar Panel" -> "Photovoltaic collectors absorbing solar energy to run the dome heating grids."
                            "Water Extractor" -> "Permafrost melting drills extracting liquid water from deep subterranean aquifers."
                            else -> "Atmospheric pressure-sealed habitat quarters keeping colonists safe."
                        },
                        color = Color.LightGray,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Upgrade Cost: 🪙 40 Coins", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Button(
                            onClick = { viewModel.upgradeMarsModule(activeModule) },
                            enabled = (profile?.coins ?: 0) >= 40,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC1440E))
                        ) {
                            Text("UPGRADE MODULE")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ColonyMetric(icon: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 11.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
fun StationMoonBuilderView(viewModel: SpaceViewModel) {
    val stationModules by viewModel.stationModules
    val moonBaseModules by viewModel.moonBaseModules
    val profile by viewModel.profile.collectAsState()

    var activeSubTab by remember { mutableStateOf("station") } // station, moon

    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
            TextButton(onClick = { activeSubTab = "station" }) {
                Text(
                    "Space Station Builder",
                    color = if (activeSubTab == "station") Color(0xFFE91E63) else Color.LightGray,
                    fontWeight = if (activeSubTab == "station") FontWeight.Bold else FontWeight.Normal
                )
            }
            TextButton(onClick = { activeSubTab = "moon" }) {
                Text(
                    "Moon Base Builder",
                    color = if (activeSubTab == "moon") Color(0xFFE91E63) else Color.LightGray,
                    fontWeight = if (activeSubTab == "moon") FontWeight.Bold else FontWeight.Normal
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (activeSubTab == "station") {
            Text("🛰️ Orbit Space Station Designer", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("Add modular chambers (Cost: 30 Coins). Construct habitable space labs.", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))

            // Show active modules
            Text("Station Layout:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            FlowRow(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                stationModules.forEach { mod ->
                    Card(
                        modifier = Modifier.padding(4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF03A9F4))
                    ) {
                        Text(mod, color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(8.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("Available Modules to Build:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            val buildable = listOf("Science Lab", "Living Module", "Solar Array", "Docking Port", "Robotic Arm Canopy")
            buildable.forEach { module ->
                val alreadyBuilt = stationModules.contains(module)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(Color(0x11FFFFFF), RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(module, color = Color.White, fontSize = 12.sp)
                    Button(
                        onClick = { viewModel.addStationModule(module) },
                        enabled = !alreadyBuilt && (profile?.coins ?: 0) >= 30,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63))
                    ) {
                        Text(if (alreadyBuilt) "Built" else "Build (🪙30)", fontSize = 10.sp)
                    }
                }
            }
        } else {
            Text("🏠 Lunar Moon Base Constructor", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("Design a base layout on the lunar south pole (Cost: 30 Coins).", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))

            // Show active modules
            Text("Base Layout:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            FlowRow(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                moonBaseModules.forEach { mod ->
                    Card(
                        modifier = Modifier.padding(4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF9E9E9E))
                    ) {
                        Text(mod, color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(8.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("Available Base Modules to Build:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            val buildable = listOf("Habitat Dome", "Hydroponic Greenhouse", "Solar Power Array", "Rover Garage", "Comms Satellite Dish")
            buildable.forEach { module ->
                val alreadyBuilt = moonBaseModules.contains(module)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(Color(0x11FFFFFF), RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(module, color = Color.White, fontSize = 12.sp)
                    Button(
                        onClick = { viewModel.addMoonBaseModule(module) },
                        enabled = !alreadyBuilt && (profile?.coins ?: 0) >= 30,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63))
                    ) {
                        Text(if (alreadyBuilt) "Built" else "Build (🪙30)", fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

// Simple FlowRow helper for multi-item modules wrapping
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.Start,
        maxItemsInEachRow = 3,
        content = { content() }
    )
}
