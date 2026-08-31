package com.example.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Status of a tactical mission: LOCKED, AVAILABLE, or COMPLETED.
 */
enum class MissionStatus(val value: String) {
    LOCKED("locked"),
    AVAILABLE("available"),
    COMPLETED("completed");

    companion object {
        fun fromString(status: String): MissionStatus {
            return entries.find { 
                it.value.equals(status, ignoreCase = true) || it.name.equals(status, ignoreCase = true) 
            } ?: LOCKED
        }
    }
}

/**
 * Difficulty level for missions.
 */
enum class MissionDifficultyLevel(val value: String) {
    RECRUIT("Recrue"),
    VETERAN("Vétéran"),
    SPECIAL_OPS("Opérations Spéciales"),
    ELITE("Élite");

    companion object {
        fun fromString(diff: String): MissionDifficultyLevel {
            return entries.find { 
                it.value.equals(diff, ignoreCase = true) || it.name.equals(diff, ignoreCase = true) 
            } ?: RECRUIT
        }
    }
}

/**
 * Room Database Entity for Missions.
 * Contains core mission metadata, tactical objectives, difficulty settings, and progress status.
 */
@Entity(tableName = "missions")
data class MissionEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "objective")
    val objective: String,

    @ColumnInfo(name = "secondary_objective")
    val secondaryObjective: String = "",

    @ColumnInfo(name = "difficulty_level")
    val difficultyLevel: String = MissionDifficultyLevel.RECRUIT.value,

    @ColumnInfo(name = "status")
    val status: String = MissionStatus.LOCKED.value,

    @ColumnInfo(name = "chapter_id")
    val chapterId: Int = 1,

    @ColumnInfo(name = "mission_number")
    val missionNumber: Int = 1,

    @ColumnInfo(name = "reward_gold")
    val rewardGold: Int = 500,

    @ColumnInfo(name = "reward_gems")
    val rewardGems: Int = 10,

    @ColumnInfo(name = "reward_xp")
    val rewardXp: Int = 150,

    @ColumnInfo(name = "target_name")
    val targetName: String = "",

    @ColumnInfo(name = "target_role")
    val targetRole: String = "",

    @ColumnInfo(name = "distance_meters")
    val distanceMeters: Int = 300,

    @ColumnInfo(name = "time_limit_sec")
    val timeLimitSec: Int = 60,

    @ColumnInfo(name = "is_boss_mission")
    val isBossMission: Boolean = false,

    @ColumnInfo(name = "stars_earned")
    val starsEarned: Int = 0,

    @ColumnInfo(name = "high_score")
    val highScore: Int = 0,

    @ColumnInfo(name = "best_accuracy_percent")
    val bestAccuracyPercent: Int = 0,

    @ColumnInfo(name = "best_time_sec")
    val bestTimeSec: Int = 999,

    @ColumnInfo(name = "last_played_timestamp")
    val lastPlayedTimestamp: Long = 0L
) {
    val missionStatus: MissionStatus
        get() = MissionStatus.fromString(status)

    val isLocked: Boolean
        get() = missionStatus == MissionStatus.LOCKED

    val isAvailable: Boolean
        get() = missionStatus == MissionStatus.AVAILABLE

    val isCompleted: Boolean
        get() = missionStatus == MissionStatus.COMPLETED
}
