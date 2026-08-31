package com.example.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerEntity(
    @PrimaryKey val id: Int = 1,
    val callsign: String = "Spectre-01",
    val cloudEmail: String = "spectre01@sniperzone.hq",
    val specialUnit: String = "USMC Scout Sniper Recon",
    val isCloudSynced: Boolean = true,
    val lastCloudSyncTime: String = "En ligne • Synchronisé",
    val level: Int = 1,
    val xp: Int = 0,
    val rankTitle: String = "Scout Marksman",
    val gold: Int = 3000,
    val gems: Int = 60,
    val energy: Int = 10,
    val maxEnergy: Int = 10,
    val skillPoints: Int = 2,
    val equippedWeaponId: String = "m40a5_scout",
    val totalKills: Int = 0,
    val totalHeadshots: Int = 0,
    val totalMissionsCompleted: Int = 0,
    val longestShotMeters: Int = 280,
    val totalShotsFired: Int = 0,
    val totalShotsHit: Int = 0,
    val dailyStreak: Int = 1,
    val lastDailyClaimDate: String = "",
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val aimSensitivity: Float = 1.0f,
    val invertedY: Boolean = false,
    val noAdsUnlocked: Boolean = false,
    val vipPassUnlocked: Boolean = false,
    val hasSeenLaunchIntro: Boolean = false,
    val hasSeenCharacterIntro: Boolean = false,
    val seenChapterCinematics: String = ""
)

@Entity(tableName = "weapon_progress")
data class WeaponProgressEntity(
    @PrimaryKey val weaponId: String,
    val damageLevel: Int = 1,
    val stabilityLevel: Int = 1,
    val reloadLevel: Int = 1,
    val zoomLevel: Int = 1,
    val isUnlocked: Boolean = false,
    val equippedSkin: String = "Default Camo",
    val equippedScope: String = "Tactical 8x",
    val equippedMuzzle: String = "Standard Flash Hider",
    val equippedBipod: String = "Steel Bipod"
)

@Entity(tableName = "mission_records")
data class MissionRecordEntity(
    @PrimaryKey val missionId: String,
    val chapterId: Int,
    val isCompleted: Boolean = false,
    val starsEarned: Int = 0,
    val highScore: Int = 0,
    val bestAccuracyPercent: Int = 0,
    val bestTimeSec: Int = 999
)

@Entity(tableName = "skill_ranks")
data class SkillRankEntity(
    @PrimaryKey val skillId: String,
    val currentLevel: Int = 0
)
