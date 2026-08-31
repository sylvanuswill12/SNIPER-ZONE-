package com.example.db

import com.example.data.GameContent
import com.example.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

class SniperRepository(private val dao: SniperDao) {

    val playerProfile: Flow<PlayerEntity?> = dao.getPlayerProfile()
    val weapons: Flow<List<WeaponProgressEntity>> = dao.getAllWeapons()
    val missionRecords: Flow<List<MissionRecordEntity>> = dao.getAllMissionRecords()
    val skillRanks: Flow<List<SkillRankEntity>> = dao.getAllSkillRanks()

    suspend fun initializeIfEmpty() {
        val existingProfile = dao.getPlayerProfile().firstOrNull()
        if (existingProfile == null) {
            // Seed initial player profile
            dao.insertPlayerProfile(
                PlayerEntity(
                    id = 1,
                    level = 1,
                    xp = 0,
                    rankTitle = "Recrue Sniper",
                    gold = 3500,
                    gems = 50,
                    energy = 10,
                    maxEnergy = 10,
                    skillPoints = 3,
                    equippedWeaponId = "m40a5_scout",
                    totalKills = 0,
                    totalHeadshots = 0,
                    totalMissionsCompleted = 0,
                    longestShotMeters = 250,
                    totalShotsFired = 0,
                    totalShotsHit = 0,
                    dailyStreak = 1
                )
            )

            // Seed weapons
            val initialWeapons = GameContent.weaponsCatalog.mapIndexed { index, weapon ->
                WeaponProgressEntity(
                    weaponId = weapon.id,
                    damageLevel = 1,
                    stabilityLevel = 1,
                    reloadLevel = 1,
                    zoomLevel = 1,
                    isUnlocked = (index == 0) // First weapon unlocked
                )
            }
            dao.insertWeapons(initialWeapons)

            // Seed missions
            val initialMissions = GameContent.getAllMissions().map { mission ->
                MissionRecordEntity(
                    missionId = mission.id,
                    chapterId = mission.chapterId,
                    isCompleted = false,
                    starsEarned = 0,
                    highScore = 0,
                    bestAccuracyPercent = 0,
                    bestTimeSec = 999
                )
            }
            dao.insertMissionRecords(initialMissions)

            // Seed skills
            val initialSkills = GameContent.skillsCatalog.map { skill ->
                SkillRankEntity(
                    skillId = skill.id,
                    currentLevel = 0
                )
            }
            dao.insertSkillRanks(initialSkills)
        } else {
            // Check for any new weapons in the catalog
            val existingWeapons = dao.getAllWeapons().firstOrNull() ?: emptyList()
            val existingIds = existingWeapons.map { it.weaponId }.toSet()
            val missingWeapons = GameContent.weaponsCatalog
                .filter { it.id !in existingIds }
                .mapIndexed { idx, w ->
                    WeaponProgressEntity(
                        weaponId = w.id,
                        damageLevel = 1,
                        stabilityLevel = 1,
                        reloadLevel = 1,
                        zoomLevel = 1,
                        isUnlocked = (w.costGold == 0 && w.costGems == 0)
                    )
                }
            if (missingWeapons.isNotEmpty()) {
                dao.insertWeapons(missingWeapons)
            }
        }
    }

    suspend fun recordMissionVictory(
        missionId: String,
        chapterId: Int,
        stars: Int,
        score: Int,
        accuracy: Int,
        timeSec: Int,
        goldEarned: Int,
        gemsEarned: Int,
        xpEarned: Int,
        headshots: Int,
        kills: Int,
        distanceMeters: Int,
        doubleReward: Boolean = false
    ) {
        val multiplier = if (doubleReward) 2 else 1
        val finalGold = goldEarned * multiplier
        val finalGems = gemsEarned * multiplier
        val finalXp = xpEarned * multiplier

        // Update mission record
        val existing = dao.getMissionRecord(missionId)
        val newStars = maxOf(existing?.starsEarned ?: 0, stars)
        val newHighScore = maxOf(existing?.highScore ?: 0, score)
        val newAccuracy = maxOf(existing?.bestAccuracyPercent ?: 0, accuracy)
        val newBestTime = minOf(existing?.bestTimeSec ?: 999, timeSec)

        dao.updateMissionRecord(
            MissionRecordEntity(
                missionId = missionId,
                chapterId = chapterId,
                isCompleted = true,
                starsEarned = newStars,
                highScore = newHighScore,
                bestAccuracyPercent = newAccuracy,
                bestTimeSec = newBestTime
            )
        )

        // Update player stats
        val player = dao.getPlayerProfile().firstOrNull() ?: return
        val newXp = player.xp + finalXp
        val newLevel = calculateLevel(newXp)
        val gainedSkillPoints = if (newLevel > player.level) (newLevel - player.level) * 2 else 0

        dao.updatePlayerProfile(
            player.copy(
                level = newLevel,
                xp = newXp,
                rankTitle = getRankTitle(newLevel),
                gold = player.gold + finalGold,
                gems = player.gems + finalGems,
                skillPoints = player.skillPoints + gainedSkillPoints,
                totalMissionsCompleted = player.totalMissionsCompleted + (if (existing?.isCompleted == true) 0 else 1),
                totalHeadshots = player.totalHeadshots + headshots,
                totalKills = player.totalKills + kills,
                longestShotMeters = maxOf(player.longestShotMeters, distanceMeters),
                totalShotsFired = player.totalShotsFired + 1,
                totalShotsHit = player.totalShotsHit + kills
            )
        )
    }

    suspend fun unlockWeapon(weaponId: String, costGold: Int, costGems: Int): Boolean {
        val player = dao.getPlayerProfile().firstOrNull() ?: return false
        if (player.gold < costGold || player.gems < costGems) return false

        val weapon = dao.getWeaponById(weaponId) ?: return false

        dao.updatePlayerProfile(
            player.copy(
                gold = player.gold - costGold,
                gems = player.gems - costGems,
                equippedWeaponId = weaponId
            )
        )

        dao.updateWeapon(weapon.copy(isUnlocked = true))
        return true
    }

    suspend fun equipWeapon(weaponId: String) {
        val player = dao.getPlayerProfile().firstOrNull() ?: return
        dao.updatePlayerProfile(player.copy(equippedWeaponId = weaponId))
    }

    suspend fun upgradeWeaponStat(weaponId: String, stat: String, costGold: Int): Boolean {
        val player = dao.getPlayerProfile().firstOrNull() ?: return false
        if (player.gold < costGold) return false

        val weapon = dao.getWeaponById(weaponId) ?: return false

        val updatedWeapon = when (stat) {
            "DAMAGE" -> weapon.copy(damageLevel = weapon.damageLevel + 1)
            "STABILITY" -> weapon.copy(stabilityLevel = weapon.stabilityLevel + 1)
            "RELOAD" -> weapon.copy(reloadLevel = weapon.reloadLevel + 1)
            "ZOOM" -> weapon.copy(zoomLevel = weapon.zoomLevel + 1)
            else -> weapon
        }

        dao.updatePlayerProfile(player.copy(gold = player.gold - costGold))
        dao.updateWeapon(updatedWeapon)
        return true
    }

    suspend fun upgradeSkill(skillId: String): Boolean {
        val player = dao.getPlayerProfile().firstOrNull() ?: return false
        if (player.skillPoints < 1) return false

        val skillRank = dao.getAllSkillRanks().firstOrNull()?.find { it.skillId == skillId } ?: SkillRankEntity(skillId, 0)
        if (skillRank.currentLevel >= 5) return false

        dao.updatePlayerProfile(player.copy(skillPoints = player.skillPoints - 1))
        dao.updateSkillRank(skillRank.copy(currentLevel = skillRank.currentLevel + 1))
        return true
    }

    suspend fun updateSettings(sound: Boolean, haptics: Boolean, sensitivity: Float, invertedY: Boolean) {
        val player = dao.getPlayerProfile().firstOrNull() ?: return
        dao.updatePlayerProfile(
            player.copy(
                soundEnabled = sound,
                hapticsEnabled = haptics,
                aimSensitivity = sensitivity,
                invertedY = invertedY
            )
        )
    }

    suspend fun addGoldAndGems(goldToAdd: Int, gemsToAdd: Int) {
        val player = dao.getPlayerProfile().firstOrNull() ?: return
        dao.updatePlayerProfile(
            player.copy(
                gold = player.gold + goldToAdd,
                gems = player.gems + gemsToAdd
            )
        )
    }

    suspend fun claimDailyBonus(): Pair<Int, Int>? {
        val player = dao.getPlayerProfile().firstOrNull() ?: return null
        val bonusGold = 1000 * player.dailyStreak
        val bonusGems = 5 * player.dailyStreak

        dao.updatePlayerProfile(
            player.copy(
                gold = player.gold + bonusGold,
                gems = player.gems + bonusGems,
                dailyStreak = (player.dailyStreak % 7) + 1
            )
        )
        return Pair(bonusGold, bonusGems)
    }

    suspend fun loginOrRegisterCloudOperator(
        callsign: String,
        email: String,
        unit: String,
        isCloudSync: Boolean
    ): PlayerEntity {
        val existing = dao.getPlayerProfile().firstOrNull() ?: PlayerEntity(id = 1)
        val updated = existing.copy(
            callsign = if (callsign.isNotBlank()) callsign.trim() else "Spectre-01",
            cloudEmail = if (email.isNotBlank()) email.trim() else "operator@sniperzone.hq",
            specialUnit = if (unit.isNotBlank()) unit.trim() else "Forces Spéciales Recon",
            isCloudSynced = isCloudSync,
            lastCloudSyncTime = "Cloud Sync actif • En ligne"
        )
        dao.insertPlayerProfile(updated)
        return updated
    }

    suspend fun syncCloudData(): Boolean {
        val existing = dao.getPlayerProfile().firstOrNull() ?: return false
        dao.updatePlayerProfile(
            existing.copy(
                isCloudSynced = true,
                lastCloudSyncTime = "Synchronisé à l'instant"
            )
        )
        return true
    }

    suspend fun markLaunchIntroSeen() {
        val existing = dao.getPlayerProfile().firstOrNull() ?: return
        dao.updatePlayerProfile(existing.copy(hasSeenLaunchIntro = true))
    }

    suspend fun markCharacterIntroSeen() {
        val existing = dao.getPlayerProfile().firstOrNull() ?: return
        dao.updatePlayerProfile(existing.copy(hasSeenCharacterIntro = true))
    }

    suspend fun markChapterCinematicSeen(chapterId: Int) {
        val existing = dao.getPlayerProfile().firstOrNull() ?: return
        val currentSeen = existing.seenChapterCinematics
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .toMutableSet()
        currentSeen.add(chapterId)
        val updatedString = currentSeen.sorted().joinToString(",")
        dao.updatePlayerProfile(existing.copy(seenChapterCinematics = updatedString))
    }

    suspend fun hasSeenChapterCinematic(chapterId: Int): Boolean {
        val existing = dao.getPlayerProfile().firstOrNull() ?: return false
        val currentSeen = existing.seenChapterCinematics
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .toSet()
        return currentSeen.contains(chapterId)
    }

    suspend fun resetCinematicsHistory() {
        val existing = dao.getPlayerProfile().firstOrNull() ?: return
        dao.updatePlayerProfile(
            existing.copy(
                hasSeenLaunchIntro = false,
                hasSeenCharacterIntro = false,
                seenChapterCinematics = ""
            )
        )
    }

    private fun calculateLevel(xp: Int): Int {
        return (1 + xp / 500).coerceAtMost(50)
    }

    private fun getRankTitle(level: Int): String {
        return when {
            level < 5 -> "Recrue Sniper"
            level < 10 -> "Tireur d'Élite Qualifié"
            level < 18 -> "Marksman Spectre"
            level < 28 -> "Opérateur Black Ops"
            level < 40 -> "Maître Sniper Delta"
            else -> "Légende du Sanctuaire"
        }
    }
}
