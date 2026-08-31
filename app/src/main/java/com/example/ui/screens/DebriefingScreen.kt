package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.example.model.MissionResult
import com.example.ui.theme.*

/**
 * Military FPS Mission Results & Debriefing Screen (Écran de Résultat).
 * Features:
 * - Mission Status: RÉUSSIE (Victory) or ÉCHEC (Defeat).
 * - Overall Performance Rank (Rang S / A / B) and Stars earned.
 * - Complete Tactical Breakdown: Score Total, Précision %, Tirs à la tête, Temps d'exécution.
 * - Rewards earned: Or, Diamants, XP.
 * - Action buttons: REJOUER (Retry), MISSION SUIVANTE (Next Mission), and RETOUR AU QG.
 */
@Composable
fun DebriefingScreen(
    result: MissionResult?,
    isDoubleClaimed: Boolean,
    onClaimDoubleReward: () -> Unit,
    onNextMission: () -> Unit,
    onReturnToHq: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (result == null) return

    val isVictory = result.isVictory
    val multiplier = if (isDoubleClaimed) 2 else 1

    val militaryRank = when {
        !isVictory -> "RANG F"
        result.starsEarned >= 3 && result.accuracyPercent >= 90 -> "RANG S+"
        result.starsEarned >= 3 -> "RANG S"
        result.starsEarned == 2 -> "RANG A"
        else -> "RANG B"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TacticalDark)
    ) {
        // High Quality Result Warzone Background
        Image(
            painter = painterResource(id = R.drawable.img_combat_theater),
            contentDescription = "Mission Outcome",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Dark Gradient Vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFA090D14),
                            Color(0xEE090D14),
                            Color(0xCC090D14),
                            Color(0xFA090D14)
                        )
                    )
                )
        )

        // Landscape 2-Column Layout
        Row(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // LEFT COLUMN: Status Header, Stars & Grade Badge, Rewards
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Status Tag & Outcome
                Column {
                    Surface(
                        color = if (isVictory) TacticalAmber else TacticalRed,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = if (isVictory) "RAPPORT OPÉRATIONNEL : MISSION RÉUSSIE" else "RAPPORT OPÉRATIONNEL : MISSION ÉCHOUÉE",
                            style = TextStyle(
                                color = Color.Black,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isVictory) "VICTOIRE TACTIQUE" else "ÉCHEC DE L'ENGAGEMENT",
                        style = TextStyle(
                            color = if (isVictory) TextPrimary else TacticalRed,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }

                // Rank Badge & Stars
                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (isVictory) TacticalAmber else TacticalRed),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ÉVALUATION DU COMMANDEMENT",
                                style = TextStyle(color = TextSecondary, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            )
                            Text(
                                text = militaryRank,
                                style = TextStyle(
                                    color = if (isVictory) TacticalAmber else TacticalRed,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                        }

                        // Stars Rating
                        if (isVictory) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                for (s in 1..3) {
                                    val earned = s <= result.starsEarned
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(if (earned) TacticalAmberDark.copy(alpha = 0.4f) else TacticalDark)
                                            .border(1.dp, if (earned) TacticalAmber else TacticalBorder, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Star,
                                            contentDescription = "Star",
                                            tint = if (earned) TacticalAmber else TextMuted,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Rewards Earned Summary
                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "BUTIN & RÉCOMPENSES GAGNÉES",
                            style = TextStyle(color = TacticalTeal, fontSize = 8.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            DebriefRewardPill("+${result.goldEarned * multiplier} OR", Icons.Default.MonetizationOn, TacticalGold)
                            DebriefRewardPill("+${result.gemsEarned * multiplier} GEMMES", Icons.Default.Diamond, TacticalTeal)
                            DebriefRewardPill("+${result.xpEarned * multiplier} XP", Icons.Default.MilitaryTech, TacticalGreen)
                        }
                    }
                }
            }

            // RIGHT COLUMN: Detailed Stats Breakdown & Action Buttons (REJOUER, SUIVANTE, RETOUR QG)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Ballistic Stats Breakdown Card
                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "STATISTIQUES BALISTIQUES DU COMBAT",
                            style = TextStyle(color = TacticalAmber, fontSize = 9.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        DebriefStatRow("Score Tactique Total", "%,d pts".format(result.totalScore), TacticalAmber)
                        DebriefStatRow("Précision des Tirs", "${result.accuracyPercent}%", TacticalTeal)
                        DebriefStatRow("Tirs Mortels (Headshots)", "${result.headshotsCount}", TacticalRed)
                        DebriefStatRow("Temps Utilisé", "${result.completionTimeSec} secondes", TextPrimary)
                    }
                }

                // Action Buttons: REJOUER, MISSION SUIVANTE, RETOUR QG
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Claim 2X Reward Ad button
                    if (isVictory && !isDoubleClaimed) {
                        Button(
                            onClick = onClaimDoubleReward,
                            colors = ButtonDefaults.buttonColors(containerColor = TacticalGreen, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().height(36.dp).testTag("double_reward_btn")
                        ) {
                            Icon(Icons.Default.SmartDisplay, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("DOUBLER LE BUTIN (VIDÉO 2X)", fontSize = 10.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // REJOUER (Retry)
                        OutlinedButton(
                            onClick = { onNextMission() },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TacticalAmber),
                            border = BorderStroke(1.dp, TacticalAmber),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).height(44.dp).testTag("debrief_replay_btn")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Replay", tint = TacticalAmber, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("REJOUER", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        }

                        // MISSION SUIVANTE
                        Button(
                            onClick = onNextMission,
                            colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1.2f).height(44.dp).testTag("debrief_next_mission_btn")
                        ) {
                            Icon(Icons.Default.ArrowForward, contentDescription = "Next", tint = Color.Black, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("MISSION SUIVANTE", fontSize = 11.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                        }
                    }

                    // RETOUR AU QG Button
                    OutlinedButton(
                        onClick = onReturnToHq,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                        border = BorderStroke(1.dp, TacticalBorder),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(36.dp).testTag("debrief_hq_btn")
                    ) {
                        Text("RETOUR AU QG", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}

@Composable
private fun DebriefStatRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 1.5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = TextStyle(color = TextSecondary, fontSize = 11.sp))
        Text(
            text = value,
            style = TextStyle(color = valueColor, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        )
    }
}

@Composable
private fun DebriefRewardPill(text: String, icon: ImageVector, color: Color) {
    Surface(
        color = TacticalDark,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        modifier = Modifier.width(86.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(3.dp))
            Text(text, style = TextStyle(color = color, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace))
        }
    }
}
