package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.SpaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboard(viewModel: SpaceViewModel) {
    val activeTab by viewModel.currentTab
    val profile by viewModel.profile.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "🌌 Universe Explorer X",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Explore The Universe In Your Pocket",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                    }
                },
                actions = {
                    profile?.let { p ->
                        Row(
                            modifier = Modifier.padding(end = 12.dp),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = "Coins",
                                tint = Color(0xFFFFD54F),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${p.coins}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF03001E),
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF03001E),
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = activeTab == "explore",
                    onClick = { viewModel.currentTab.value = "explore" },
                    icon = { Icon(Icons.Default.Explore, contentDescription = "Explore Orbit") },
                    label = { Text("Explore", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = Color(0xFFE91E63),
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.LightGray
                    ),
                    modifier = Modifier.testTag("tab_explore")
                )

                NavigationBarItem(
                    selected = activeTab == "build",
                    onClick = { viewModel.currentTab.value = "build" },
                    icon = { Icon(Icons.Default.Build, contentDescription = "Builders") },
                    label = { Text("Builders", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = Color(0xFFE91E63),
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.LightGray
                    ),
                    modifier = Modifier.testTag("tab_builders")
                )

                NavigationBarItem(
                    selected = activeTab == "learn",
                    onClick = { viewModel.currentTab.value = "learn" },
                    icon = { Icon(Icons.Default.School, contentDescription = "Learning") },
                    label = { Text("Learning", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = Color(0xFFE91E63),
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.LightGray
                    ),
                    modifier = Modifier.testTag("tab_learning")
                )

                NavigationBarItem(
                    selected = activeTab == "missions",
                    onClick = { viewModel.currentTab.value = "missions" },
                    icon = { Icon(Icons.Default.Rocket, contentDescription = "Missions") },
                    label = { Text("Missions", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = Color(0xFFE91E63),
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.LightGray
                    ),
                    modifier = Modifier.testTag("tab_missions")
                )

                NavigationBarItem(
                    selected = activeTab == "profile",
                    onClick = { viewModel.currentTab.value = "profile" },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = Color(0xFFE91E63),
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.LightGray
                    ),
                    modifier = Modifier.testTag("tab_profile")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(250)) togetherWith fadeOut(animationSpec = tween(250))
                },
                label = "tab_transition"
            ) { targetTab ->
                when (targetTab) {
                    "explore" -> UniverseMapScreen(viewModel)
                    "build" -> SpaceBuilderScreen(viewModel)
                    "learn" -> LearningScreen(viewModel)
                    "missions" -> MissionLibraryScreen(viewModel)
                    "profile" -> AstronautProfileScreen(viewModel)
                }
            }
        }
    }
}
