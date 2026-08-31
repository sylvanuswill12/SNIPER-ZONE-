package com.example.ui.screens

import androidx.compose.animation.core.*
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import com.example.ui.theme.*
import com.example.ui.viewmodel.GameScreen

/**
 * Modern Military FPS Main Headquarters Screen (QG Principal).
 * Responsive portrait & landscape layout with high touch sensitivity.
 */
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

    // Pulsing animation for the prominent JOUER button
    val infiniteTrans = rememberInfiniteTransition(label = "play_pulse")
    val pulseGlow by infiniteTrans.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TacticalDark)
    ) {
        // Realistic Warzone / Military Base Background
        Image(
            painter = painterResource(id = R.drawable.img_sniper_hero),
            contentDescription = "Military Base Warzone",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Dark Vignette & Tactical Grid Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xCC090D14),
                            Color(0xEE090D14),
                            Color(0xFA090D14)
                        )
                    )
                )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. HERO CARD: Quick Mission Deployment ("JOUER")
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark.copy(alpha = 0.95f)),
                    border = BorderStroke(2.dp, TacticalAmber.copy(alpha = pulseGlow * 0.8f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(12.dp, RoundedCornerShape(18.dp), spotColor = TacticalAmber)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Background image banner
                        Image(
                            painter = painterResource(id = R.drawable.img_combat_theater),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color(0x99000000), TacticalSurfaceDark)
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = TacticalAmber,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "OPÉRATION EN COURS",
                                        style = TextStyle(
                                            color = Color.Black,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Monospace,
                                            letterSpacing = 1.sp
                                        ),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }

                                Surface(
                                    color = TacticalDark.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(100.dp),
                                    border = BorderStroke(1.dp, TacticalTeal)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(TacticalTeal)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "CHAPITRE 1 : SABLE ROUGE",
                                            style = TextStyle(
                                                color = TacticalTeal,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Text(
                                text = "OPÉRATION SILENCE RADIO",
                                style = TextStyle(
                                    color = TextPrimary,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp
                                )
                            )
                            Text(
                                text = "Éliminer le guetteur ennemi • Portée: 320m • Récompense: 500 🪙",
                                style = TextStyle(
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Large JOUER Button
                            Button(
                                onClick = onStartQuickMission,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = TacticalAmber,
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("main_play_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Default.PlayArrow,
                                        contentDescription = "Play",
                                        tint = Color.Black,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "DÉPLOYER SUR LE TERRAIN (JOUER)",
                                        style = TextStyle(
                                            color = Color.Black,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Monospace,
                                            letterSpacing = 1.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. EQUIPPED WEAPON & GUNSMITH CARD
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark.copy(alpha = 0.9f)),
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateTo(GameScreen.ARMORY_GUNSMITH) }
                        .testTag("home_weapon_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(TacticalSurfaceElevated)
                                    .border(1.dp, TacticalBorder, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(
                                        id = if (equippedWeaponSpec.imageRes != 0) equippedWeaponSpec.imageRes else R.drawable.img_rifle_m40a5
                                    ),
                                    contentDescription = equippedWeaponSpec.name,
                                    modifier = Modifier.fillMaxSize(0.85f),
                                    contentScale = ContentScale.Fit
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Surface(
                                    color = TacticalTeal.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "ARME ÉQUIPÉE",
                                        style = TextStyle(
                                            color = TacticalTeal,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        ),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = equippedWeaponSpec.name.uppercase(),
                                    style = TextStyle(
                                        color = TextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace
                                    )
                                )
                                Text(
                                    text = "${equippedWeaponSpec.caliber} • Dégâts: ${equippedWeaponSpec.baseDamage} • Amél. Dégâts: Niv. ${equippedWeaponProgress?.damageLevel ?: 1}",
                                    style = TextStyle(
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }

                        Button(
                            onClick = { onNavigateTo(GameScreen.ARMORY_GUNSMITH) },
                            colors = ButtonDefaults.buttonColors(containerColor = TacticalSurfaceHighlight),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "ARMURERIE",
                                style = TextStyle(
                                    color = TacticalAmber,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                        }
                    }
                }
            }

            // 3. TACTICAL GRID: Quick Navigation Cards (Missions, Armes, Aptitudes, Défis, Marché Noir)
            item {
                Text(
                    text = "POSTES DE COMMANDEMENT",
                    style = TextStyle(
                        color = TacticalAmber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    ),
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TacticalDashboardCard(
                        title = "MISSIONS",
                        subtitle = "60 Objectifs",
                        icon = Icons.Default.Explore,
                        accentColor = TacticalAmber,
                        testTag = "home_btn_missions",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTo(GameScreen.MISSION_MAP) }
                    )

                    TacticalDashboardCard(
                        title = "ARMES",
                        subtitle = "Gunsmith 3D",
                        icon = Icons.Default.Hardware,
                        accentColor = TacticalTeal,
                        testTag = "home_btn_armory",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTo(GameScreen.ARMORY_GUNSMITH) }
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TacticalDashboardCard(
                        title = "APTITUDES",
                        subtitle = "Arbre de Talents",
                        icon = Icons.Default.MilitaryTech,
                        accentColor = TacticalOliveLight,
                        testTag = "home_btn_skills",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTo(GameScreen.SKILL_TREE) }
                    )

                    TacticalDashboardCard(
                        title = "DÉFIS & PASS",
                        subtitle = "Contrats Quotidiens",
                        icon = Icons.Default.Assignment,
                        accentColor = TacticalGold,
                        testTag = "home_btn_operations",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTo(GameScreen.OPERATIONS_DAILY) }
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TacticalDashboardCard(
                        title = "MARCHÉ NOIR",
                        subtitle = "Caisses & Offres",
                        icon = Icons.Default.ShoppingCart,
                        accentColor = TacticalAmberLight,
                        testTag = "home_btn_store",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTo(GameScreen.BLACK_MARKET_STORE) }
                    )

                    TacticalDashboardCard(
                        title = "DOSSIER",
                        subtitle = "Profil Tireur",
                        icon = Icons.Default.Person,
                        accentColor = Color(0xFF81D4FA),
                        testTag = "home_btn_dossier",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTo(GameScreen.CHARACTER_INTRO_CINEMATIC) }
                    )
                }
            }

            // 4. DAILY REWARD BANNER
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = TacticalSurfaceElevated),
                    border = BorderStroke(1.dp, TacticalAmber.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(TacticalAmberDark),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.CardGiftcard,
                                    contentDescription = "Daily Reward",
                                    tint = TacticalAmber,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "RAVITAILLEMENT DU JOUR",
                                    style = TextStyle(
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                )
                                Text(
                                    text = "Récompense disponible : +1,000 🪙 & +25 💎",
                                    style = TextStyle(color = TextSecondary, fontSize = 11.sp)
                                )
                            }
                        }

                        Button(
                            onClick = onClaimDailyReward,
                            colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("daily_reward_button")
                        ) {
                            Text(
                                text = "RÉCLAMER",
                                style = TextStyle(
                                    color = Color.Black,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TacticalDashboardCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark.copy(alpha = 0.92f)),
        border = BorderStroke(1.dp, TacticalBorder),
        modifier = modifier
            .height(84.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.18f))
                    .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    style = TextStyle(
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.5.sp
                    )
                )
                Text(
                    text = subtitle,
                    style = TextStyle(
                        color = TextSecondary,
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}
