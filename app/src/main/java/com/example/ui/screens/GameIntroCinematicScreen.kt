package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * High-Octane Opening Cinematic Sequence on Game Startup.
 * Features:
 * - Orbital military satellite telemetry & grid scan
 * - Thermal FLIR scope tracking & lock-on target
 * - HQ military dispatch typewriter teletype
 * - Dramatic 21:9 letterbox presentation with cinematic title reveal
 */
@Composable
fun GameIntroCinematicScreen(
    onFinishIntro: () -> Unit,
    modifier: Modifier = Modifier
) {
    val introProgress = remember { Animatable(0f) }
    var displayedTeletype by remember { mutableStateOf("") }

    val fullTeletypeText = "QG SÉCURITÉ DÉFENSE // PROTOCOLE FANTÔME-7 ACTIVÉ // CONNEXION AU RÉSEAU CLOUD MILITAIRE // VÉRIFICATION DES ACCRÉDITATIONS D'ÉLITE..."

    LaunchedEffect(Unit) {
        for (i in 1..fullTeletypeText.length) {
            displayedTeletype = fullTeletypeText.substring(0, i)
            delay(32)
        }
    }

    LaunchedEffect(Unit) {
        introProgress.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 6800, easing = LinearEasing)
        )
        onFinishIntro()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "intro_anim")
    val radarPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(1400, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "radar_pulse"
    )
    val telemetryGridOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(animation = tween(2000, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "grid_offset"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF020408))
    ) {
        // Satellite Tactical Background Artwork with Dark Alpha Overlay
        Image(
            painter = painterResource(id = R.drawable.img_tactical_satellite),
            contentDescription = "Tactical Satellite Recon",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Vignette & Dark Cinematic Shading
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0x22000000),
                            Color(0xAA020408),
                            Color(0xF5020408)
                        )
                    )
                )
        )

        // Animated Canvas for Radar, Scanning Laser Grids, Coordinates, Crosshairs
        Canvas(modifier = Modifier.fillMaxSize()) {
            val p = introProgress.value
            drawIntroCinematicCanvas(
                w = size.width,
                h = size.height,
                progress = p,
                radarPulse = radarPulse,
                gridOffset = telemetryGridOffset
            )
        }

        // Top Cinematic 21:9 Letterbox Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .background(Color.Black)
                .align(Alignment.TopCenter)
        )

        // Bottom Cinematic 21:9 Letterbox Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .background(Color.Black)
                .align(Alignment.BottomCenter)
        )

        // Top Status Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 42.dp, start = 20.dp, end = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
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
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(TacticalTeal)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SATELLITE RECON // LIVE FEED [DEFCON 1]",
                        style = TextStyle(
                            color = TacticalTeal,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            }

            // Skip Cinematic Button
            Button(
                onClick = onFinishIntro,
                colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber.copy(alpha = 0.9f)),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.testTag("skip_intro_cinematic_btn")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "PASSER L'INTRO",
                        style = TextStyle(
                            color = Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        Icons.Default.FastForward,
                        contentDescription = "Passer",
                        tint = Color.Black,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Center High-Impact Title & Classification (Reveals smoothly)
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = TacticalDark.copy(alpha = 0.9f),
                shape = RoundedCornerShape(6.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, TacticalAmber.copy(alpha = 0.6f))
            ) {
                Text(
                    text = "OPÉRATIONS SPÉCIALES CLANDESTINES",
                    style = TextStyle(
                        color = TacticalAmber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 2.sp
                    ),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "SNIPER ZONE",
                style = TextStyle(
                    color = Color.White,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp,
                    shadow = Shadow(
                        color = TacticalTeal.copy(alpha = 0.8f),
                        offset = Offset(0f, 0f),
                        blurRadius = 16f
                    )
                )
            )

            Text(
                text = "ELITE OPS • CLOUD TACTICAL",
                style = TextStyle(
                    color = TacticalTeal,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 3.sp
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Action Button to proceed to Registration/Login
            Button(
                onClick = onFinishIntro,
                colors = ButtonDefaults.buttonColors(containerColor = TacticalTeal),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("enter_cloud_auth_btn")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Icon(
                        Icons.Default.CloudSync,
                        contentDescription = "Cloud",
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CONNEXION OPÉRATEUR & CLOUD ➔",
                        style = TextStyle(
                            color = Color.Black,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            }
        }

        // Bottom Dispatch Teletype Card
        Card(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 44.dp, start = 20.dp, end = 20.dp),
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = TacticalDark.copy(alpha = 0.92f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Terminal,
                    contentDescription = "Console",
                    tint = TacticalAmber,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = displayedTeletype,
                    style = TextStyle(
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 15.sp
                    )
                )
            }
        }
    }
}

// -------------------------------------------------------------
// INTRO CINEMATIC GRAPHICS CANVAS
// -------------------------------------------------------------
private fun DrawScope.drawIntroCinematicCanvas(
    w: Float,
    h: Float,
    progress: Float,
    radarPulse: Float,
    gridOffset: Float
) {
    val cx = w / 2f
    val cy = h / 2f

    // 1. Subtle Cyan Tactical Grid Lines
    val gridSize = 40.dp.toPx()
    val cols = (w / gridSize).toInt() + 2
    val rows = (h / gridSize).toInt() + 2

    for (c in 0..cols) {
        val x = c * gridSize
        drawLine(
            color = Color(0x1200E5FF),
            start = Offset(x, 0f),
            end = Offset(x, h),
            strokeWidth = 1f
        )
    }
    for (r in 0..rows) {
        val y = r * gridSize + (gridOffset % gridSize)
        drawLine(
            color = Color(0x1000E5FF),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1f
        )
    }

    // 2. Military Orbital Radar Rings (Left & Right Flanks)
    val leftRadarX = w * 0.15f
    val leftRadarY = cy
    for (i in 1..3) {
        drawCircle(
            color = Color(0x2200E5FF),
            radius = i * 40.dp.toPx(),
            center = Offset(leftRadarX, leftRadarY),
            style = Stroke(width = 1.dp.toPx())
        )
    }
    // Pulsing radar ring
    drawCircle(
        color = Color(0x5500E5FF).copy(alpha = (1f - radarPulse) * 0.4f),
        radius = radarPulse * 120.dp.toPx(),
        center = Offset(leftRadarX, leftRadarY),
        style = Stroke(width = 1.5.dp.toPx())
    )
    // Radar sweep line
    withTransform({
        rotate(radarPulse * 360f, pivot = Offset(leftRadarX, leftRadarY))
    }) {
        drawLine(
            brush = Brush.linearGradient(
                listOf(Color(0x8800E5FF), Color.Transparent),
                start = Offset(leftRadarX, leftRadarY),
                end = Offset(leftRadarX + 110.dp.toPx(), leftRadarY)
            ),
            start = Offset(leftRadarX, leftRadarY),
            end = Offset(leftRadarX + 110.dp.toPx(), leftRadarY),
            strokeWidth = 2.dp.toPx()
        )
    }

    // 3. Right Flank: Tactical HUD Compass Arc & Elevation Indicator
    val rightX = w * 0.85f
    val rightY = cy
    for (i in 1..2) {
        drawCircle(
            color = Color(0x22FFB300),
            radius = i * 45.dp.toPx(),
            center = Offset(rightX, rightY),
            style = Stroke(width = 1.dp.toPx())
        )
    }
    drawCircle(
        color = Color(0x44FFB300).copy(alpha = (1f - radarPulse) * 0.4f),
        radius = radarPulse * 90.dp.toPx(),
        center = Offset(rightX, rightY),
        style = Stroke(width = 1.5.dp.toPx())
    )

    // 4. Center Tactical Crosshair Brackets
    val bracketSize = 70.dp.toPx()
    val gap = 20.dp.toPx()
    val crosshairColor = Color(0x6600E5FF)

    // Top-Left Bracket
    drawLine(
        color = crosshairColor,
        start = Offset(cx - bracketSize, cy - gap),
        end = Offset(cx - bracketSize, cy - bracketSize),
        strokeWidth = 2.dp.toPx()
    )
    drawLine(
        color = crosshairColor,
        start = Offset(cx - bracketSize, cy - bracketSize),
        end = Offset(cx - gap, cy - bracketSize),
        strokeWidth = 2.dp.toPx()
    )

    // Top-Right Bracket
    drawLine(
        color = crosshairColor,
        start = Offset(cx + gap, cy - bracketSize),
        end = Offset(cx + bracketSize, cy - bracketSize),
        strokeWidth = 2.dp.toPx()
    )
    drawLine(
        color = crosshairColor,
        start = Offset(cx + bracketSize, cy - bracketSize),
        end = Offset(cx + bracketSize, cy - gap),
        strokeWidth = 2.dp.toPx()
    )

    // Bottom-Left Bracket
    drawLine(
        color = crosshairColor,
        start = Offset(cx - bracketSize, cy + gap),
        end = Offset(cx - bracketSize, cy + bracketSize),
        strokeWidth = 2.dp.toPx()
    )
    drawLine(
        color = crosshairColor,
        start = Offset(cx - bracketSize, cy + bracketSize),
        end = Offset(cx - gap, cy + bracketSize),
        strokeWidth = 2.dp.toPx()
    )

    // Bottom-Right Bracket
    drawLine(
        color = crosshairColor,
        start = Offset(cx + gap, cy + bracketSize),
        end = Offset(cx + bracketSize, cy + bracketSize),
        strokeWidth = 2.dp.toPx()
    )
    drawLine(
        color = crosshairColor,
        start = Offset(cx + bracketSize, cy + bracketSize),
        end = Offset(cx + bracketSize, cy + gap),
        strokeWidth = 2.dp.toPx()
    )

    // 5. Horizontal scanning laser line
    val laserY = (progress * 3f % 1f) * h
    drawLine(
        brush = Brush.horizontalGradient(
            listOf(Color.Transparent, Color(0x8800E5FF), Color(0xCC00E5FF), Color(0x8800E5FF), Color.Transparent)
        ),
        start = Offset(0f, laserY),
        end = Offset(w, laserY),
        strokeWidth = 2.dp.toPx()
    )
}
