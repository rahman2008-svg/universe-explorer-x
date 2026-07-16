package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SpaceDao {

    // Space Profile queries
    @Query("SELECT * FROM space_profile WHERE id = 1")
    fun getProfile(): Flow<ProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: ProfileEntity)

    // Custom Planet queries
    @Query("SELECT * FROM custom_planets ORDER BY id DESC")
    fun getAllCustomPlanets(): Flow<List<CustomPlanetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomPlanet(planet: CustomPlanetEntity)

    @Delete
    suspend fun deleteCustomPlanet(planet: CustomPlanetEntity)

    // Space Mission queries
    @Query("SELECT * FROM space_missions")
    fun getAllMissions(): Flow<List<SpaceMissionEntity>>

    @Query("SELECT * FROM space_missions WHERE id = :id")
    suspend fun getMissionById(id: String): SpaceMissionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMissions(missions: List<SpaceMissionEntity>)

    @Update
    suspend fun updateMission(mission: SpaceMissionEntity)

    // Achievements queries
    @Query("SELECT * FROM achievements")
    fun getAllAchievements(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<AchievementEntity>)

    @Update
    suspend fun updateAchievement(achievement: AchievementEntity)
}
