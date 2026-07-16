package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
fun LearningScreen(viewModel: SpaceViewModel) {
    var activeSubTab by remember { mutableStateOf("quiz") } // quiz, physics, time_travel

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0D0B1C), Color(0xFF191436), Color(0xFF03010C))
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
            SubTabItem("🎓 Space Quiz", active = activeSubTab == "quiz") { activeSubTab = "quiz" }
            SubTabItem("🧪 Physics Lab", active = activeSubTab == "physics") { activeSubTab = "physics" }
            SubTabItem("🕰️ Time Travel", active = activeSubTab == "time_travel") { activeSubTab = "time_travel" }
        }

        when (activeSubTab) {
            "quiz" -> SolarSystemQuizView(viewModel)
            "physics" -> PhysicsLabView(viewModel)
            "time_travel" -> TimeTravelView(viewModel)
        }
    }
}

@Composable
fun SolarSystemQuizView(viewModel: SpaceViewModel) {
    val currentIndex by viewModel.currentQuestionIndex
    val selectedAns by viewModel.selectedAnswerIndex
    val isFinished by viewModel.isQuizFinished
    val score by viewModel.quizScore
    val questions = viewModel.quizQuestions

    Column(modifier = Modifier.fillMaxSize()) {
        Text("🎓 Solar System Quiz & Space Challenges", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("Test your galactic knowledge and win 🪙 100 coins for a perfect score!", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 16.dp))

        if (!isFinished) {
            val q = questions[currentIndex]
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0x22FFFFFF))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Question ${currentIndex + 1} of ${questions.size}",
                        color = Color(0xFFE91E63),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = q.question,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    q.options.forEachIndexed { index, option ->
                        val isSelected = selectedAns == index
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable { viewModel.submitQuizAnswer(index) },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) Color(0xFFE91E63) else Color(0x11FFFFFF)
                            )
                        ) {
                            Text(
                                text = option,
                                color = Color.White,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Button(
                        onClick = { viewModel.nextQuizQuestion() },
                        enabled = selectedAns != -1,
                        modifier = Modifier.fillMaxWidth().testTag("quiz_next_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63))
                    ) {
                        Text(if (currentIndex == questions.size - 1) "Finish Quiz" else "Next Question")
                    }
                }
            }
        } else {
            // Result screen
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0x33FFFFFF))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (score >= 4) Icons.Default.EmojiEvents else Icons.Default.SentimentDissatisfied,
                        contentDescription = "Quiz Over",
                        tint = if (score >= 4) Color(0xFFFFD700) else Color.LightGray,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Quiz Completed!", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Your Score: $score / ${questions.size}",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (score == 5) "Galaxy Sage! You've unlocked the Golden Trophy and claimed 🪙 100 Coins!" 
                        else if (score >= 3) "Well done cadet! Practice more to secure a perfect score."
                        else "Astronomy needs training. Read the Solar System facts and retry!",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { viewModel.restartQuiz() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63))
                    ) {
                        Text("Retry Quiz")
                    }
                }
            }
        }
    }
}

@Composable
fun PhysicsLabView(viewModel: SpaceViewModel) {
    var mass by viewModel.physicsPlanetMass
    var radius by viewModel.physicsOrbitRadius
    val gravity by viewModel.calculatedGravity
    val escapeVel by viewModel.calculatedEscapeVelocity
    val orbitPeriod by viewModel.calculatedOrbitPeriod

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Text("🧪 Orbital Physics Laboratory", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Explore Kepler's laws, Newtonian gravity, and escape velocity calculations dynamically.", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 16.dp))
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0x22FFFFFF))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Interactive Sliders:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Slider 1: Planet Mass
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Planet Mass (relative to Earth):", color = Color.LightGray, fontSize = 11.sp)
                        Text("${String.format("%.1f", mass)} M⊕", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    Slider(
                        value = mass,
                        onValueChange = { mass = it },
                        valueRange = 0.1f..15f,
                        colors = SliderDefaults.colors(thumbColor = Color(0xFFE91E63), activeTrackColor = Color(0xFFE91E63))
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Slider 2: Orbit Radius
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Orbit Distance (Astronomical Units):", color = Color.LightGray, fontSize = 11.sp)
                        Text("${String.format("%.2f", radius)} AU", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    Slider(
                        value = radius,
                        onValueChange = { radius = it },
                        valueRange = 0.2f..5f,
                        colors = SliderDefaults.colors(thumbColor = Color(0xFFE91E63), activeTrackColor = Color(0xFFE91E63))
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            Text("Dynamically Calculated Outputs:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(8.dp))

            PhysicsOutputRow("Surface Gravity (g)", "${String.format("%.2f", gravity)} m/s²", "Formula: g = G * M / R²")
            PhysicsOutputRow("Escape Velocity", "${String.format("%.1f", escapeVel)} km/s", "Formula: v = √(2 * G * M / R)")
            PhysicsOutputRow("Orbit Period", "${String.format("%.1f", orbitPeriod)} Days", "Kepler's 3rd Law: T² ∝ a³")
        }
    }
}

@Composable
fun PhysicsOutputRow(label: String, value: String, description: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x11FFFFFF))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(description, color = Color.LightGray, fontSize = 9.sp)
            }
            Text(value, color = Color(0xFFE91E63), fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = FontFamily.Monospace)
        }
    }
}

@Composable
fun TimeTravelView(viewModel: SpaceViewModel) {
    val era by viewModel.timeTravelEra
    val eras = listOf("Big Bang", "Solar System Formation", "Dinosaur Sky", "Present Day", "Future Missions")

    Column(modifier = Modifier.fillMaxSize()) {
        Text("🕰️ Universe Time Travel", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("Observe how the cosmic canvas evolved across billions of years.", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))

        // Eras list
        Column {
            eras.forEach { item ->
                val isActive = era == item
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(
                            if (isActive) Color(0x33FFFFFF) else Color(0x11FFFFFF),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { viewModel.timeTravelEra.value = item }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(item, color = Color.White, fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal, fontSize = 12.sp)
                    if (isActive) {
                        Icon(Icons.Default.Check, contentDescription = "Active", tint = Color(0xFFE91E63))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0C091A))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Evolutionary Timeline Facts:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = when (era) {
                        "Big Bang" -> "Occurred 13.8 billion years ago. The universe expanded from an extremely dense and hot singularity. Cosmic microwave background radiation is still detectable today."
                        "Solar System Formation" -> "Approximately 4.6 billion years ago. A massive molecular gas cloud collapsed under gravitational forces, forming the Sun and a spinning disk of planetesimals (accretion disk)."
                        "Dinosaur Sky" -> "66 million years ago. Constellations aligned similarly to today, but the atmosphere was highly humid, and carbon levels were high. Ended with the massive Chicxulub asteroid impact."
                        "Present Day" -> "The modern era. Solar system is stable. Space agencies deploy James Webb Telescope and rovers, transitioning to active human space flight exploration."
                        else -> "Next 50-100 years. Humanity builds permanent Moon Bases, Mars colonies, extracts asteroid ores, and launches probes to nearby star systems (Alpha Centauri)."
                    },
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
