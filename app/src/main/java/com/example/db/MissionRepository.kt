package com.example.db

import com.example.model.MissionIntel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

/**
 * Repository pattern implementation for managing Tactical Mission states, progress, and difficulty levels.
 */
class MissionRepository(private val missionDao: MissionDao) {

    /**
     * Observable stream of all missions in the game.
     */
    val allMissions: Flow<List<MissionEntity>> = missionDao.getAllMissions()

    /**
     * Observable count of completed missions.
     */
    val completedCount: Flow<Int> = missionDao.getCompletedMissionsCount()

    /**
     * Observes missions belonging to a specific chapter.
     */
    fun getMissionsByChapter(chapterId: Int): Flow<List<MissionEntity>> {
        return missionDao.getMissionsByChapter(chapterId)
    }

    /**
     * Observes missions filtered by status (e.g. "locked", "available", "completed").
     */
    fun getMissionsByStatus(status: MissionStatus): Flow<List<MissionEntity>> {
        return missionDao.getMissionsByStatus(status.value)
    }

    /**
     * Observes missions filtered by string status.
     */
    fun getMissionsByStatus(status: String): Flow<List<MissionEntity>> {
        return missionDao.getMissionsByStatus(status.lowercase())
    }

    /**
     * Observes missions filtered by difficulty level.
     */
    fun getMissionsByDifficulty(difficulty: MissionDifficultyLevel): Flow<List<MissionEntity>> {
        return missionDao.getMissionsByDifficulty(difficulty.value)
    }

    /**
     * Observes a specific mission by its unique ID.
     */
    fun getMissionById(missionId: String): Flow<MissionEntity?> {
        return missionDao.getMissionById(missionId)
    }

    /**
     * Fetches a mission directly (one-shot).
     */
    suspend fun getMissionDirect(missionId: String): MissionEntity? {
        return missionDao.getMissionByIdDirect(missionId)
    }

    /**
     * Inserts or updates a list of missions.
     */
    suspend fun insertMissions(missions: List<MissionEntity>) {
        missionDao.insertMissions(missions)
    }

    /**
     * Updates the status of a specific mission (locked, available, completed).
     */
    suspend fun updateMissionStatus(missionId: String, status: MissionStatus) {
        missionDao.updateMissionStatus(missionId, status.value)
    }

    /**
     * Unlocks a mission by setting its status to AVAILABLE.
     */
    suspend fun unlockMission(missionId: String) {
        val existing = missionDao.getMissionByIdDirect(missionId)
        if (existing != null && existing.status != MissionStatus.COMPLETED.value) {
            missionDao.updateMissionStatus(missionId, MissionStatus.AVAILABLE.value)
        }
    }

    /**
     * Records mission victory, updating stars, accuracy, high score, and unlocks the subsequent mission if provided.
     */
    suspend fun completeMission(
        missionId: String,
        stars: Int,
        score: Int,
        accuracy: Int,
        timeSec: Int,
        nextMissionId: String? = null
    ) {
        val existing = missionDao.getMissionByIdDirect(missionId)
        val bestStars = maxOf(existing?.starsEarned ?: 0, stars)
        val bestScore = maxOf(existing?.highScore ?: 0, score)
        val bestAccuracy = maxOf(existing?.bestAccuracyPercent ?: 0, accuracy)
        val bestTime = minOf(existing?.bestTimeSec ?: 999, timeSec)

        missionDao.updateMissionProgress(
            missionId = missionId,
            status = MissionStatus.COMPLETED.value,
            stars = bestStars,
            highScore = bestScore,
            accuracy = bestAccuracy,
            timeSec = bestTime
        )

        // Automatically unlock next mission in sequence if provided
        if (nextMissionId != null) {
            unlockMission(nextMissionId)
        }
    }

    /**
     * Seeds initial missions from game content if the database is currently empty.
     */
    suspend fun seedInitialMissionsIfEmpty(missions: List<MissionIntel>) {
        val currentMissions = missionDao.getAllMissions().firstOrNull() ?: emptyList()
        if (currentMissions.isEmpty()) {
            val entities = missions.mapIndexed { index, intel ->
                // First mission of chapter 1 is available by default, others are locked
                val initialStatus = if (index == 0) MissionStatus.AVAILABLE.value else MissionStatus.LOCKED.value
                val diffLevel = when {
                    intel.isBossMission -> MissionDifficultyLevel.SPECIAL_OPS.value
                    intel.chapterId >= 4 -> MissionDifficultyLevel.VETERAN.value
                    else -> MissionDifficultyLevel.RECRUIT.value
                }

                MissionEntity(
                    id = intel.id,
                    title = intel.title,
                    objective = intel.primaryObjective,
                    secondaryObjective = intel.secondaryObjective1,
                    difficultyLevel = diffLevel,
                    status = initialStatus,
                    chapterId = intel.chapterId,
                    missionNumber = intel.missionNumber,
                    rewardGold = intel.rewardGold,
                    rewardGems = intel.rewardGems,
                    rewardXp = intel.rewardXp,
                    targetName = intel.targetName,
                    targetRole = intel.targetRole,
                    distanceMeters = intel.distanceMeters,
                    timeLimitSec = intel.timeLimitSec,
                    isBossMission = intel.isBossMission
                )
            }
            missionDao.insertMissions(entities)
        }
    }

    /**
     * Resets all missions progress back to initial default state.
     */
    suspend fun resetAllMissions(missions: List<MissionIntel>) {
        missionDao.deleteAllMissions()
        seedInitialMissionsIfEmpty(missions)
    }
}
