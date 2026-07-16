package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "space_profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val username: String = "Commander Cadet",
    val role: String = "Earth Student", // Roles: Earth Student -> Space Cadet -> Mission Specialist -> Astronaut -> Space Commander
    val level: Int = 1,
    val coins: Int = 100,
    val fuel: Int = 50,
    val rocketParts: Int = 2,
    val missionsCompleted: Int = 0,
    val selectedSkin: String = "Default Space Suit"
)

@Entity(tableName = "custom_planets")
data class CustomPlanetEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val size: Float, // in Earth sizes, e.g. 1.2f
    val colorHex: String,
    val hasRings: Boolean,
    val atmosphereType: String, // e.g. "Oxygen-Rich", "Carbon Dioxide", "Helium-Methane"
    val moonsCount: Int,
    val gravity: Float // in m/s^2, e.g. 9.8f
)

@Entity(tableName = "space_missions")
data class SpaceMissionEntity(
    @PrimaryKey val id: String, // e.g. "apollo_11", "mars_rover", "james_webb", "spacex_artemis", "iss_tracker"
    val title: String,
    val description: String,
    val pointsReward: Int,
    val coinsReward: Int,
    val partsReward: Int,
    val isCompleted: Boolean = false,
    val progress: Float = 0.0f // 0.0 to 1.0
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String, // e.g. "first_steps", "rocket_builder", "colony_founder", "quiz_master", "space_commander"
    val title: String,
    val description: String,
    val badgeIcon: String, // Icon name or character
    val isUnlocked: Boolean = false,
    val unlockTime: Long = 0L
)
