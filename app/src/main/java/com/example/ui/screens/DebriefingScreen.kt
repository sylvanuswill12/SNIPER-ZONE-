package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MissionResult
import com.example.ui.theme.*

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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TacticalDark)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Banner
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 12.dp)
            ) {
                Surface(
                    color = if (isVictory) TacticalAmber else TacticalRed,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (isVictory) "RAPPORT DE MISSION : VICTOIRE" else "RAPPORT DE MISSION : ÉCHEC",
                        style = TextStyle(
                            color = Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isVictory) "CIBLE ÉLIMINÉE !" else "ÉCHEC DE L'OPÉRATION",
                    style = TextStyle(
                        color = if (isVictory) TextPrimary else TacticalRed,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                )

                if (!isVictory && result.failReason != null) {
                    Text(
                        text = result.failReason,
                        style = TextStyle(
                            color = TacticalRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                // Stars Rating
                if (isVictory) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (s in 1..3) {
                            val earned = s <= result.starsEarned
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(if (earned) TacticalAmberDark.copy(alpha = 0.3f) else TacticalSurfaceDark)
                                    .border(1.5.dp, if (earned) TacticalAmber else TacticalBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = "Star",
                                    tint = if (earned) TacticalAmber else TextMuted,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Tactical Score & Stats Breakdown Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ANALYSE BALISTIQUE",
                        style = TextStyle(
                            color = TacticalAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    StatRow("Score Tactique Total", "${result.totalScore} pts", TacticalAmber)
                    StatRow("Précision du Tir", "${result.accuracyPercent}%", TacticalTeal)
                    StatRow("Tirs à la Tête (Headshots)", "${result.headshotsCount}", TacticalRed)
                    StatRow("Temps d'Exécution", "${result.completionTimeSec}s", TextPrimary)

                    Divider(
                        color = TacticalBorder,
                        thickness = 1.dp,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )

                    // Rewards Display
                    Text(
                        text = "BUTIN & PROGRESSION",
                        style = TextStyle(
                            color = TacticalTeal,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        RewardPill("+${result.goldEarned * multiplier} OR", Icons.Default.MonetizationOn, TacticalAmber)
                        RewardPill("+${result.gemsEarned * multiplier} GEMMES", Icons.Default.Diamond, TacticalTeal)
                        RewardPill("+${result.xpEarned * multiplier} XP", Icons.Default.MilitaryTech, TacticalGreen)
                    }
                }
            }

            // Actions & Doubler Reward Call to Action
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Rewarded Video 2x Boost Button (GDD Hybrid monetization)
                if (isVictory && !isDoubleClaimed) {
                    Button(
                        onClick = onClaimDoubleReward,
                        colors = ButtonDefaults.buttonColors(containerColor = TacticalGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("double_reward_ad_btn")
                    ) {
                        Icon(
                            Icons.Default.SmartDisplay,
                            contentDescription = "Ad",
                            tint = Color.Black,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "DOUBLER LE BUTIN (VIDÉO 2X)",
                            style = TextStyle(
                                color = Color.Black,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }
                }

                // Next Mission / Retry
                Button(
                    onClick = onNextMission,
                    colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("next_mission_btn")
                ) {
                    Text(
                        text = if (isVictory) "MISSION SUIVANTE" else "RÉESSAYER LE TIR",
                        style = TextStyle(
                            color = Color.Black,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }

                // Return to Headquarters button
                OutlinedButton(
                    onClick = onReturnToHq,
                    border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("return_hq_btn")
                ) {
                    Text(
                        text = "RETOUR AU QG",
                        style = TextStyle(
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = TextStyle(color = TextSecondary, fontSize = 13.sp)
        )
        Text(
            text = value,
            style = TextStyle(
                color = valueColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        )
    }
}

@Composable
private fun RewardPill(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Surface(
        color = TacticalSurfaceElevated,
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        modifier = Modifier.width(100.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                style = TextStyle(
                    color = color,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            )
        }
    }
}
