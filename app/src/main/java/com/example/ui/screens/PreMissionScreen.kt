package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameContent
import com.example.db.PlayerEntity
import com.example.db.WeaponProgressEntity
import com.example.model.MissionIntel
import com.example.ui.theme.*

/**
 * Military FPS Mission Briefing Screen (Écran de Mission).
 * Features:
 * - Mission Name and Location.
 * - Realistic Battlefield Zone backdrop (Base d'opérations / Zone de conflit).
 * - Primary Objective.
 * - Secondary Tactical Objectives.
 * - Difficulty Level selection (Recrue, Vétéran, Opérations Spéciales).
 * - Clear Rewards summary (Or, Diamants, XP).
 * - High-impact "COMMENCER LA MISSION" deployment button.
 */
@Composable
fun PreMissionScreen(
    mission: MissionIntel,
    player: PlayerEntity?,
    weapons: List<WeaponProgressEntity>,
    onStartDeployment: () -> Unit,
    onOpenArmory: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val equippedWeaponSpec = GameContent.weaponsCatalog.find { it.id == player?.equippedWeaponId }
        ?: GameContent.weaponsCatalog.first()

    var selectedDifficulty by remember { mutableStateOf("VÉTÉRAN") } // "RECRUE", "VÉTÉRAN", "OPS SPÉCIALES"

    val diffMultiplier = when (selectedDifficulty) {
        "RECRUE" -> 0.8f
        "OPS SPÉCIALES" -> 1.5f
        else -> 1.0f
    }

    val goldReward = (mission.rewardGold * diffMultiplier).toInt()
    val gemsReward = (mission.rewardGems * diffMultiplier).toInt()
    val xpReward = (mission.rewardXp * diffMultiplier).toInt()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TacticalDark)
    ) {
        // High-Quality Warzone Backdrop
        Image(
            painter = painterResource(id = R.drawable.img_combat_theater),
            contentDescription = "Mission Theater of Operations",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Dark Atmospheric Contrast Gradients
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFA090D14),
                            Color(0xEE090D14),
                            Color(0x99090D14),
                            Color(0xFA090D14)
                        )
                    )
                )
        )

        // Main Landscape Layout: 2 Main Columns
        Row(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // LEFT COLUMN: Mission Title, Theater Intel, Objectives & Difficulty
            Column(
                modifier = Modifier
                    .weight(1.1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Header with Back button
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(TacticalSurfaceDark)
                            .border(1.dp, TacticalBorder, CircleShape)
                            .testTag("pre_mission_back_btn")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TacticalAmber, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = TacticalAmber,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "ORDRE D'OPÉRATION #${mission.id}",
                                    style = TextStyle(color = Color.Black, fontSize = 8.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            val chapterName = GameContent.chapters.find { it.id == mission.chapterId }?.name ?: "ZONE DE GUERRE"
                            Text(
                                text = chapterName.uppercase(),
                                style = TextStyle(color = TacticalTeal, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            )
                        }
                        Text(
                            text = mission.title.uppercase(),
                            style = TextStyle(color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                        )
                    }
                }

                // Primary & Secondary Objectives Card
                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "OBJECTIFS TACTIQUES",
                            style = TextStyle(color = TacticalAmber, fontSize = 9.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                        )

                        // Primary Objective
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.RadioButtonChecked, contentDescription = null, tint = TacticalAmber, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "PRINCIPAL : ${mission.primaryObjective}",
                                style = TextStyle(color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            )
                        }

                        // Secondary Objectives
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircleOutline, contentDescription = null, tint = TacticalTeal, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SECONDAIRE 1 : Élimination par tir à la tête (Headshot)",
                                style = TextStyle(color = TextSecondary, fontSize = 10.sp)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircleOutline, contentDescription = null, tint = TacticalTeal, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SECONDAIRE 2 : Aucun déclenchement d'alarme",
                                style = TextStyle(color = TextSecondary, fontSize = 10.sp)
                            )
                        }
                    }
                }

                // Difficulty Selector: RECRUE / VÉTÉRAN / OPÉRATIONS SPÉCIALES
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "NIVEAU DE DIFFICULTÉ",
                        style = TextStyle(color = TextSecondary, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val difficulties = listOf("RECRUE" to TacticalGreen, "VÉTÉRAN" to TacticalAmber, "OPS SPÉCIALES" to TacticalRed)
                        difficulties.forEach { (diffLabel, diffColor) ->
                            val isSelected = selectedDifficulty == diffLabel
                            Surface(
                                color = if (isSelected) diffColor.copy(alpha = 0.25f) else TacticalSurfaceDark,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, if (isSelected) diffColor else TacticalBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clickable { selectedDifficulty = diffLabel }
                                    .testTag("difficulty_$diffLabel")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = diffLabel,
                                        style = TextStyle(
                                            color = if (isSelected) diffColor else TextSecondary,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // RIGHT COLUMN: Intel Target Card, Rewards Breakdown & Start Button
            Column(
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Target Recon Card
                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "RECONNAISSANCE CIBLE",
                                style = TextStyle(color = TacticalTeal, fontSize = 9.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                            )
                            Surface(
                                color = TacticalRed.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(1.dp, TacticalRed)
                            ) {
                                Text(
                                    text = "PRIORITAIRE",
                                    style = TextStyle(color = TacticalRed, fontSize = 8.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace),
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = mission.targetName.uppercase(),
                            style = TextStyle(color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                        )
                        Text(
                            text = "Distance d'engagement : ${mission.distanceMeters} mètres",
                            style = TextStyle(color = TacticalAmber, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Indice visuel : ${mission.targetClue}",
                            style = TextStyle(color = TextSecondary, fontSize = 9.5.sp),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                // Rewards Card (Or, Diamants, XP)
                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "RÉCOMPENSES DE RÉUSSITE",
                            style = TextStyle(color = TacticalAmber, fontSize = 9.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            RewardBadge("+$goldReward OR", Icons.Default.MonetizationOn, TacticalGold)
                            RewardBadge("+$gemsReward GEMMES", Icons.Default.Diamond, TacticalTeal)
                            RewardBadge("+$xpReward XP", Icons.Default.MilitaryTech, TacticalGreen)
                        }
                    }
                }

                // COMMENCER LA MISSION Deployment Button
                Button(
                    onClick = onStartDeployment,
                    colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("start_mission_btn")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Start", tint = Color.Black, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "COMMENCER LA MISSION",
                        style = TextStyle(
                            color = Color.Black,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun RewardBadge(text: String, icon: ImageVector, color: Color) {
    Surface(
        color = TacticalDark,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        modifier = Modifier.width(90.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(13.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text, style = TextStyle(color = color, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace))
        }
    }
}
