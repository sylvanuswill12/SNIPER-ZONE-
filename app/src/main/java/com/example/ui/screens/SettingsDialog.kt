package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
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
import com.example.db.PlayerEntity
import com.example.ui.theme.*

@Composable
fun SettingsDialog(
    player: PlayerEntity?,
    onDismiss: () -> Unit,
    onSaveSettings: (sound: Boolean, haptics: Boolean, sensitivity: Float, invertedY: Boolean) -> Unit,
    onSyncCloud: () -> Unit = {},
    onSwitchOperator: () -> Unit = {},
    onReplayLaunchIntro: () -> Unit = {},
    onReplayCharacterIntro: () -> Unit = {},
    onReplayChapterPrologue: (Int) -> Unit = {}
) {
    var soundEnabled by remember { mutableStateOf(player?.soundEnabled ?: true) }
    var hapticsEnabled by remember { mutableStateOf(player?.hapticsEnabled ?: true) }
    var sensitivity by remember { mutableFloatStateOf(player?.aimSensitivity ?: 1.0f) }
    var invertedY by remember { mutableStateOf(player?.invertedY ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TacticalSurfaceDark,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Tune,
                    contentDescription = "Settings",
                    tint = TacticalAmber,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "PARAMÈTRES TACTIQUES & CLOUD",
                    style = TextStyle(
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Operator Cloud Profile Card
                Surface(
                    color = TacticalDark,
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "OPÉRATEUR : ${player?.callsign ?: "Spectre-01"}",
                                    style = TextStyle(color = TacticalAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                )
                                Text(
                                    text = "${player?.specialUnit ?: "USMC Scout Sniper"} • Rang ${player?.level ?: 1}",
                                    style = TextStyle(color = TextSecondary, fontSize = 10.sp)
                                )
                            }
                            Surface(
                                color = TacticalTeal.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(4.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, TacticalTeal)
                            ) {
                                Text(
                                    text = "CLOUD ACTIF",
                                    style = TextStyle(color = TacticalTeal, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onSyncCloud()
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1f).height(34.dp)
                            ) {
                                Icon(Icons.Default.CloudSync, contentDescription = "Sync", tint = TacticalTeal, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("SYNCHRO CLOUD", fontSize = 10.sp, color = TacticalTeal, fontFamily = FontFamily.Monospace)
                            }
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onSwitchOperator()
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1f).height(34.dp)
                            ) {
                                Icon(Icons.Default.Logout, contentDescription = "Logout", tint = TacticalAmber, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("CHANGER COMPTE", fontSize = 10.sp, color = TacticalAmber, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Cinematic Archives & Scene Replay Section
                Text(
                    text = "ARCHIVES CINÉMATIQUES & DOSSIERS",
                    style = TextStyle(color = TacticalAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onReplayLaunchIntro()
                        },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1f).height(32.dp)
                    ) {
                        Icon(Icons.Default.Tv, contentDescription = "Recon", tint = TacticalTeal, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("INTRO SAT", fontSize = 9.sp, color = TacticalTeal, fontFamily = FontFamily.Monospace)
                    }
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onReplayCharacterIntro()
                        },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1f).height(32.dp)
                    ) {
                        Icon(Icons.Default.Person, contentDescription = "Dossier", tint = TacticalAmber, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("DOSSIER OP", fontSize = 9.sp, color = TacticalAmber, fontFamily = FontFamily.Monospace)
                    }
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onReplayChapterPrologue(1)
                        },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1f).height(32.dp)
                    ) {
                        Icon(Icons.Default.Movie, contentDescription = "Chapter", tint = TextPrimary, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("PROLOGUE", fontSize = 9.sp, color = TextPrimary, fontFamily = FontFamily.Monospace)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Sound Effects Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Effets Sonores & Tirs", style = TextStyle(color = TextPrimary, fontSize = 13.sp))
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = { soundEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = TacticalAmber,
                            uncheckedThumbColor = TextMuted,
                            uncheckedTrackColor = TacticalSurfaceElevated
                        ),
                        modifier = Modifier.testTag("toggle_sound")
                    )
                }

                // Haptics Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Vibrations & Recul Haptique", style = TextStyle(color = TextPrimary, fontSize = 13.sp))
                    Switch(
                        checked = hapticsEnabled,
                        onCheckedChange = { hapticsEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = TacticalAmber,
                            uncheckedThumbColor = TextMuted,
                            uncheckedTrackColor = TacticalSurfaceElevated
                        ),
                        modifier = Modifier.testTag("toggle_haptics")
                    )
                }

                // Invert Y Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Inverser l'Axe Y (Visée)", style = TextStyle(color = TextPrimary, fontSize = 13.sp))
                    Switch(
                        checked = invertedY,
                        onCheckedChange = { invertedY = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = TacticalAmber,
                            uncheckedThumbColor = TextMuted,
                            uncheckedTrackColor = TacticalSurfaceElevated
                        ),
                        modifier = Modifier.testTag("toggle_invert_y")
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Sensitivity Slider
                Text(
                    text = "Sensibilité de la Visée : ${String.format("%.1f", sensitivity)}x",
                    style = TextStyle(color = TextSecondary, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                )
                Slider(
                    value = sensitivity,
                    onValueChange = { sensitivity = it },
                    valueRange = 0.5f..2.5f,
                    steps = 8,
                    colors = SliderDefaults.colors(
                        thumbColor = TacticalAmber,
                        activeTrackColor = TacticalAmber,
                        inactiveTrackColor = TacticalSurfaceElevated
                    ),
                    modifier = Modifier.testTag("slider_sensitivity")
                )

                Divider(
                    color = TacticalBorder,
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 6.dp)
                )

                // GDD Credits
                Surface(
                    color = TacticalSurfaceElevated,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "SNIPER ZONE : ELITE OPS",
                            style = TextStyle(
                                color = TacticalAmber,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                        Text(
                            text = "Auteur GDD : Atchou Yao Sylvain",
                            style = TextStyle(color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        )
                        Text(
                            text = "Moteur Balistique Tactique v1.0 • Base de Données Cloud & Room Persistence",
                            style = TextStyle(color = TextMuted, fontSize = 9.sp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveSettings(soundEnabled, hapticsEnabled, sensitivity, invertedY)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber),
                modifier = Modifier.testTag("save_settings_btn")
            ) {
                Text("ENREGISTRER", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ANNULER", color = TextSecondary)
            }
        }
    )
}
