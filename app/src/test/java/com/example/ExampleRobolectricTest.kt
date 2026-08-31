package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.GameContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

import androidx.room.Room
import com.example.db.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var db: SniperDatabase
    private lateinit var missionDao: MissionDao
    private lateinit var missionRepository: MissionRepository

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, SniperDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        missionDao = db.missionDao()
        missionRepository = MissionRepository(missionDao)
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Sniper Zone", appName)
    }

    @Test
    fun `verify room missions schema dao and repository operations`() = runBlocking {
        // 1. Verify Entity Schema fields (title, objective, difficultyLevel, status)
        val mission1 = MissionEntity(
            id = "c1_m1",
            title = "Opération Silence Radio",
            objective = "Éliminer le guetteur sur la tour de communication",
            secondaryObjective = "Tir en pleine tête",
            difficultyLevel = MissionDifficultyLevel.RECRUIT.value,
            status = MissionStatus.AVAILABLE.value,
            chapterId = 1,
            missionNumber = 1,
            rewardGold = 500,
            rewardGems = 10,
            rewardXp = 100,
            targetName = "Guetteur Alpha",
            distanceMeters = 320,
            timeLimitSec = 60
        )

        val mission2 = MissionEntity(
            id = "c1_m2",
            title = "Frappe Chirurgicale",
            objective = "Neutraliser le commandant de la base ennemie",
            secondaryObjective = "Ne pas déclencher l'alarme",
            difficultyLevel = MissionDifficultyLevel.VETERAN.value,
            status = MissionStatus.LOCKED.value,
            chapterId = 1,
            missionNumber = 2,
            rewardGold = 800,
            rewardGems = 15,
            rewardXp = 200,
            targetName = "Commandant Petrov",
            distanceMeters = 550,
            timeLimitSec = 45,
            isBossMission = false
        )

        val missionBoss = MissionEntity(
            id = "c1_m10_boss",
            title = "L'Ombre de Damas",
            objective = "Éliminer le général renégat et sécuriser les codes",
            secondaryObjective = "Tir parfait sans rater une balle",
            difficultyLevel = MissionDifficultyLevel.SPECIAL_OPS.value,
            status = MissionStatus.LOCKED.value,
            chapterId = 1,
            missionNumber = 10,
            rewardGold = 2500,
            rewardGems = 50,
            rewardXp = 800,
            targetName = "Général Voronin",
            distanceMeters = 980,
            timeLimitSec = 90,
            isBossMission = true
        )

        // 2. Insert into repository
        missionRepository.insertMissions(listOf(mission1, mission2, missionBoss))

        // 3. Verify observable streams
        val allMissions = missionRepository.allMissions.first()
        assertEquals(3, allMissions.size)

        // Verify status filtering
        val availableMissions = missionRepository.getMissionsByStatus(MissionStatus.AVAILABLE).first()
        assertEquals(1, availableMissions.size)
        assertEquals("c1_m1", availableMissions[0].id)
        assertTrue(availableMissions[0].isAvailable)
        assertFalse(availableMissions[0].isLocked)
        assertFalse(availableMissions[0].isCompleted)

        val lockedMissions = missionRepository.getMissionsByStatus(MissionStatus.LOCKED).first()
        assertEquals(2, lockedMissions.size)

        // Verify difficulty filtering
        val specialOpsMissions = missionRepository.getMissionsByDifficulty(MissionDifficultyLevel.SPECIAL_OPS).first()
        assertEquals(1, specialOpsMissions.size)
        assertEquals("c1_m10_boss", specialOpsMissions[0].id)
        assertEquals("Opérations Spéciales", specialOpsMissions[0].difficultyLevel)

        // 4. Test Complete Mission & automatic unlock next
        missionRepository.completeMission(
            missionId = "c1_m1",
            stars = 3,
            score = 15400,
            accuracy = 100,
            timeSec = 22,
            nextMissionId = "c1_m2"
        )

        val updatedM1 = missionRepository.getMissionDirect("c1_m1")
        assertNotNull(updatedM1)
        assertEquals(MissionStatus.COMPLETED.value, updatedM1?.status)
        assertTrue(updatedM1?.isCompleted == true)
        assertEquals(3, updatedM1?.starsEarned)
        assertEquals(15400, updatedM1?.highScore)
        assertEquals(100, updatedM1?.bestAccuracyPercent)
        assertEquals(22, updatedM1?.bestTimeSec)

        // Verify next mission is unlocked (available)
        val updatedM2 = missionRepository.getMissionDirect("c1_m2")
        assertNotNull(updatedM2)
        assertEquals(MissionStatus.AVAILABLE.value, updatedM2?.status)
        assertTrue(updatedM2?.isAvailable == true)

        // Completed count
        val completedCount = missionRepository.completedCount.first()
        assertEquals(1, completedCount)
    }

    @Test
    fun `verify game content completeness`() {
        // Chapters check
        assertEquals(6, GameContent.chapters.size)

        // Missions check (60 campaign missions)
        val allMissions = GameContent.getAllMissions()
        assertEquals(60, allMissions.size)

        // Weapons check
        assertEquals(9, GameContent.weaponsCatalog.size)
        val starterRifle = GameContent.weaponsCatalog.find { it.id == "famas_f1" }
        assertNotNull(starterRifle)
        assertEquals(0, starterRifle?.costGold) // Starter rifle is free

        // Skills check
        assertEquals(6, GameContent.skillsCatalog.size)

        // Boss missions check
        val bosses = allMissions.filter { it.isBossMission }
        assertEquals(6, bosses.size)
    }

    @Test
    fun `verify scene manager sequencing logic`() {
        // First launch: should play launch intro
        val firstScreen = com.example.scene.SceneManager.determineInitialScreen(
            hasSeenLaunchIntro = false,
            hasSeenCharacterIntro = false
        )
        assertEquals(com.example.ui.viewmodel.GameScreen.INTRO_CINEMATIC, firstScreen)

        // After launch intro seen but character intro unseen: should play character intro
        val secondScreen = com.example.scene.SceneManager.determineInitialScreen(
            hasSeenLaunchIntro = true,
            hasSeenCharacterIntro = false
        )
        assertEquals(com.example.ui.viewmodel.GameScreen.CHARACTER_INTRO_CINEMATIC, secondScreen)

        // Both intros seen: should proceed to Home HQ
        val homeScreen = com.example.scene.SceneManager.determineInitialScreen(
            hasSeenLaunchIntro = true,
            hasSeenCharacterIntro = true
        )
        assertEquals(com.example.ui.viewmodel.GameScreen.HOME_HQ, homeScreen)

        // Chapter prologue sequencing: unseen chapter should trigger prologue
        assertTrue(com.example.scene.SceneManager.shouldPlayChapterPrologue(1, ""))
        assertTrue(com.example.scene.SceneManager.shouldPlayChapterPrologue(2, "1"))
        org.junit.Assert.assertFalse(com.example.scene.SceneManager.shouldPlayChapterPrologue(1, "1,2"))
        org.junit.Assert.assertFalse(com.example.scene.SceneManager.shouldPlayChapterPrologue(2, "1,2"))
    }
}
