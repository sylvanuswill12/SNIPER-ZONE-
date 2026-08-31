package com.example.model

enum class HitZone {
    HEAD,
    CHEST,
    LIMB,
    EXPLOSIVE_BARREL,
    HOSTAGE_CIVILIAN,
    SURFACE_METAL,
    SURFACE_WOOD,
    SURFACE_CONCRETE,
    SURFACE_GLASS,
    SURFACE_DIRT,
    MISS
}

enum class HitMaterial {
    METAL,
    WOOD,
    CONCRETE,
    GLASS,
    DIRT,
    FLESH,
    WATER
}

enum class PlayerLocomotionState {
    IDLE,
    WALKING,
    SPRINTING,
    CROUCHING,
    SLIDING,
    JUMPING,
    INJURED_LIMP
}

enum class TargetType {
    VIP_TARGET,
    GUARD_PATROL,
    ENEMY_SNIPER,
    HIGH_OFFICER,
    SURVEILLANCE_DRONE,
    HOSTAGE,
    CIVILIAN_WORKER,
    EXPLOSIVE_BARREL,
    DESTRUCTIBLE_RADAR
}

enum class TargetPosture {
    STANDING_GUARD,
    PATROLLING_RIFLE,
    CROUCHED_SNIPER,
    COMMANDER_LOOKOUT,
    KNEELING_HOSTAGE,
    FLYING_DRONE,
    IN_COVER_PEEKING,
    TAKING_COVER,
    RETREATING,
    FLINCHING_INJURED
}

enum class TargetAlertState {
    CALM,
    SUSPICIOUS,
    SEARCHING,
    ALERTED_COMBAT,
    TAKING_COVER,
    RETREAT
}

data class TacticalTarget(
    val id: String,
    val name: String,
    val type: TargetType,
    val baseNormalizedX: Float, // 0.0 to 1.0 in world coordinates
    val baseNormalizedY: Float, // 0.0 to 1.0 in world coordinates
    var currentX: Float = baseNormalizedX,
    var currentY: Float = baseNormalizedY,
    val patrolDistanceX: Float = 0f,
    val patrolSpeed: Float = 0f,
    var patrolDirection: Float = 1f,
    var health: Int = 100,
    val maxHealth: Int = 100,
    val isPrimaryTarget: Boolean = false,
    val isHostage: Boolean = false,
    val appearanceDescription: String = "",
    var isEliminated: Boolean = false,
    var isAlerted: Boolean = false,
    var alertState: TargetAlertState = TargetAlertState.CALM,
    var detectionProgress: Float = 0f, // 0.0 to 1.0 (fills up before going alert)
    var posture: TargetPosture = TargetPosture.STANDING_GUARD,
    var animCycle: Float = 0f,
    var deathFallProgress: Float = 0f,
    var lastHitZone: HitZone = HitZone.MISS,
    var facingDirection: Float = 1f,
    var speechCallout: String? = null,
    var speechTimer: Float = 0f,
    var coverX: Float = baseNormalizedX,
    var isHidingBehindCover: Boolean = false,
    var coverPeekTimer: Float = 0f
)

data class MissionIntel(
    val id: String,
    val chapterId: Int,
    val missionNumber: Int,
    val title: String,
    val briefing: String,
    val targetName: String,
    val targetRole: String,
    val targetClue: String,
    val distanceMeters: Int,
    val windSpeedMps: Float, // in m/s
    val windDirectionDeg: Float, // 0 = North, 90 = East, 180 = South, 270 = West
    val timeLimitSec: Int,
    val rewardGold: Int,
    val rewardGems: Int,
    val rewardXp: Int,
    val primaryObjective: String,
    val secondaryObjective1: String, // e.g. "Execute with a clean Headshot"
    val secondaryObjective2: String, // e.g. "Complete within 45 seconds"
    val isBossMission: Boolean = false,
    val targets: List<TacticalTarget>
)

data class ChapterInfo(
    val id: Int,
    val name: String,
    val subtitle: String,
    val location: String,
    val environmentTheme: String, // "URBAN", "DESERT", "PORT", "SNOW", "BASE", "TRAINING"
    val minStarsRequired: Int,
    val totalMissions: Int = 10,
    val description: String
)

data class WeaponSpecs(
    val id: String,
    val name: String,
    val typeName: String,
    val caliber: String,
    val baseDamage: Int,
    val baseRange: Int,
    val baseStability: Float, // 0.0 to 1.0 (1.0 = rock solid)
    val baseReloadSec: Float,
    val maxZoom: Float,
    val noiseDb: Int,
    val costGold: Int,
    val costGems: Int,
    val description: String,
    val manufacturer: String = "Precision Defense",
    val imageRes: Int = 0,
    val fireRateRpm: Int = 650,
    val accuracyPercent: Int = 88,
    val category: String = "SNIPER" // "SNIPER", "ASSAULT", "PISTOL", "SMG"
)

data class WeaponUpgradeState(
    val weaponId: String,
    val damageLevel: Int = 1,
    val stabilityLevel: Int = 1,
    val reloadLevel: Int = 1,
    val zoomLevel: Int = 1,
    val isUnlocked: Boolean = false,
    val equippedSkin: String = "Standard Military",
    val equippedScope: String = "Tactical 8x Mil-Dot",
    val equippedMuzzle: String = "Standard Flash Hider",
    val equippedBipod: String = "Foldable Steel Bipod"
)

data class TacticalSkillInfo(
    val id: String,
    val name: String,
    val description: String,
    val effectDescription: String,
    val maxLevel: Int = 5,
    val costPerLevel: Int = 1
)

data class PlayerStats(
    val level: Int = 1,
    val xp: Int = 0,
    val rankTitle: String = "Scout Marksman",
    val gold: Int = 2500,
    val gems: Int = 50,
    val energy: Int = 10,
    val maxEnergy: Int = 10,
    val skillPoints: Int = 3,
    val equippedWeaponId: String = "m40a5_scout",
    val totalKills: Int = 0,
    val totalHeadshots: Int = 0,
    val totalMissionsCompleted: Int = 0,
    val longestShotMeters: Int = 320,
    val accuracyRate: Float = 0.88f,
    val dailyStreak: Int = 1,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val aimSensitivity: Float = 1.0f,
    val invertedY: Boolean = false,
    val noAdsUnlocked: Boolean = false,
    val vipPassUnlocked: Boolean = false
)

data class MissionResult(
    val missionId: String,
    val isVictory: Boolean,
    val starsEarned: Int,
    val totalScore: Int,
    val headshotsCount: Int,
    val accuracyPercent: Int,
    val completionTimeSec: Int,
    val goldEarned: Int,
    val gemsEarned: Int,
    val xpEarned: Int,
    val wasHeadshotPrimary: Boolean,
    val timeBonusMet: Boolean,
    val noCollateralBonus: Boolean,
    val failReason: String? = null
)

data class DailyContract(
    val id: String,
    val title: String,
    val description: String,
    val requirement: String,
    val rewardGold: Int,
    val rewardGems: Int,
    val progress: Int,
    val targetProgress: Int,
    val isClaimed: Boolean
)

data class OperatorProfile(
    val id: String,
    val name: String,
    val callsign: String,
    val role: String,
    val unit: String,
    val imageRes: Int,
    val specialTrait: String,
    val gearDescription: String,
    val quote: String,
    val precisionStat: Float,
    val stabilityStat: Float,
    val armorStat: Float,
    val mobilityStat: Float,
    val isUnlocked: Boolean = true,
    val unlockLevel: Int = 1
)

data class HostileBossProfile(
    val id: String,
    val name: String,
    val alias: String,
    val faction: String,
    val threatLevel: String,
    val imageRes: Int,
    val weaponLoadout: String,
    val tacticalArmor: String,
    val tacticalIntel: String,
    val bountyGold: Int,
    val bountyGems: Int
)
