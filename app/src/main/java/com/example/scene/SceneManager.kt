package com.example.scene

import com.example.data.GameContent
import com.example.model.ChapterInfo
import com.example.ui.viewmodel.GameScreen

/**
 * Enumeration of cinematic scene categories managed by the Scene Manager.
 */
enum class CinematicSceneType {
    PRE_LAUNCH_SATELLITE,
    CHARACTER_INTRO_DOSSIER,
    CHAPTER_PROLOGUE,
    MISSION_INSERTION,
    BULLET_KILLCAM
}

/**
 * Contextual metadata for Chapter Prologue Cinematics.
 */
data class ChapterPrologueData(
    val chapterId: Int,
    val chapterName: String,
    val subtitle: String,
    val location: String,
    val environmentTheme: String,
    val threatLevel: String,
    val targetCommander: String,
    val dispatchMessage: String,
    val missionCount: Int,
    val primaryObjective: String
)

/**
 * Scene Manager for coordinating application lifecycle transitions,
 * pre-launch sequences, character introductions, and chapter prologues.
 */
object SceneManager {

    /**
     * Determines the initial entry screen based on the player's saved cinematic progress.
     * - First launch: Plays PRE_LAUNCH_SATELLITE -> CHARACTER_INTRO_DOSSIER -> AUTH_CLOUD -> HOME_HQ.
     * - Subsequent launches: Directly jumps to HOME_HQ (or AUTH_CLOUD if not synced).
     */
    fun determineInitialScreen(hasSeenLaunchIntro: Boolean, hasSeenCharacterIntro: Boolean): GameScreen {
        return when {
            !hasSeenLaunchIntro -> GameScreen.INTRO_CINEMATIC
            !hasSeenCharacterIntro -> GameScreen.CHARACTER_INTRO_CINEMATIC
            else -> GameScreen.HOME_HQ
        }
    }

    /**
     * Checks if a chapter prologue cinematic should automatically play when the player selects a chapter.
     * Only returns true if the chapter ID has not yet been registered as seen.
     */
    fun shouldPlayChapterPrologue(chapterId: Int, seenChaptersCsv: String?): Boolean {
        if (seenChaptersCsv.isNullOrBlank()) return true
        val seenSet = seenChaptersCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
        return !seenSet.contains(chapterId)
    }

    /**
     * Retrieves rich tactical prologue briefing data for any chapter.
     */
    fun getChapterPrologueData(chapterId: Int): ChapterPrologueData {
        val chapter = GameContent.chapters.find { it.id == chapterId } ?: GameContent.chapters.first()
        val allMissions = GameContent.getAllMissions().filter { it.chapterId == chapterId }

        return when (chapterId) {
            1 -> ChapterPrologueData(
                chapterId = 1,
                chapterName = chapter.name,
                subtitle = chapter.subtitle,
                location = chapter.location,
                environmentTheme = chapter.environmentTheme,
                threatLevel = "ENTRAÎNEMENT // SÉCURISÉ",
                targetCommander = "Instructeur Sergent-Chef Vance",
                dispatchMessage = "QG RECONNAISSANCE : Bienvenue au camp d'entraînement Delta. Calibrez votre optique, compensez la force du vent et réalisez vos premiers tirs de qualification à longue portée.",
                missionCount = allMissions.size,
                primaryObjective = "Acquérir les techniques de tir d'élite et neutraliser les cibles mobiles."
            )
            2 -> ChapterPrologueData(
                chapterId = 2,
                chapterName = chapter.name,
                subtitle = chapter.subtitle,
                location = chapter.location,
                environmentTheme = chapter.environmentTheme,
                threatLevel = "ÉLEVÉE // ZONE URBAINE DENSE",
                targetCommander = "Viktor 'El Lobo' Chenko - Chef de cartel",
                dispatchMessage = "QG OPÉRATIONS : Déploiement sur les toits de Néo-Metropolis. Le cartel s'est emparé du secteur financier. Neutralisez les snipers ennemis et protégez les informateurs au sol sous la pluie battante.",
                missionCount = allMissions.size,
                primaryObjective = "Éliminer la direction du cartel sans causer de dommages collatéraux civils."
            )
            3 -> ChapterPrologueData(
                chapterId = 3,
                chapterName = chapter.name,
                subtitle = chapter.subtitle,
                location = chapter.location,
                environmentTheme = chapter.environmentTheme,
                threatLevel = "CRITIQUE // FORTERESSE FORTIFIÉE",
                targetCommander = "Général Karkov - Commandant Renégat",
                dispatchMessage = "QG BLACK OPS : Infiltration dans le massif d'Asie Centrale. La forteresse ennemie abrite un système radar balistique lourd. Détruisez les sentinelles de garde et les officiers clés.",
                missionCount = allMissions.size,
                primaryObjective = "Saboter le réseau radar et éliminer les tireurs d'élite embusqués."
            )
            4 -> ChapterPrologueData(
                chapterId = 4,
                chapterName = chapter.name,
                subtitle = chapter.subtitle,
                location = chapter.location,
                environmentTheme = chapter.environmentTheme,
                threatLevel = "EXTRÊME // CONVOIS LOURDS ARMÉS",
                targetCommander = "Tariq Al-Mansoor - Trafiquant d'Armes",
                dispatchMessage = "QG DÉSERT : Vents violents et mirages thermiques au-dessus de la raffinerie Al-Zuhar. Interceptez les convois blindés et faites exploser les dépôts de carburant clandestins.",
                missionCount = allMissions.size,
                primaryObjective = "Neutraliser les convois de ravitaillement et les commandants de terrain."
            )
            5 -> ChapterPrologueData(
                chapterId = 5,
                chapterName = chapter.name,
                subtitle = chapter.subtitle,
                location = chapter.location,
                environmentTheme = chapter.environmentTheme,
                threatLevel = "CLASSIFIÉ // ARSENAL BIOLOGIQUE",
                targetCommander = "Dr. Aris Thorne - Syndicat Apex",
                dispatchMessage = "QG FORCES SPÉCIALES : Assaut nocturne sur le terminal 9 en mer du Nord. Sécurisez la cargaison biologique et neutralisez les mercenaires de l'Apex avant le départ du cargo.",
                missionCount = allMissions.size,
                primaryObjective = "Intercepter la cargaison virale et éliminer les commandos Apex."
            )
            6 -> ChapterPrologueData(
                chapterId = 6,
                chapterName = chapter.name,
                subtitle = chapter.subtitle,
                location = chapter.location,
                environmentTheme = chapter.environmentTheme,
                threatLevel = "MENACE ULTIME // SILO NUCLÉAIRE ACTIF",
                targetCommander = "Dmitri Volkov - Chef Suprême de la Légion",
                dispatchMessage = "QG ÉTAT-MAJOR : Tempête de neige à -30°C sur le silo arctique. Compte à rebours de tir balistique engagé. Tir chirurgical obligatoire sur le chef suprême avant le lancement final.",
                missionCount = allMissions.size,
                primaryObjective = "Stopper la séquence de lancement et éliminer Dmitri Volkov."
            )
            else -> ChapterPrologueData(
                chapterId = chapterId,
                chapterName = chapter.name,
                subtitle = chapter.subtitle,
                location = chapter.location,
                environmentTheme = chapter.environmentTheme,
                threatLevel = "OPÉRATION TACTIQUE",
                targetCommander = "Cible Principale Non Identifiée",
                dispatchMessage = "QG OVERWATCH : Déploiement en cours. Préparez votre fusil et confirmez chaque tir.",
                missionCount = allMissions.size,
                primaryObjective = "Compléter tous les objectifs de mission."
            )
        }
    }
}
