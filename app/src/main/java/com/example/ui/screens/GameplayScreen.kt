package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameContent
import com.example.db.PlayerEntity
import com.example.db.WeaponProgressEntity
import com.example.model.*
import com.example.ui.gameplay.SniperScopeView
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun GameplayScreen(
    mission: MissionIntel,
    player: PlayerEntity?,
    weapons: List<WeaponProgressEntity>,
    skillRanks: Map<String, Int>,
    onFireShot: (hitZone: HitZone, target: TacticalTarget?, isHeadshot: Boolean, distanceMeters: Int) -> Unit,
    onScopeZoomChanged: () -> Unit,
    onHoldBreathTriggered: () -> Unit,
    onAbortMission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val equippedWeaponSpec = GameContent.weaponsCatalog.find { it.id == player?.equippedWeaponId }
        ?: GameContent.weaponsCatalog.first()
    val equippedWeaponProgress = weapons.find { it.weaponId == equippedWeaponSpec.id }

    var isPaused by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var isBriefingExpanded by remember { mutableStateOf(false) }

    // Mission timer tick
    LaunchedEffect(mission.id, isPaused) {
        while (!isPaused) {
            delay(1000)
            elapsedSeconds++
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Main Interactive Scope Canvas
        SniperScopeView(
            mission = mission,
            equippedWeapon = equippedWeaponSpec,
            weaponUpgrade = equippedWeaponProgress,
            player = player,
            skillRanks = skillRanks,
            onFireShot = onFireShot,
            onScopeZoomChanged = onScopeZoomChanged,
            onHoldBreathTriggered = onHoldBreathTriggered,
            modifier = Modifier.fillMaxSize()
        )

        // Top Tactical Control Bar (Integrated Mission Intel, Pause & Environment Status)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Pause button & Target Intel badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { isPaused = true },
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(TacticalSurfaceDark.copy(alpha = 0.88f))
                        .testTag("pause_btn")
                ) {
                    Icon(
                        Icons.Default.Pause,
                        contentDescription = "Pause",
                        tint = TacticalAmber,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.MyLocation,
                            contentDescription = "Target",
                            tint = TacticalAmber,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${mission.targetName.uppercase()} • ${mission.distanceMeters}m",
                            style = TextStyle(
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }
                }
            }

            // Center: Mission Clock & Briefing Drawer Toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Timer,
                            contentDescription = "Timer",
                            tint = TacticalTeal,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = String.format("%02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60),
                            style = TextStyle(
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }
                }

                IconButton(
                    onClick = { isBriefingExpanded = !isBriefingExpanded },
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(TacticalSurfaceDark.copy(alpha = 0.88f))
                        .testTag("briefing_intel_toggle")
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "Mission Intel",
                        tint = TacticalTeal,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Right: Wind & Weapon Status Chips
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Wind meter
                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Air,
                            contentDescription = "Wind",
                            tint = TacticalTeal,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${String.format("%.1f", mission.windSpeedMps)}m/s ${if (mission.windDirectionDeg in 45f..135f) "➔" else "⬅"}",
                            style = TextStyle(
                                color = TacticalAmber,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }
                }

                // Weapon specification tag
                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder)
                ) {
                    Text(
                        text = equippedWeaponSpec.caliber,
                        style = TextStyle(
                            color = TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Dropdown Intel Clue Overlay
        if (isBriefingExpanded) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark.copy(alpha = 0.95f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 56.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "ORDRE D'ENGAGEMENT",
                        style = TextStyle(
                            color = TacticalAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                    Text(
                        text = mission.title,
                        style = TextStyle(
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = mission.briefing,
                        style = TextStyle(
                            color = TextSecondary,
                            fontSize = 12.sp
                        ),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Text(
                        text = "INDICE VISUEL : ${mission.targetClue}",
                        style = TextStyle(
                            color = TacticalTeal,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        // Pause Menu Dialog
        if (isPaused) {
            AlertDialog(
                onDismissRequest = { isPaused = false },
                containerColor = TacticalSurfaceDark,
                title = {
                    Text(
                        text = "MISSION EN PAUSE",
                        style = TextStyle(
                            color = TacticalAmber,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                },
                text = {
                    Column {
                        Text(
                            text = "Opération : ${mission.title}",
                            style = TextStyle(color = TextPrimary, fontSize = 14.sp)
                        )
                        Text(
                            text = "Cible : ${mission.targetName}",
                            style = TextStyle(color = TextSecondary, fontSize = 12.sp)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { isPaused = false },
                        colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber)
                    ) {
                        Text("REPRENDRE LA VISÉE", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = onAbortMission) {
                        Text("ABANDONNER (RETOUR QG)", color = TacticalRed)
                    }
                }
            )
        }
    }
}
