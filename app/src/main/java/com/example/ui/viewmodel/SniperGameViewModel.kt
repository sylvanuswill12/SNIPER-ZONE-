package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.TacticalSoundEngine
import com.example.data.GameContent
import com.example.db.*
import com.example.model.*
import com.example.scene.ChapterPrologueData
import com.example.scene.SceneManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class GameScreen {
    INTRO_CINEMATIC,
    CHARACTER_INTRO_CINEMATIC,
    CHAPTER_PROLOGUE_CINEMATIC,
    AUTH_CLOUD,
    HOME_HQ,
    MISSION_MAP,
    PRE_MISSION_BRIEFING,
    CINEMATIC_INSERTION,
    GAMEPLAY_COMBAT,
    CINEMATIC_KILLCAM,
    MISSION_DEBRIEF,
    ARMORY_GUNSMITH,
    SKILL_TREE,
    OPERATIONS_DAILY,
    BLACK_MARKET_STORE,
    SETTINGS
}

data class GameUiState(
    val currentScreen: GameScreen = GameScreen.HOME_HQ,
    val player: PlayerEntity? = null,
    val weapons: List<WeaponProgressEntity> = emptyList(),
    val missionRecords: List<MissionRecordEntity> = emptyList(),
    val skillRanks: List<SkillRankEntity> = emptyList(),
    val selectedChapterId: Int = 1,
    val activePrologueData: ChapterPrologueData? = null,
    val activeMission: MissionIntel? = null,
    val latestMissionResult: MissionResult? = null,
    val killCamHitZone: HitZone = HitZone.HEAD,
    val killCamIsHeadshot: Boolean = false,
    val missionElapsedTimeSec: Int = 0,
    val shotsFiredInCurrentMission: Int = 0,
    val shotsHitInCurrentMission: Int = 0,
    val headshotsInCurrentMission: Int = 0,
    val isDoubleRewardClaimed: Boolean = false,
    val isCloudAuthenticating: Boolean = false,
    val cloudAuthSuccessMessage: String? = null,
    val dailyBonusClaimedMessage: String? = null,
    val isFirstLaunchInitDone: Boolean = false
)

class SniperGameViewModel(application: Application) : AndroidViewModel(application) {

    val repository: SniperRepository
    val missionRepository: MissionRepository
    val soundEngine: TacticalSoundEngine

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        val db = SniperDatabase.getInstance(application)
        repository = SniperRepository(db.sniperDao())
        missionRepository = MissionRepository(db.missionDao())
        soundEngine = TacticalSoundEngine(application)

        viewModelScope.launch {
            repository.initializeIfEmpty()
            missionRepository.seedInitialMissionsIfEmpty(GameContent.getAllMissions())

            // Observe repository flows
            combine(
                repository.playerProfile,
                repository.weapons,
                repository.missionRecords,
                repository.skillRanks
            ) { player, weapons, missions, skills ->
                if (player != null) {
                    soundEngine.soundEnabled = player.soundEnabled
                    soundEngine.hapticsEnabled = player.hapticsEnabled
                }
                _uiState.update { current ->
                    // Scene Management: on initial startup detection, route to appropriate screen
                    val targetInitialScreen = if (!current.isFirstLaunchInitDone && player != null) {
                        SceneManager.determineInitialScreen(
                            hasSeenLaunchIntro = player.hasSeenLaunchIntro,
                            hasSeenCharacterIntro = player.hasSeenCharacterIntro
                        )
                    } else {
                        current.currentScreen
                    }

                    current.copy(
                        currentScreen = targetInitialScreen,
                        isFirstLaunchInitDone = true,
                        player = player,
                        weapons = weapons,
                        missionRecords = missions,
                        skillRanks = skills
                    )
                }
            }.collect()
        }
    }

    fun finishIntroCinematic() {
        soundEngine.playRadioChirp()
        viewModelScope.launch {
            repository.markLaunchIntroSeen()
            val player = _uiState.value.player
            if (player?.hasSeenCharacterIntro == false) {
                _uiState.update { it.copy(currentScreen = GameScreen.CHARACTER_INTRO_CINEMATIC) }
            } else {
                _uiState.update { it.copy(currentScreen = GameScreen.AUTH_CLOUD) }
            }
        }
    }

    fun finishCharacterIntroCinematic() {
        soundEngine.playBoltReload()
        viewModelScope.launch {
            repository.markCharacterIntroSeen()
            _uiState.update { it.copy(currentScreen = GameScreen.AUTH_CLOUD) }
        }
    }

    fun replayLaunchCinematic() {
        soundEngine.playRadioChirp()
        _uiState.update { it.copy(currentScreen = GameScreen.INTRO_CINEMATIC) }
    }

    fun replayCharacterIntro() {
        soundEngine.playBoltReload()
        _uiState.update { it.copy(currentScreen = GameScreen.CHARACTER_INTRO_CINEMATIC) }
    }

    fun replayChapterPrologue(chapterId: Int) {
        soundEngine.playRadioChirp()
        val prologueData = SceneManager.getChapterPrologueData(chapterId)
        _uiState.update {
            it.copy(
                selectedChapterId = chapterId,
                activePrologueData = prologueData,
                currentScreen = GameScreen.CHAPTER_PROLOGUE_CINEMATIC
            )
        }
    }

    fun loginOrRegisterOperator(
        callsign: String,
        email: String,
        unit: String,
        isCloudSync: Boolean,
        onSuccess: () -> Unit = {}
    ) {
        soundEngine.playBoltReload()
        _uiState.update { it.copy(isCloudAuthenticating = true) }

        viewModelScope.launch {
            kotlinx.coroutines.delay(1200) // Realistic cloud handshake simulation
            repository.loginOrRegisterCloudOperator(
                callsign = callsign,
                email = email,
                unit = unit,
                isCloudSync = isCloudSync
            )
            soundEngine.playVictoryFanfare()
            _uiState.update {
                it.copy(
                    isCloudAuthenticating = false,
                    currentScreen = GameScreen.HOME_HQ,
                    dailyBonusClaimedMessage = "Bienvenue Opérateur ${callsign.ifBlank { "Spectre-01" }} ! Profil synchronisé avec le Cloud Database."
                )
            }
            onSuccess()
        }
    }

    fun syncCloudDatabase() {
        soundEngine.playCashSound()
        viewModelScope.launch {
            repository.syncCloudData()
            _uiState.update {
                it.copy(dailyBonusClaimedMessage = "Synchronisation Cloud Database effectuée avec succès !")
            }
        }
    }

    fun logoutOperator() {
        soundEngine.playRadioChirp()
        _uiState.update { it.copy(currentScreen = GameScreen.AUTH_CLOUD) }
    }

    fun navigateTo(screen: GameScreen) {
        soundEngine.playZoomClick()
        _uiState.update { it.copy(currentScreen = screen) }
    }

    fun selectChapter(chapterId: Int) {
        soundEngine.playZoomClick()
        val player = _uiState.value.player
        val shouldPlayPrologue = SceneManager.shouldPlayChapterPrologue(chapterId, player?.seenChapterCinematics)

        if (shouldPlayPrologue) {
            val prologueData = SceneManager.getChapterPrologueData(chapterId)
            _uiState.update {
                it.copy(
                    selectedChapterId = chapterId,
                    activePrologueData = prologueData,
                    currentScreen = GameScreen.CHAPTER_PROLOGUE_CINEMATIC
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    selectedChapterId = chapterId,
                    currentScreen = GameScreen.MISSION_MAP
                )
            }
        }
    }

    fun finishChapterPrologue() {
        soundEngine.playBoltReload()
        val chapterId = _uiState.value.selectedChapterId
        viewModelScope.launch {
            repository.markChapterCinematicSeen(chapterId)
            _uiState.update { it.copy(currentScreen = GameScreen.MISSION_MAP) }
        }
    }

    fun startMission(mission: MissionIntel) {
        soundEngine.playBoltReload()
        _uiState.update {
            it.copy(
                activeMission = mission,
                currentScreen = GameScreen.PRE_MISSION_BRIEFING,
                missionElapsedTimeSec = 0,
                shotsFiredInCurrentMission = 0,
                shotsHitInCurrentMission = 0,
                headshotsInCurrentMission = 0,
                isDoubleRewardClaimed = false
            )
        }
    }

    fun launchMissionDeployment() {
        soundEngine.playRadioChirp()
        _uiState.update { it.copy(currentScreen = GameScreen.CINEMATIC_INSERTION) }
    }

    fun finishInsertionCinematic() {
        soundEngine.playBoltReload()
        _uiState.update { it.copy(currentScreen = GameScreen.GAMEPLAY_COMBAT) }
    }

    fun finishKillCamCinematic() {
        soundEngine.playVictoryFanfare()
        _uiState.update { it.copy(currentScreen = GameScreen.MISSION_DEBRIEF) }
    }

    fun onShotFired(hitZone: HitZone, target: TacticalTarget?, isHeadshot: Boolean, distanceMeters: Int) {
        val player = _uiState.value.player ?: return
        val currentActiveMission = _uiState.value.activeMission ?: return

        val weaponSpecs = GameContent.weaponsCatalog.find { it.id == player.equippedWeaponId }
            ?: GameContent.weaponsCatalog.first()

        // Sound effects based on hit zone
        when (hitZone) {
            HitZone.EXPLOSIVE_BARREL -> {
                soundEngine.playExplosionSound()
            }
            HitZone.HEAD -> {
                soundEngine.playFleshImpact()
                soundEngine.playHeadshotDing()
            }
            HitZone.CHEST, HitZone.LIMB -> {
                soundEngine.playFleshImpact()
            }
            HitZone.MISS -> {
                soundEngine.playSteelImpact()
            }
            else -> {}
        }

        val newShotsFired = _uiState.value.shotsFiredInCurrentMission + 1
        var newShotsHit = _uiState.value.shotsHitInCurrentMission
        var newHeadshots = _uiState.value.headshotsInCurrentMission

        if (hitZone != HitZone.MISS) {
            newShotsHit++
        }
        if (isHeadshot) {
            newHeadshots++
        }

        _uiState.update {
            it.copy(
                shotsFiredInCurrentMission = newShotsFired,
                shotsHitInCurrentMission = newShotsHit,
                headshotsInCurrentMission = newHeadshots
            )
        }

        // Check mission victory or failure conditions
        if (hitZone == HitZone.HOSTAGE_CIVILIAN) {
            // Mission failed! Collateral damage
            val result = MissionResult(
                missionId = currentActiveMission.id,
                isVictory = false,
                starsEarned = 0,
                totalScore = 200,
                headshotsCount = newHeadshots,
                accuracyPercent = (newShotsHit * 100 / newShotsFired).coerceIn(0, 100),
                completionTimeSec = 15,
                goldEarned = 50,
                gemsEarned = 0,
                xpEarned = 25,
                wasHeadshotPrimary = false,
                timeBonusMet = false,
                noCollateralBonus = false,
                failReason = "ÉCHEC : Dommage collatéral sur un civil innocent !"
            )
            viewModelScope.launch {
                kotlinx.coroutines.delay(1200)
                _uiState.update { it.copy(latestMissionResult = result, currentScreen = GameScreen.MISSION_DEBRIEF) }
            }
        } else if ((target?.isPrimaryTarget == true && target.isEliminated) || (hitZone == HitZone.EXPLOSIVE_BARREL)) {
            // Target neutralized! Victory
            val accuracyPct = (newShotsHit * 100 / newShotsFired).coerceIn(0, 100)
            val timeBonusMet = _uiState.value.missionElapsedTimeSec <= 35
            val headshotBonus = isHeadshot

            var stars = 1
            if (headshotBonus) stars++
            if (accuracyPct >= 80) stars++

            val baseScore = 2500
            val headshotScore = if (headshotBonus) 1500 else 0
            val accuracyScore = accuracyPct * 15
            val timeScore = (50 - _uiState.value.missionElapsedTimeSec).coerceAtLeast(0) * 30
            val totalScore = baseScore + headshotScore + accuracyScore + timeScore

            val result = MissionResult(
                missionId = currentActiveMission.id,
                isVictory = true,
                starsEarned = stars.coerceIn(1, 3),
                totalScore = totalScore,
                headshotsCount = newHeadshots,
                accuracyPercent = accuracyPct,
                completionTimeSec = _uiState.value.missionElapsedTimeSec.coerceAtLeast(8),
                goldEarned = currentActiveMission.rewardGold + (if (stars == 3) 300 else 0),
                gemsEarned = currentActiveMission.rewardGems,
                xpEarned = currentActiveMission.rewardXp,
                wasHeadshotPrimary = headshotBonus,
                timeBonusMet = timeBonusMet,
                noCollateralBonus = true
            )

            viewModelScope.launch {
                repository.recordMissionVictory(
                    missionId = currentActiveMission.id,
                    chapterId = currentActiveMission.chapterId,
                    stars = result.starsEarned,
                    score = result.totalScore,
                    accuracy = result.accuracyPercent,
                    timeSec = result.completionTimeSec,
                    goldEarned = result.goldEarned,
                    gemsEarned = result.gemsEarned,
                    xpEarned = result.xpEarned,
                    headshots = result.headshotsCount,
                    kills = 1,
                    distanceMeters = currentActiveMission.distanceMeters,
                    doubleReward = false
                )

                // Play Slow-Motion Bullet Killcam Cinematic
                soundEngine.playCinematicWhoosh()
                soundEngine.playBulletFlyby()
                _uiState.update {
                    it.copy(
                        latestMissionResult = result,
                        killCamHitZone = hitZone,
                        killCamIsHeadshot = isHeadshot,
                        currentScreen = GameScreen.CINEMATIC_KILLCAM
                    )
                }
            }
        }
    }

    fun claimDoubleReward() {
        val result = _uiState.value.latestMissionResult ?: return
        if (_uiState.value.isDoubleRewardClaimed) return

        soundEngine.playCashSound()
        viewModelScope.launch {
            repository.addGoldAndGems(result.goldEarned, result.gemsEarned)
            _uiState.update { it.copy(isDoubleRewardClaimed = true) }
        }
    }

    fun unlockWeapon(weaponId: String) {
        val weaponSpec = GameContent.weaponsCatalog.find { it.id == weaponId } ?: return
        viewModelScope.launch {
            val success = repository.unlockWeapon(weaponId, weaponSpec.costGold, weaponSpec.costGems)
            if (success) {
                soundEngine.playCashSound()
            }
        }
    }

    fun equipWeapon(weaponId: String) {
        soundEngine.playBoltReload()
        viewModelScope.launch {
            repository.equipWeapon(weaponId)
        }
    }

    fun upgradeWeaponStat(weaponId: String, stat: String, costGold: Int) {
        viewModelScope.launch {
            val success = repository.upgradeWeaponStat(weaponId, stat, costGold)
            if (success) {
                soundEngine.playCashSound()
            }
        }
    }

    fun upgradeSkill(skillId: String) {
        viewModelScope.launch {
            val success = repository.upgradeSkill(skillId)
            if (success) {
                soundEngine.playVictoryFanfare()
            }
        }
    }

    fun claimDailyBonus() {
        viewModelScope.launch {
            val reward = repository.claimDailyBonus()
            if (reward != null) {
                soundEngine.playCashSound()
                _uiState.update {
                    it.copy(dailyBonusClaimedMessage = "Récompense du jour réclamée : +${reward.first} Or, +${reward.second} Gemmes !")
                }
            }
        }
    }

    fun dismissDailyBonusMessage() {
        _uiState.update { it.copy(dailyBonusClaimedMessage = null) }
    }

    fun updateSettings(sound: Boolean, haptics: Boolean, sensitivity: Float, invertedY: Boolean) {
        soundEngine.soundEnabled = sound
        soundEngine.hapticsEnabled = haptics
        viewModelScope.launch {
            repository.updateSettings(sound, haptics, sensitivity, invertedY)
        }
    }

    fun buyCrate(type: String) {
        soundEngine.playCashSound()
        viewModelScope.launch {
            when (type) {
                "FREE" -> repository.addGoldAndGems(800, 5)
                "SILVER" -> repository.addGoldAndGems(5000, 20)
                "GOLD" -> repository.addGoldAndGems(15000, 80)
                "DIAMOND" -> repository.addGoldAndGems(50000, 300)
            }
        }
    }
}
