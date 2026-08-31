package com.example

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GameContent
import com.example.ui.components.TacticalBottomNav
import com.example.ui.components.TacticalTopBar
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.TacticalDark
import com.example.ui.viewmodel.GameScreen
import com.example.ui.viewmodel.SniperGameViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SniperGameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Force landscape mode as requested
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                var isSettingsOpen by remember { mutableStateOf(false) }
                val snackbarHostState = remember { SnackbarHostState() }

                // Display daily bonus or rewards toast
                LaunchedEffect(uiState.dailyBonusClaimedMessage) {
                    uiState.dailyBonusClaimedMessage?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                        viewModel.dismissDailyBonusMessage()
                    }
                }

                // Handle back press
                BackHandler(enabled = uiState.currentScreen != GameScreen.HOME_HQ) {
                    when (uiState.currentScreen) {
                        GameScreen.INTRO_CINEMATIC -> viewModel.finishIntroCinematic()
                        GameScreen.CHARACTER_INTRO_CINEMATIC -> viewModel.finishCharacterIntroCinematic()
                        GameScreen.CHAPTER_PROLOGUE_CINEMATIC -> viewModel.finishChapterPrologue()
                        GameScreen.AUTH_CLOUD -> viewModel.navigateTo(GameScreen.INTRO_CINEMATIC)
                        GameScreen.PRE_MISSION_BRIEFING -> viewModel.navigateTo(GameScreen.MISSION_MAP)
                        GameScreen.CINEMATIC_INSERTION -> viewModel.finishInsertionCinematic()
                        GameScreen.GAMEPLAY_COMBAT -> viewModel.navigateTo(GameScreen.MISSION_MAP)
                        GameScreen.CINEMATIC_KILLCAM -> viewModel.finishKillCamCinematic()
                        GameScreen.MISSION_DEBRIEF -> viewModel.navigateTo(GameScreen.MISSION_MAP)
                        else -> viewModel.navigateTo(GameScreen.HOME_HQ)
                    }
                }

                val showTopAndBottomBars = uiState.currentScreen != GameScreen.INTRO_CINEMATIC &&
                        uiState.currentScreen != GameScreen.CHARACTER_INTRO_CINEMATIC &&
                        uiState.currentScreen != GameScreen.CHAPTER_PROLOGUE_CINEMATIC &&
                        uiState.currentScreen != GameScreen.AUTH_CLOUD &&
                        uiState.currentScreen != GameScreen.GAMEPLAY_COMBAT &&
                        uiState.currentScreen != GameScreen.CINEMATIC_INSERTION &&
                        uiState.currentScreen != GameScreen.CINEMATIC_KILLCAM &&
                        uiState.currentScreen != GameScreen.PRE_MISSION_BRIEFING &&
                        uiState.currentScreen != GameScreen.MISSION_DEBRIEF

                Scaffold(
                    topBar = {
                        if (showTopAndBottomBars) {
                            TacticalTopBar(
                                player = uiState.player,
                                onOpenSettings = { isSettingsOpen = true },
                                onOpenStore = { viewModel.navigateTo(GameScreen.BLACK_MARKET_STORE) }
                            )
                        }
                    },
                    bottomBar = {
                        if (showTopAndBottomBars) {
                            TacticalBottomNav(
                                currentScreen = uiState.currentScreen,
                                onSelectScreen = { viewModel.navigateTo(it) }
                            )
                        }
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    containerColor = TacticalDark,
                    modifier = Modifier.fillMaxSize()
                ) { paddingValues ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (showTopAndBottomBars) paddingValues else PaddingValues())
                            .background(TacticalDark)
                    ) {
                        AnimatedContent(
                            targetState = uiState.currentScreen,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "ScreenTransition"
                        ) { screen ->
                            when (screen) {
                                GameScreen.INTRO_CINEMATIC -> {
                                    GameIntroCinematicScreen(
                                        onFinishIntro = { viewModel.finishIntroCinematic() }
                                    )
                                }

                                GameScreen.CHARACTER_INTRO_CINEMATIC -> {
                                    CharacterIntroScreen(
                                        player = uiState.player,
                                        onFinishCharacterIntro = { viewModel.finishCharacterIntroCinematic() }
                                    )
                                }

                                GameScreen.CHAPTER_PROLOGUE_CINEMATIC -> {
                                    val prologue = uiState.activePrologueData
                                        ?: com.example.scene.SceneManager.getChapterPrologueData(uiState.selectedChapterId)
                                    ChapterPrologueScreen(
                                        prologueData = prologue,
                                        onFinishPrologue = { viewModel.finishChapterPrologue() }
                                    )
                                }

                                GameScreen.AUTH_CLOUD -> {
                                    CloudAuthScreen(
                                        player = uiState.player,
                                        isAuthenticating = uiState.isCloudAuthenticating,
                                        onAuthenticate = { callsign, email, unit, sync ->
                                            viewModel.loginOrRegisterOperator(callsign, email, unit, sync)
                                        },
                                        onQuickGuestPlay = {
                                            viewModel.loginOrRegisterOperator(
                                                callsign = uiState.player?.callsign ?: "Spectre-01",
                                                email = uiState.player?.cloudEmail ?: "spectre01@sniperzone.hq",
                                                unit = uiState.player?.specialUnit ?: "USMC Scout Sniper Recon",
                                                isCloudSync = true
                                            )
                                        }
                                    )
                                }

                                GameScreen.HOME_HQ -> {
                                    HomeScreen(
                                        player = uiState.player,
                                        weapons = uiState.weapons,
                                        onStartQuickMission = {
                                            val firstIncomplete = GameContent.getAllMissions().find { m ->
                                                uiState.missionRecords.find { it.missionId == m.id }?.isCompleted != true
                                            } ?: GameContent.getAllMissions().first()
                                            viewModel.startMission(firstIncomplete)
                                        },
                                        onClaimDailyReward = { viewModel.claimDailyBonus() },
                                        onNavigateTo = { viewModel.navigateTo(it) }
                                    )
                                }

                                GameScreen.MISSION_MAP -> {
                                    MissionMapScreen(
                                        selectedChapterId = uiState.selectedChapterId,
                                        missionRecords = uiState.missionRecords,
                                        onSelectChapter = { viewModel.selectChapter(it) },
                                        onStartMission = { viewModel.startMission(it) },
                                        onReplayChapterPrologue = { viewModel.replayChapterPrologue(it) }
                                    )
                                }

                                GameScreen.PRE_MISSION_BRIEFING -> {
                                    val activeM = uiState.activeMission ?: GameContent.getAllMissions().first()
                                    PreMissionScreen(
                                        mission = activeM,
                                        player = uiState.player,
                                        weapons = uiState.weapons,
                                        onStartDeployment = { viewModel.launchMissionDeployment() },
                                        onOpenArmory = { viewModel.navigateTo(GameScreen.ARMORY_GUNSMITH) },
                                        onBack = { viewModel.navigateTo(GameScreen.MISSION_MAP) }
                                    )
                                }

                                GameScreen.CINEMATIC_INSERTION -> {
                                    val activeM = uiState.activeMission ?: GameContent.getAllMissions().first()
                                    InsertionCinematicScreen(
                                        mission = activeM,
                                        onFinishCinematic = { viewModel.finishInsertionCinematic() }
                                    )
                                }

                                GameScreen.GAMEPLAY_COMBAT -> {
                                    val activeM = uiState.activeMission ?: GameContent.getAllMissions().first()
                                    val skillsMap = uiState.skillRanks.associate { it.skillId to it.currentLevel }
                                    GameplayScreen(
                                        mission = activeM,
                                        player = uiState.player,
                                        weapons = uiState.weapons,
                                        skillRanks = skillsMap,
                                        onFireShot = { zone, target, headshot, distance ->
                                            viewModel.onShotFired(zone, target, headshot, distance)
                                        },
                                        onScopeZoomChanged = { viewModel.soundEngine.playZoomClick() },
                                        onHoldBreathTriggered = { viewModel.soundEngine.playHeartbeat() },
                                        onAbortMission = { viewModel.navigateTo(GameScreen.MISSION_MAP) }
                                    )
                                }

                                GameScreen.CINEMATIC_KILLCAM -> {
                                    val activeM = uiState.activeMission ?: GameContent.getAllMissions().first()
                                    KillCamCinematicScreen(
                                        mission = activeM,
                                        hitZone = uiState.killCamHitZone,
                                        isHeadshot = uiState.killCamIsHeadshot,
                                        onFinishKillCam = { viewModel.finishKillCamCinematic() }
                                    )
                                }

                                GameScreen.MISSION_DEBRIEF -> {
                                    DebriefingScreen(
                                        result = uiState.latestMissionResult,
                                        isDoubleClaimed = uiState.isDoubleRewardClaimed,
                                        onClaimDoubleReward = { viewModel.claimDoubleReward() },
                                        onNextMission = {
                                            val nextM = GameContent.getAllMissions().find { m ->
                                                uiState.missionRecords.find { it.missionId == m.id }?.isCompleted != true
                                            } ?: GameContent.getAllMissions().first()
                                            viewModel.startMission(nextM)
                                        },
                                        onReturnToHq = { viewModel.navigateTo(GameScreen.HOME_HQ) }
                                    )
                                }

                                GameScreen.ARMORY_GUNSMITH -> {
                                    ArmoryScreen(
                                        player = uiState.player,
                                        weapons = uiState.weapons,
                                        onEquipWeapon = { viewModel.equipWeapon(it) },
                                        onUnlockWeapon = { viewModel.unlockWeapon(it) },
                                        onUpgradeStat = { weaponId, stat, cost ->
                                            viewModel.upgradeWeaponStat(weaponId, stat, cost)
                                        }
                                    )
                                }

                                GameScreen.SKILL_TREE -> {
                                    SkillTreeScreen(
                                        player = uiState.player,
                                        skillRanks = uiState.skillRanks,
                                        onUpgradeSkill = { viewModel.upgradeSkill(it) }
                                    )
                                }

                                GameScreen.OPERATIONS_DAILY -> {
                                    OperationsScreen(
                                        player = uiState.player,
                                        onClaimContract = { gold, gems ->
                                            viewModel.buyCrate("FREE")
                                        }
                                    )
                                }

                                GameScreen.BLACK_MARKET_STORE -> {
                                    StoreScreen(
                                        player = uiState.player,
                                        onBuyCrate = { viewModel.buyCrate(it) }
                                    )
                                }

                                GameScreen.SETTINGS -> {
                                    // Handled as dialog
                                }
                            }
                        }

                        // Settings Dialog
                        if (isSettingsOpen) {
                            SettingsDialog(
                                player = uiState.player,
                                onDismiss = { isSettingsOpen = false },
                                onSaveSettings = { sound, haptics, sensitivity, invertedY ->
                                    viewModel.updateSettings(sound, haptics, sensitivity, invertedY)
                                },
                                onSyncCloud = { viewModel.syncCloudDatabase() },
                                onSwitchOperator = { viewModel.logoutOperator() },
                                onReplayLaunchIntro = { viewModel.replayLaunchCinematic() },
                                onReplayCharacterIntro = { viewModel.replayCharacterIntro() },
                                onReplayChapterPrologue = { viewModel.replayChapterPrologue(it) }
                            )
                        }
                    }
                }
            }
        }
    }
}
