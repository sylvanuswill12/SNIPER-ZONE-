package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HitZone
import com.example.model.MissionIntel
import com.example.model.TacticalTarget
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * Tactical Insertion Cinematic Sequence.
 * Features a cinematic 21:9 anamorphic presentation with military helicopter overflight,
 * rooftop sniper setup, HQ radio dispatch transmission with typewriter effect, and transition into scope.
 */
@Composable
fun InsertionCinematicScreen(
    mission: MissionIntel,
    onFinishCinematic: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Cinematic Timeline Progress [0.0 .. 1.0]
    val animProgress = remember { Animatable(0f) }
    var displayedSubtitle by remember { mutableStateOf("") }

    val fullRadioTransmission = "QG OVERWATCH : Fantôme-1 en position d'observation. Distance estimée : ${mission.distanceMeters}m. Cible prioritaire : ${mission.targetName.uppercase()}. Vous êtes autorisé à faire feu dès confirmation visuelle."

    LaunchedEffect(mission.id) {
        // Animate typewriter radio subtitle
        for (i in 1..fullRadioTransmission.length) {
            displayedSubtitle = fullRadioTransmission.substring(0, i)
            delay(28)
        }
    }

    LaunchedEffect(mission.id) {
        animProgress.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 5200, easing = LinearEasing)
        )
        onFinishCinematic()
    }

    val infiniteTrans = rememberInfiniteTransition(label = "rotor_spin")
    val rotorAngle by infiniteTrans.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(120, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "rotor"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Cinematic Animated World Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val p = animProgress.value
            drawInsertionCinematicScene(
                w = size.width,
                h = size.height,
                progress = p,
                rotorAngle = rotorAngle,
                mission = mission
            )
        }

        // Top & Bottom Cinematic 21:9 Letterbox Bars
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .background(Color.Black)
                .align(Alignment.TopCenter)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .background(Color.Black)
                .align(Alignment.BottomCenter)
        )

        // Top Mission Header Overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 44.dp, start = 24.dp, end = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "OPÉRATION TACTIQUE EN COURS",
                    style = TextStyle(
                        color = TacticalAmber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 2.sp
                    )
                )
                Text(
                    text = mission.title.uppercase(),
                    style = TextStyle(
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                )
            }

            // Skip Cinematic Button
            Button(
                onClick = onFinishCinematic,
                colors = ButtonDefaults.buttonColors(containerColor = TacticalSurfaceDark.copy(alpha = 0.8f)),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("skip_cinematic_btn")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "PASSER L'INTRO",
                        style = TextStyle(color = TacticalAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.FastForward, contentDescription = "Skip", tint = TacticalAmber, modifier = Modifier.size(16.dp))
                }
            }
        }

        // Bottom Radio Transmission HUD Card
        Card(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 44.dp, start = 24.dp, end = 24.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = TacticalDark.copy(alpha = 0.88f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Radio, contentDescription = "Radio", tint = TacticalTeal, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = displayedSubtitle,
                    style = TextStyle(
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 16.sp
                    )
                )
            }
        }
    }
}

/**
 * Bullet-Time Slow Motion Kill-Cam Cinematic Screen.
 * Renders the sniper bullet rotating and slicing through the air in slow motion,
 * followed by dynamic impact feedback and victory status.
 */
@Composable
fun KillCamCinematicScreen(
    mission: MissionIntel,
    hitZone: HitZone,
    isHeadshot: Boolean,
    onFinishKillCam: () -> Unit,
    modifier: Modifier = Modifier
) {
    val killCamProgress = remember { Animatable(0f) }

    LaunchedEffect(mission.id) {
        killCamProgress.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 3200, easing = LinearEasing)
        )
        onFinishKillCam()
    }

    val infiniteTrans = rememberInfiniteTransition(label = "bullet_spin")
    val bulletSpin by infiniteTrans.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(250, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "bullet_spin"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Slow Motion Bullet & Target Impact Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawSlowMotionBulletCam(
                w = size.width,
                h = size.height,
                progress = killCamProgress.value,
                bulletSpin = bulletSpin,
                hitZone = hitZone,
                isHeadshot = isHeadshot,
                mission = mission
            )
        }

        // Cinematic 21:9 Letterbox
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .background(Color.Black)
                .align(Alignment.TopCenter)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .background(Color.Black)
                .align(Alignment.BottomCenter)
        )

        // Kill-Cam Status Banner
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 42.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = if (isHeadshot) TacticalAmber.copy(alpha = 0.95f) else TacticalRed.copy(alpha = 0.95f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (isHeadshot) "BULLET-CAM : HEADSHOT CONFIRMÉ" else "BULLET-CAM : IMPACT MORTEL",
                    style = TextStyle(
                        color = Color.Black,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.5.sp
                    ),
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${mission.distanceMeters} MÈTRES • TIR CRITIQUE",
                style = TextStyle(color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            )
        }

        // Skip Kill-Cam Button
        Button(
            onClick = onFinishKillCam,
            colors = ButtonDefaults.buttonColors(containerColor = TacticalSurfaceDark.copy(alpha = 0.85f)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 42.dp, end = 24.dp)
                .testTag("skip_killcam_btn")
        ) {
            Text(
                text = "CONTINUER ➔",
                style = TextStyle(color = TacticalAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            )
        }
    }
}

// -------------------------------------------------------------
// CINEMATIC DRAWING ROUTINES
// -------------------------------------------------------------
private fun DrawScope.drawInsertionCinematicScene(
    w: Float,
    h: Float,
    progress: Float,
    rotorAngle: Float,
    mission: MissionIntel
) {
    // 1. Dramatic Sky & Cloud Layers
    val skyBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF030712), Color(0xFF0F172A), Color(0xFF1E293B)),
        startY = 0f,
        endY = h
    )
    drawRect(brush = skyBrush, size = Size(w, h))

    // 2. City Skylines / Mountains Panning In Background
    val panX = -progress * w * 0.4f
    for (i in 0..12) {
        val bldgW = 100.dp.toPx()
        val bldgH = ((i * 47) % 180 + 120).dp.toPx()
        val bldgX = i * bldgW + panX
        drawRect(
            color = Color(0xFF0B0F19),
            topLeft = Offset(bldgX, h - bldgH),
            size = Size(bldgW - 4.dp.toPx(), bldgH)
        )
        // Building Windows (Random illuminated lights)
        for (wy in 1..(bldgH / 30f).toInt()) {
            for (wx in 1..3) {
                if ((i + wx + wy) % 3 == 0) {
                    drawRect(
                        color = Color(0x77FDE047),
                        topLeft = Offset(bldgX + wx * 20.dp.toPx(), h - bldgH + wy * 25.dp.toPx()),
                        size = Size(10.dp.toPx(), 14.dp.toPx())
                    )
                }
            }
        }
    }

    // 3. Stealth Rooftop Vantage Point (Foreground)
    val rooftopH = 140.dp.toPx()
    drawRect(
        color = Color(0xFF05070D),
        topLeft = Offset(0f, h - rooftopH),
        size = Size(w, rooftopH)
    )
    // Concrete ledge barrier
    drawRect(
        color = Color(0xFF1E293B),
        topLeft = Offset(0f, h - rooftopH),
        size = Size(w, 16.dp.toPx())
    )

    // 4. Tactical Sniper Character Laying In Prone/Kneeling Vantage (Rooftop Left)
    val sniperX = w * 0.22f
    val sniperY = h - rooftopH + 6.dp.toPx()
    drawCinematicSniperSetup(sniperX, sniperY, progress)

    // 5. Military Insertion Helicopter (Flying Across Sky)
    if (progress < 0.85f) {
        val heliX = w * (0.1f + progress * 0.9f)
        val heliY = h * 0.28f + sin(progress * 12f) * 15f
        drawMilitaryHelicopter(heliX, heliY, rotorAngle)
    }

    // 6. Camera Scope Zoom Transition (At end of cinematic)
    if (progress > 0.7f) {
        val scopeFade = ((progress - 0.7f) / 0.3f).coerceIn(0f, 1f)
        drawCircle(
            color = Color.Black.copy(alpha = scopeFade * 0.9f),
            radius = w * (1.2f - scopeFade * 0.7f),
            center = Offset(w / 2f, h / 2f),
            style = Stroke(width = w * 0.6f)
        )
    }
}

private fun DrawScope.drawCinematicSniperSetup(x: Float, y: Float, progress: Float) {
    val u = 8f
    // Prone Sniper Body
    drawRoundRect(
        color = Color(0xFF1E293B),
        topLeft = Offset(x - 14 * u, y - 4 * u),
        size = Size(18 * u, 6 * u),
        cornerRadius = CornerRadius(1.5f * u)
    )
    // Helmet
    drawCircle(
        color = Color(0xFF0F172A),
        radius = 3.5f * u,
        center = Offset(x - 11 * u, y - 6 * u)
    )
    // Sniper Rifle on Bipod
    drawRect(
        color = Color(0xFF0A0D14),
        topLeft = Offset(x - 4 * u, y - 5 * u),
        size = Size(24 * u, 2.5f * u)
    )
    // Optical Scope
    drawRoundRect(
        color = Color(0xFF334155),
        topLeft = Offset(x + 2 * u, y - 8.5f * u),
        size = Size(8 * u, 3 * u),
        cornerRadius = CornerRadius(0.8f * u)
    )
    // Bipod Legs
    drawLine(
        color = Color(0xFF475569),
        start = Offset(x + 14 * u, y - 4 * u),
        end = Offset(x + 12 * u, y + 2 * u),
        strokeWidth = 2.dp.toPx()
    )
    drawLine(
        color = Color(0xFF475569),
        start = Offset(x + 14 * u, y - 4 * u),
        end = Offset(x + 16 * u, y + 2 * u),
        strokeWidth = 2.dp.toPx()
    )
}

private fun DrawScope.drawMilitaryHelicopter(x: Float, y: Float, rotorAngle: Float) {
    val u = 3.5f
    // Heli Fuselage
    drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(x - 12 * u, y - 4 * u),
        size = Size(24 * u, 8 * u),
        cornerRadius = CornerRadius(2.5f * u)
    )
    // Tail Boom
    drawRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(x - 26 * u, y - 2 * u),
        size = Size(15 * u, 3.5f * u)
    )
    // Tail Rotor
    drawLine(
        color = Color(0xFF334155),
        start = Offset(x - 26 * u, y - 6 * u),
        end = Offset(x - 26 * u, y + 6 * u),
        strokeWidth = 2.dp.toPx()
    )
    // Main Rotor Mast & Blades
    drawRect(color = Color(0xFF334155), topLeft = Offset(x - 1 * u, y - 8 * u), size = Size(2 * u, 4 * u))
    withTransform({
        translate(x, y - 8 * u)
        rotate(rotorAngle)
    }) {
        drawLine(
            color = Color(0xAA94A3B8),
            start = Offset(-28 * u, 0f),
            end = Offset(28 * u, 0f),
            strokeWidth = 3.dp.toPx()
        )
    }
    // Searchlight Beam
    drawLine(
        brush = Brush.linearGradient(
            listOf(Color(0x88FDE047), Color.Transparent),
            start = Offset(x + 8 * u, y + 4 * u),
            end = Offset(x - 15 * u, y + 55 * u)
        ),
        start = Offset(x + 8 * u, y + 4 * u),
        end = Offset(x - 15 * u, y + 55 * u),
        strokeWidth = 14.dp.toPx()
    )
}

private fun DrawScope.drawSlowMotionBulletCam(
    w: Float,
    h: Float,
    progress: Float,
    bulletSpin: Float,
    hitZone: HitZone,
    isHeadshot: Boolean,
    mission: MissionIntel
) {
    // Dark Cinematic Vignette Background
    drawRect(
        brush = Brush.radialGradient(
            listOf(Color(0xFF1E293B), Color(0xFF090A0F), Color(0xFF000000)),
            center = Offset(w / 2f, h / 2f),
            radius = w * 0.8f
        ),
        size = Size(w, h)
    )

    val bulletX = w * (0.15f + progress * 0.7f)
    val bulletY = h * 0.5f

    // 1. Supersonic Shockwave Distortion Rings
    for (i in 1..4) {
        val ringProgress = (progress * 5f - i * 0.25f).coerceIn(0f, 1f)
        val ringRadius = (i * 35.dp.toPx()) * (1f + (1f - ringProgress) * 0.5f)
        val ringAlpha = (1f - ringProgress).coerceIn(0f, 0.7f)
        drawCircle(
            color = TacticalAmber.copy(alpha = ringAlpha),
            radius = ringRadius,
            center = Offset(bulletX - i * 30.dp.toPx(), bulletY),
            style = Stroke(width = 2.dp.toPx())
        )
    }

    // 2. High-Velocity .50 Caliber / .338 Lapua Bullet (Spinning in 3D perspective)
    val bulletLen = 70.dp.toPx()
    val bulletW = 22.dp.toPx()

    withTransform({
        translate(bulletX, bulletY)
        rotate(bulletSpin * 0.2f)
    }) {
        // Bullet Copper Jacket & Lead Core
        drawRoundRect(
            brush = Brush.horizontalGradient(
                listOf(Color(0xFFD97706), Color(0xFFFDE68A), Color(0xFFB45309))
            ),
            topLeft = Offset(-bulletLen / 2f, -bulletW / 2f),
            size = Size(bulletLen * 0.7f, bulletW),
            cornerRadius = CornerRadius(2.dp.toPx())
        )
        // Aerodynamic Ogive Point
        val ogivePath = Path().apply {
            moveTo(bulletLen * 0.2f, -bulletW / 2f)
            lineTo(bulletLen / 2f, 0f)
            lineTo(bulletLen * 0.2f, bulletW / 2f)
            close()
        }
        drawPath(ogivePath, color = Color(0xFFFDE68A))

        // Heat Glow & Tracer Trail
        drawLine(
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, Color(0xFFFFD54F), Color(0xFFFFFFFF))
            ),
            start = Offset(-bulletLen * 2.2f, 0f),
            end = Offset(-bulletLen / 2f, 0f),
            strokeWidth = 6.dp.toPx()
        )
    }

    // 3. Impact Flash at Target (During end of slow-mo sequence)
    if (progress > 0.75f) {
        val impactP = ((progress - 0.75f) / 0.25f).coerceIn(0f, 1f)
        val impactRadius = 120.dp.toPx() * impactP
        val impactAlpha = (1f - impactP).coerceIn(0f, 1f)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White, if (isHeadshot) TacticalAmber else TacticalRed, Color.Transparent),
                center = Offset(w * 0.85f, bulletY),
                radius = impactRadius
            ),
            radius = impactRadius,
            center = Offset(w * 0.85f, bulletY),
            alpha = impactAlpha
        )
    }
}
