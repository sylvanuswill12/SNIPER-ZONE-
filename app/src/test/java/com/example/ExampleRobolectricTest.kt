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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Sniper Zone", appName)
    }

    @Test
    fun `verify game content completeness`() {
        // Chapters check
        assertEquals(6, GameContent.chapters.size)

        // Missions check (60 campaign missions)
        val allMissions = GameContent.getAllMissions()
        assertEquals(60, allMissions.size)

        // Weapons check
        assertEquals(5, GameContent.weaponsCatalog.size)
        val m40 = GameContent.weaponsCatalog.find { it.id == "m40a5_scout" }
        assertNotNull(m40)
        assertEquals(0, m40?.costGold) // Starter rifle is free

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
