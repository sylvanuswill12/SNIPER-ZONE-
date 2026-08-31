package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.db.PlayerEntity
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * Character Introductory Animation & Dossier Sequence.
 * Displays classified military records, biometric telemetry, weapon loadout scan,
 * and character pedigree before dispatching into active duty.
 */
@Composable
fun CharacterIntroScreen(
    player: PlayerEntity?,
    onFinishCharacterIntro: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animTimeline = remember { Animatable(0f) }
    var displayedDossierText by remember { mutableStateOf("") }

    val callsign = player?.callsign?.ifBlank { "SPECTRE-01" } ?: "SPECTRE-01"
    val unit = player?.specialUnit?.ifBlank { "USMC SCOUT SNIPER RECON" } ?: "USMC SCOUT SNIPER RECON"

    val fullDossier = "DOSSIER CONFIDENTIEL // OPÉRATEUR $callsign // UNITÉ D'ÉLITE : $unit // STATUT : ACTIF CLASSIFIÉ // SPÉCIALITÉ : BALISTIQUE SUB-MOA & EXÉCUTION FURTIVE À LONGUE PORTÉE."

    LaunchedEffect(Unit) {
        for (i in 1..fullDossier.length) {
            displayedDossierText = fullDossier.substring(0, i)
            delay(24)
        }
    }

    LaunchedEffect(Unit) {
        animTimeline.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 7500, easing = LinearEasing)
        )
    }

    val infiniteTrans = rememberInfiniteTransition(label = "char_hud")
    val scanLineY by infiniteTrans.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(2200, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "scanline"
    )
    val heartPulse by infiniteTrans.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(animation = tween(650, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Reverse),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF03060B))
    ) {
        // Background Tactical Visual
        Image(
            painter = painterResource(id = R.drawable.img_operator_dossier),
            contentDescription = "Character Visual",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Gradient & Vignette Overlays
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xEE03060B),
                            Color(0x8803060B),
                            Color(0xEE03060B)
                        )
                    )
                )
        )

        // Holographic Reticle & Biometric Scan Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Animated scan line
            val yScan = scanLineY * h
            drawLine(
                color = TacticalTeal.copy(alpha = 0.45f),
                start = Offset(0f, yScan),
                end = Offset(w, yScan),
                strokeWidth = 2.dp.toPx()
            )

            // Biometric Crosshair corners
            val cornerLen = 28.dp.toPx()
            val pad = 24.dp.toPx()

            // Top-Left
            drawLine(TacticalAmber, Offset(pad, pad), Offset(pad + cornerLen, pad), 2.dp.toPx())
            drawLine(TacticalAmber, Offset(pad, pad), Offset(pad, pad + cornerLen), 2.dp.toPx())

            // Top-Right
            drawLine(TacticalAmber, Offset(w - pad, pad), Offset(w - pad - cornerLen, pad), 2.dp.toPx())
            drawLine(TacticalAmber, Offset(w - pad, pad), Offset(w - pad, pad + cornerLen), 2.dp.toPx())

            // Bottom-Left
            drawLine(TacticalAmber, Offset(pad, h - pad), Offset(pad + cornerLen, h - pad), 2.dp.toPx())
            drawLine(TacticalAmber, Offset(pad, h - pad), Offset(pad, h - pad - cornerLen), 2.dp.toPx())

            // Bottom-Right
            drawLine(TacticalAmber, Offset(w - pad, h - pad), Offset(w - pad - cornerLen, h - pad), 2.dp.toPx())
            drawLine(TacticalAmber, Offset(w - pad, h - pad), Offset(w - pad, h - pad - cornerLen), 2.dp.toPx())
        }

        // Top Header: Classification & Skip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(TacticalRed)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ACCRÉDITATION DÉFENSE // NIVEAU 5",
                        style = TextStyle(
                            color = TacticalRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                    )
                }
                Text(
                    text = "PRÉSENTATION DE L'OPÉRATEUR",
                    style = TextStyle(
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black
                    )
                )
            }

            Button(
                onClick = onFinishCharacterIntro,
                colors = ButtonDefaults.buttonColors(containerColor = TacticalSurfaceDark.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, TacticalBorder),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("skip_char_intro_btn")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "PASSER",
                        style = TextStyle(color = TacticalAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.FastForward, contentDescription = "Skip", tint = TacticalAmber, modifier = Modifier.size(16.dp))
                }
            }
        }

        // Middle Content Area
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .padding(top = 80.dp, bottom = 90.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Operator Profile & Biometric Card
            Card(
                colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark.copy(alpha = 0.90f)),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, TacticalTeal.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(TacticalSurfaceElevated)
                                    .border(2.dp, TacticalTeal, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Security,
                                    contentDescription = "Operator",
                                    tint = TacticalTeal,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = callsign,
                                    style = TextStyle(
                                        color = TextPrimary,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace
                                    )
                                )
                                Text(
                                    text = "RANG ${player?.level ?: 1} • ${player?.rankTitle ?: "Scout Marksman"}",
                                    style = TextStyle(
                                        color = TacticalAmber,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        // Heartbeat Pulse Rate Telemetry
                        Surface(
                            color = TacticalDark,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, TacticalBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Favorite,
                                    contentDescription = "Heartbeat",
                                    tint = TacticalRed,
                                    modifier = Modifier.size(16.dp * heartPulse)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = "48 BPM",
                                        style = TextStyle(
                                            color = TacticalTeal,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    )
                                    Text(
                                        text = "STABILISÉ",
                                        style = TextStyle(color = TextSecondary, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Teletype Dossier Record
                    Surface(
                        color = Color(0xFF040810),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, TacticalBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = displayedDossierText,
                            style = TextStyle(
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 16.sp
                            ),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            // Tactical Attributes & Specialty Stats
            Card(
                colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark.copy(alpha = 0.90f)),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, TacticalBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "ÉVALUATION DES COMPÉTENCES TACTIQUES",
                        style = TextStyle(
                            color = TacticalAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )

                    StatProgressRow(label = "Précision Chirurgicale", value = 0.94f, displayVal = "94%")
                    StatProgressRow(label = "Stabilité du Réticule", value = 0.88f, displayVal = "88%")
                    StatProgressRow(label = "Compensation du Vent", value = 0.85f, displayVal = "85%")
                    StatProgressRow(label = "Acquisition Rapide", value = 0.92f, displayVal = "92%")
                }
            }
        }

        // Bottom Dispatch Action Bar
        Surface(
            color = TacticalSurfaceDark.copy(alpha = 0.95f),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            border = BorderStroke(1.dp, TacticalBorder),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onFinishCharacterIntro,
                    colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("confirm_operator_btn")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Confirm", tint = Color.Black, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CONFIRMER L'OPÉRATEUR & DÉPLOYER",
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
}

@Composable
private fun StatProgressRow(
    label: String,
    value: Float,
    displayVal: String
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = TextStyle(color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = displayVal,
                style = TextStyle(color = TacticalTeal, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        LinearProgressIndicator(
            progress = { value },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = TacticalTeal,
            trackColor = TacticalDark
        )
    }
}
