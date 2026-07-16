package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class SpaceRepository(private val spaceDao: SpaceDao) {

    val profile: Flow<ProfileEntity?> = spaceDao.getProfile()
    val customPlanets: Flow<List<CustomPlanetEntity>> = spaceDao.getAllCustomPlanets()
    val missions: Flow<List<SpaceMissionEntity>> = spaceDao.getAllMissions()
    val achievements: Flow<List<AchievementEntity>> = spaceDao.getAllAchievements()

    suspend fun saveProfile(profile: ProfileEntity) {
        spaceDao.insertOrUpdateProfile(profile)
    }

    suspend fun addCustomPlanet(planet: CustomPlanetEntity) {
        spaceDao.insertCustomPlanet(planet)
    }

    suspend fun deleteCustomPlanet(planet: CustomPlanetEntity) {
        spaceDao.deleteCustomPlanet(planet)
    }

    suspend fun updateMission(mission: SpaceMissionEntity) {
        spaceDao.updateMission(mission)
    }

    suspend fun updateAchievement(achievement: AchievementEntity) {
        spaceDao.updateAchievement(achievement)
    }

    suspend fun populateInitialDataIfNeeded() {
        // Pre-populate space profile if empty
        val existingProfile = spaceDao.getProfile().firstOrNull()
        if (existingProfile == null) {
            spaceDao.insertOrUpdateProfile(ProfileEntity())
        }

        // Pre-populate default Space Missions if empty
        val existingMissions = spaceDao.getAllMissions().firstOrNull()
        if (existingMissions.isNullOrEmpty()) {
            val initialMissions = listOf(
                SpaceMissionEntity(
                    id = "apollo_11",
                    title = "Apollo 11 Flight Moon Landing",
                    description = "Deploy lunar module 'Eagle' and land the first humans on the Moon.",
                    pointsReward = 100,
                    coinsReward = 50,
                    partsReward = 1
                ),
                SpaceMissionEntity(
                    id = "mars_rover",
                    title = "Mars Perseverance Exploration",
                    description = "Navigate the Jezero Crater, drill rock core samples, and analyze biosignatures.",
                    pointsReward = 150,
                    coinsReward = 80,
                    partsReward = 2
                ),
                SpaceMissionEntity(
                    id = "james_webb",
                    title = "JWST Deep Space Calibration",
                    description = "Unfold primary hexagonal gold-coated mirrors and capture high-contrast infrared galaxies.",
                    pointsReward = 200,
                    coinsReward = 100,
                    partsReward = 1
                ),
                SpaceMissionEntity(
                    id = "spacex_artemis",
                    title = "Artemis Lunar Orbit Flight",
                    description = "Launch Orion spacecraft on SLS rocket, perform orbit insertion around Moon.",
                    pointsReward = 250,
                    coinsReward = 150,
                    partsReward = 3
                ),
                SpaceMissionEntity(
                    id = "iss_docking",
                    title = "ISS Cargo Capsule Docking",
                    description = "Manually guide and coordinate thrusters to dock with the Destiny laboratory module.",
                    pointsReward = 120,
                    coinsReward = 60,
                    partsReward = 1
                )
            )
            spaceDao.insertMissions(initialMissions)
        }

        // Pre-populate default achievements if empty
        val existingAchievements = spaceDao.getAllAchievements().firstOrNull()
        if (existingAchievements.isNullOrEmpty()) {
            val initialAchievements = listOf(
                AchievementEntity(
                    id = "first_steps",
                    title = "First Steps",
                    description = "Complete your first Space Cadet training module or quiz.",
                    badgeIcon = "⭐"
                ),
                AchievementEntity(
                    id = "rocket_builder",
                    title = "Rocket Engineer",
                    description = "Build and launch a customized rocket into low orbit.",
                    badgeIcon = "🚀"
                ),
                AchievementEntity(
                    id = "planet_creator",
                    title = "Cosmic Architect",
                    description = "Forge and customize a unique planet with rings and moons.",
                    badgeIcon = "🪐"
                ),
                AchievementEntity(
                    id = "quiz_master",
                    title = "Galaxy Sage",
                    description = "Achieve a perfect score of 5/5 on the Solar System Quiz.",
                    badgeIcon = "🎓"
                ),
                AchievementEntity(
                    id = "colony_founder",
                    title = "Mars Colony Governor",
                    description = "Reach 1,000 population in the Mars Colony Builder simulation.",
                    badgeIcon = "🔴"
                )
            )
            spaceDao.insertAchievements(initialAchievements)
        }
    }
}
