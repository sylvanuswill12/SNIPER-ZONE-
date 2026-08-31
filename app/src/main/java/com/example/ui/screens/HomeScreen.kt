package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.*
import com.example.ui.viewmodel.GameScreen

@Composable
fun HomeScreen(
    player: PlayerEntity?,
    weapons: List<WeaponProgressEntity>,
    onStartQuickMission: () -> Unit,
    onClaimDailyReward: () -> Unit,
    onNavigateTo: (GameScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val equippedWeaponSpec = GameContent.weaponsCatalog.find { it.id == player?.equippedWeaponId }
        ?: GameContent.weaponsCatalog.first()
    val equippedWeaponProgress = weapons.find { it.weaponId == equippedWeaponSpec.id }
    val stabilityPct = ((equippedWeaponSpec.baseStability + (equippedWeaponProgress?.stabilityLevel ?: 1) * 0.05f) * 100).toInt().coerceIn(10, 100)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BentoBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp)
    ) {
        // Bento Tile 1: Active Mission Card (Large Bento Block)
        item {
            Card(
                shape = RoundedCornerShape(32.dp),
                border = BorderStroke(1.dp, BentoBorder),
                colors = CardDefaults.cardColors(containerColor = BentoSurfaceElevated),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("active_mission_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_sniper_hero),
                        contentDescription = "Active Mission",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    // Gradient overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color(0x66141218),
                                        BentoSurfaceDark.copy(alpha = 0.95f)
                                    )
                                )
                            )
                    )

                    // Target Crosshair subtle watermark
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🎯",
                            fontSize = 64.sp,
                            modifier = Modifier.padding(bottom = 20.dp)
                        )
                    }

                    // Content overlay
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    color = BentoPrimaryContainer,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                ) {
                                    Text(
                                        text = "MISSION ACTIVE",
                                        style = TextStyle(
                                            color = BentoOnPrimaryContainer,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.5.sp
                                        ),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = "CITY SILENCE",
                                    style = TextStyle(
                                        color = BentoTextPrimary,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = (-0.5).sp
                                    )
                                )
                                Text(
                                    text = "Neutraliser les cibles prioritaires du secteur 7-G",
                                    style = TextStyle(
                                        color = BentoTextSecondary,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = 1
                                )
                            }

                            // Difficulty Indicator Bars
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Difficulté",
                                    style = TextStyle(
                                        color = BentoPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Box(modifier = Modifier.size(width = 6.dp, height = 14.dp).clip(RoundedCornerShape(3.dp)).background(BentoPrimary))
                                    Box(modifier = Modifier.size(width = 6.dp, height = 14.dp).clip(RoundedCornerShape(3.dp)).background(BentoPrimary))
                                    Box(modifier = Modifier.size(width = 6.dp, height = 14.dp).clip(RoundedCornerShape(3.dp)).background(BentoPrimary))
                                    Box(modifier = Modifier.size(width = 6.dp, height = 14.dp).clip(RoundedCornerShape(3.dp)).background(BentoBorder))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bento Tile 2 & 3: Bento Grid 2-Column Row (Sage Weapon Tile + 2 Stacked Tiles)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left Bento Tile: Sage Green Primary Rifle Card
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = BentoSage),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onNavigateTo(GameScreen.ARMORY_GUNSMITH) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "FUSIL PRINCIPAL",
                                style = TextStyle(
                                    color = BentoSageDark.copy(alpha = 0.7f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            )
                            Text(
                                text = equippedWeaponSpec.name,
                                style = TextStyle(
                                    color = BentoSageDark,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = "Niveau ${(equippedWeaponProgress?.damageLevel ?: 1) + 5}",
                                style = TextStyle(
                                    color = BentoSageDark.copy(alpha = 0.85f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }

                        // Equalizer-style visual stats bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            // Bar 1: Damage
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(BentoSageDark.copy(alpha = 0.2f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(0.75f)
                                        .align(Alignment.BottomCenter)
                                        .background(BentoSageDark)
                                )
                            }
                            // Bar 2: Stability
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(BentoSageDark.copy(alpha = 0.2f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight((stabilityPct / 100f).coerceIn(0.2f, 1f))
                                        .align(Alignment.BottomCenter)
                                        .background(BentoSageDark)
                                )
                            }
                            // Bar 3: Zoom
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(BentoSageDark.copy(alpha = 0.2f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(0.90f)
                                        .align(Alignment.BottomCenter)
                                        .background(BentoSageDark)
                                )
                            }
                        }
                    }
                }

                // Right Column: 2 Stacked Bento Cards
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Top Stacked Tile: Stability
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = BentoSurfaceElevated),
                        border = BorderStroke(1.dp, BentoBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "STABILITÉ",
                                    style = TextStyle(
                                        color = BentoTextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                )
                                Text(
                                    text = "$stabilityPct%",
                                    style = TextStyle(
                                        color = BentoTextPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(BentoBorder),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "🫁", fontSize = 16.sp)
                            }
                        }
                    }

                    // Bottom Stacked Tile: Daily Goal / Streak
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = BentoSurfaceElevated),
                        border = BorderStroke(1.dp, BentoBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clickable { onClaimDailyReward() }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "OBJECTIF DU JOUR",
                                    style = TextStyle(
                                        color = BentoTextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                )
                                Text(
                                    text = "${player?.dailyStreak ?: 1}/7",
                                    style = TextStyle(
                                        color = BentoTextPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(BentoBorder),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "🏆", fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
        }

        // Bento Deploy Button (Pill Primary Bento Action)
        item {
            Button(
                onClick = onStartQuickMission,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BentoPrimary,
                    contentColor = BentoOnPrimary
                ),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("quick_deploy_btn")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "DÉPLOYER EN ZONE",
                        style = TextStyle(
                            color = BentoOnPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "➔",
                        style = TextStyle(
                            color = BentoOnPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        // Bento Combat Dossier Tile
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BentoSurfaceElevated),
                border = BorderStroke(1.dp, BentoBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "DOSSIER DU TIREUR D'ÉLITE",
                            style = TextStyle(
                                color = BentoTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        )
                        Text(
                            text = "STATS GLOBALES",
                            style = TextStyle(
                                color = BentoPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BentoStatBlock(
                            modifier = Modifier.weight(1f),
                            title = "MISSIONS",
                            value = "${player?.totalMissionsCompleted ?: 0}",
                            subtitle = "Victoires"
                        )
                        BentoStatBlock(
                            modifier = Modifier.weight(1f),
                            title = "HEADSHOTS",
                            value = "${player?.totalHeadshots ?: 0}",
                            subtitle = "Tirs critiques"
                        )
                        BentoStatBlock(
                            modifier = Modifier.weight(1f),
                            title = "RECORD DISTANCE",
                            value = "${player?.longestShotMeters ?: 250}m",
                            subtitle = "Longue portée"
                        )
                    }
                }
            }
        }

        // Daily Login Reward Claim Bento Tile
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BentoSurfaceDark),
                border = BorderStroke(1.dp, BentoBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(BentoPrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🎁", fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Ravitaillement QG",
                                style = TextStyle(
                                    color = BentoTextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "Jour ${player?.dailyStreak ?: 1} de la semaine active",
                                style = TextStyle(
                                    color = BentoTextSecondary,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }

                    Button(
                        onClick = onClaimDailyReward,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BentoPrimary,
                            contentColor = BentoOnPrimary
                        ),
                        shape = RoundedCornerShape(100.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("claim_daily_btn")
                    ) {
                        Text(
                            text = "RÉCLAMER",
                            style = TextStyle(
                                color = BentoOnPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BentoStatBlock(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = BentoSurfaceDark,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BentoBorder.copy(alpha = 0.6f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = TextStyle(
                    color = BentoTextSecondary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Text(
                text = value,
                style = TextStyle(
                    color = BentoPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                ),
                modifier = Modifier.padding(vertical = 2.dp)
            )
            Text(
                text = subtitle,
                style = TextStyle(
                    color = BentoTextMuted,
                    fontSize = 9.sp
                )
            )
        }
    }
}

