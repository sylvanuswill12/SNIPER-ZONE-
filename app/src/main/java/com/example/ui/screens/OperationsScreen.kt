package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.db.PlayerEntity
import com.example.ui.theme.*

@Composable
fun OperationsScreen(
    player: PlayerEntity?,
    onClaimContract: (gold: Int, gems: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(TacticalDark)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        // Daily Ops Header
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = TacticalAmber,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "BLACK OPS & CONTRATS",
                                style = TextStyle(
                                    color = Color.Black,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "RÉINITIALISATION DANS 14H",
                            style = TextStyle(
                                color = TacticalTeal,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "CONTRATS D'ÉLITE DU JOUR",
                        style = TextStyle(
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                    )
                    Text(
                        text = "Remplissez des défis tactiques pour amasser de l'or, des gemmes et monter au classement mondial.",
                        style = TextStyle(color = TextSecondary, fontSize = 12.sp)
                    )
                }
            }
        }

        // Daily Contract 1: Headshot Master
        item {
            ContractCard(
                title = "Maître du Tir à la Tête",
                description = "Réaliser 5 Headshots mortels en mission",
                currentProgress = (player?.totalHeadshots ?: 0).coerceAtMost(5),
                maxProgress = 5,
                rewardGold = 2500,
                rewardGems = 10,
                onClaim = { onClaimContract(2500, 10) },
                tag = "contract_headshots"
            )
        }

        // Daily Contract 2: Long Range Precision
        item {
            ContractCard(
                title = "Tir Longue Distance",
                description = "Neutraliser une cible à plus de 400 mètres",
                currentProgress = if ((player?.longestShotMeters ?: 0) >= 400) 1 else 0,
                maxProgress = 1,
                rewardGold = 3500,
                rewardGems = 15,
                onClaim = { onClaimContract(3500, 15) },
                tag = "contract_long_range"
            )
        }

        // Daily Contract 3: Campaign Veteran
        item {
            ContractCard(
                title = "Nettoyeur de Zone",
                description = "Compléter 3 missions de campagne avec 3 étoiles",
                currentProgress = (player?.totalMissionsCompleted ?: 0).coerceAtMost(3),
                maxProgress = 3,
                rewardGold = 4000,
                rewardGems = 20,
                onClaim = { onClaimContract(4000, 20) },
                tag = "contract_campaign"
            )
        }

        // Leaderboard Ghost PvP Preview
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Leaderboard, contentDescription = "PVP", tint = TacticalAmber, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "CLASSEMENT TACTIQUE MONDIAL",
                                style = TextStyle(
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                        }
                        Surface(color = TacticalTealDark.copy(alpha = 0.3f), shape = RoundedCornerShape(4.dp)) {
                            Text(
                                text = "LIGUE DIAMANT",
                                style = TextStyle(color = TacticalTeal, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LeaderboardRow(1, "Spectre_Delta_99", "148,200 pts", "Légende")
                    LeaderboardRow(2, "Viper_One_Actual", "132,500 pts", "Maître Sniper")
                    LeaderboardRow(3, "Ghost_Raven_Fr", "119,800 pts", "Opérateur")
                    LeaderboardRow(4, "Vous (${player?.rankTitle ?: "Recrue"})", "${(player?.totalMissionsCompleted ?: 0) * 3500 + (player?.totalHeadshots ?: 0) * 1500} pts", "Actif", isPlayer = true)
                }
            }
        }
    }
}

@Composable
private fun ContractCard(
    title: String,
    description: String,
    currentProgress: Int,
    maxProgress: Int,
    rewardGold: Int,
    rewardGems: Int,
    onClaim: () -> Unit,
    tag: String
) {
    val isCompleted = currentProgress >= maxProgress

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isCompleted) TacticalAmber.copy(alpha = 0.6f) else TacticalBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = TextStyle(color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = description,
                        style = TextStyle(color = TextSecondary, fontSize = 12.sp)
                    )
                }

                Button(
                    onClick = onClaim,
                    enabled = isCompleted,
                    colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag(tag)
                ) {
                    Text(
                        text = if (isCompleted) "RÉCLAMER" else "$currentProgress / $maxProgress",
                        style = TextStyle(
                            color = if (isCompleted) Color.Black else TextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Rewards line
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "RÉCOMPENSE : ",
                    style = TextStyle(color = TextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                )
                Text(
                    text = "+$rewardGold OR",
                    style = TextStyle(color = TacticalAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "+$rewardGems GEMMES",
                    style = TextStyle(color = TacticalTeal, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                )
            }
        }
    }
}

@Composable
private fun LeaderboardRow(rank: Int, name: String, score: String, rankTitle: String, isPlayer: Boolean = false) {
    Surface(
        color = if (isPlayer) TacticalAmberDark.copy(alpha = 0.2f) else TacticalSurfaceElevated,
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isPlayer) TacticalAmber else TacticalBorder),
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "#$rank",
                    style = TextStyle(
                        color = if (rank == 1) TacticalAmber else TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    ),
                    modifier = Modifier.width(28.dp)
                )
                Column {
                    Text(
                        text = name,
                        style = TextStyle(
                            color = if (isPlayer) TacticalAmber else TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = rankTitle,
                        style = TextStyle(color = TextMuted, fontSize = 10.sp)
                    )
                }
            }

            Text(
                text = score,
                style = TextStyle(
                    color = TacticalTeal,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            )
        }
    }
}
