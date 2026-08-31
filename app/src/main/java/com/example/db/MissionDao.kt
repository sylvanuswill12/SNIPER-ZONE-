package com.example.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for managing Mission records in the Room database.
 */
@Dao
interface MissionDao {

    /**
     * Observes all missions ordered by chapter and mission number.
     */
    @Query("SELECT * FROM missions ORDER BY chapter_id ASC, mission_number ASC")
    fun getAllMissions(): Flow<List<MissionEntity>>

    /**
     * Observes missions by chapter ID.
     */
    @Query("SELECT * FROM missions WHERE chapter_id = :chapterId ORDER BY mission_number ASC")
    fun getMissionsByChapter(chapterId: Int): Flow<List<MissionEntity>>

    /**
     * Observes missions by status (locked, available, completed).
     */
    @Query("SELECT * FROM missions WHERE status = :status ORDER BY chapter_id ASC, mission_number ASC")
    fun getMissionsByStatus(status: String): Flow<List<MissionEntity>>

    /**
     * Observes missions by difficulty level.
     */
    @Query("SELECT * FROM missions WHERE difficulty_level = :difficultyLevel ORDER BY chapter_id ASC, mission_number ASC")
    fun getMissionsByDifficulty(difficultyLevel: String): Flow<List<MissionEntity>>

    /**
     * Observes a specific mission by its ID.
     */
    @Query("SELECT * FROM missions WHERE id = :missionId")
    fun getMissionById(missionId: String): Flow<MissionEntity?>

    /**
     * Gets a single mission directly (one-shot).
     */
    @Query("SELECT * FROM missions WHERE id = :missionId LIMIT 1")
    suspend fun getMissionByIdDirect(missionId: String): MissionEntity?

    /**
     * Counts the total number of missions completed.
     */
    @Query("SELECT COUNT(*) FROM missions WHERE status = 'completed'")
    fun getCompletedMissionsCount(): Flow<Int>

    /**
     * Inserts or replaces a list of missions.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMissions(missions: List<MissionEntity>)

    /**
     * Inserts or replaces a single mission.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMission(mission: MissionEntity)

    /**
     * Updates an existing mission.
     */
    @Update
    suspend fun updateMission(mission: MissionEntity)

    /**
     * Updates the status of a specific mission.
     */
    @Query("UPDATE missions SET status = :status WHERE id = :missionId")
    suspend fun updateMissionStatus(missionId: String, status: String)

    /**
     * Updates mission completion stats and marks it as completed.
     */
    @Query("""
        UPDATE missions 
        SET status = :status,
            stars_earned = :stars,
            high_score = :highScore,
            best_accuracy_percent = :accuracy,
            best_time_sec = :timeSec,
            last_played_timestamp = :timestamp
        WHERE id = :missionId
    """)
    suspend fun updateMissionProgress(
        missionId: String,
        status: String,
        stars: Int,
        highScore: Int,
        accuracy: Int,
        timeSec: Int,
        timestamp: Long = System.currentTimeMillis()
    )

    /**
     * Deletes a specific mission by ID.
     */
    @Query("DELETE FROM missions WHERE id = :missionId")
    suspend fun deleteMissionById(missionId: String)

    /**
     * Clears all missions from the database.
     */
    @Query("DELETE FROM missions")
    suspend fun deleteAllMissions()
}
