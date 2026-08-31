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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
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
import com.example.scene.ChapterPrologueData
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Chapter Prologue Cinematic Screen.
 * Sequences a chapter-specific environmental narrative briefing, target profile inspection,
 * and character tactical insertion whenever a new chapter is initiated.
 */
@Composable
fun ChapterPrologueScreen(
    prologueData: ChapterPrologueData,
    onFinishPrologue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timelineProgress = remember { Animatable(0f) }
    var displayedDispatch by remember { mutableStateOf("") }

    LaunchedEffect(prologueData.chapterId) {
        for (i in 1..prologueData.dispatchMessage.length) {
            displayedDispatch = prologueData.dispatchMessage.substring(0, i)
            delay(22)
        }
    }

    LaunchedEffect(prologueData.chapterId) {
        timelineProgress.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 8000, easing = LinearEasing)
        )
        onFinishPrologue()
    }

    val infiniteTrans = rememberInfiniteTransition(label = "chapter_env_anim")
    val weatherPhase by infiniteTrans.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(2400, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "weather"
    )
    val radarSweep by infiniteTrans.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(3000, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "radar"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF04070D))
    ) {
        // Thematic Background Asset
        val bgDrawable = when (prologueData.environmentTheme) {
            "URBAN" -> R.drawable.img_chapter_prologue
            "BASE" -> R.drawable.img_combat_theater
            "DESERT" -> R.drawable.img_chapter_prologue
            "PORT" -> R.drawable.img_combat_theater
            "SNOW" -> R.drawable.img_tactical_satellite
            else -> R.drawable.img_combat_theater
        }

        Image(
            painter = painterResource(id = bgDrawable),
            contentDescription = "Chapter Environment",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Dark Vignette & Tactical Grid
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xF004070D),
                            Color(0x7704070D),
                            Color(0xF804070D)
                        )
                    )
                )
        )

        // Atmospheric Weather & Tactical Canvas Animation
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawChapterAtmosphere(
                w = size.width,
                h = size.height,
                theme = prologueData.environmentTheme,
                phase = weatherPhase,
                radarAngle = radarSweep,
                progress = timelineProgress.value
            )
        }

        // Top 21:9 Letterbox Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .background(Color.Black)
                .align(Alignment.TopCenter)
        )

        // Bottom 21:9 Letterbox Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .background(Color.Black)
                .align(Alignment.BottomCenter)
        )

        // Top Bar: Chapter Classification & Skip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "NOUVEAU CHAPITRE // INITIATION THÉÂTRE",
                    style = TextStyle(
                        color = TacticalAmber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.5.sp
                    )
                )
                Text(
                    text = "CHAPITRE ${prologueData.chapterId} : ${prologueData.chapterName.uppercase()}",
                    style = TextStyle(
                        color = TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black
                    )
                )
                Text(
                    text = prologueData.location,
                    style = TextStyle(color = TacticalTeal, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                )
            }

            Button(
                onClick = onFinishPrologue,
                colors = ButtonDefaults.buttonColors(containerColor = TacticalSurfaceDark.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, TacticalBorder),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("skip_chapter_prologue_btn")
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

        // Center Tactical Dossier & Target Intel
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .padding(top = 80.dp, bottom = 86.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Target Commander & Threat Intel
            Card(
                colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark.copy(alpha = 0.90f)),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, TacticalAmber.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(TacticalRed.copy(alpha = 0.2f))
                                    .border(1.5.dp, TacticalRed, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Dangerous, contentDescription = "Target", tint = TacticalRed, modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "CIBLE PRINCIPALE :",
                                    style = TextStyle(color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                )
                                Text(
                                    text = prologueData.targetCommander,
                                    style = TextStyle(color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Black)
                                )
                            }
                        }

                        Surface(
                            color = TacticalRed.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, TacticalRed)
                        ) {
                            Text(
                                text = prologueData.threatLevel,
                                style = TextStyle(color = TacticalRed, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "OBJECTIF STRATÉGIQUE : ${prologueData.primaryObjective}",
                        style = TextStyle(color = TacticalAmber, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    )
                }
            }

            // HQ Radio Voice Dispatch Box
            Card(
                colors = CardDefaults.cardColors(containerColor = TacticalDark.copy(alpha = 0.92f)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, TacticalTeal.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Default.Radio,
                        contentDescription = "Radio Dispatch",
                        tint = TacticalTeal,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "TRANSMISSION QG EN DIRECT // AUDIO CRYPTÉ",
                            style = TextStyle(
                                color = TacticalTeal,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = displayedDispatch,
                            style = TextStyle(
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 17.sp
                            )
                        )
                    }
                }
            }
        }

        // Bottom Proceed Button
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onFinishPrologue,
                    colors = ButtonDefaults.buttonColors(containerColor = TacticalTeal),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("enter_chapter_btn")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Start", tint = Color.Black, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "DÉPLOYER SUR LE CHAPITRE ${prologueData.chapterId}",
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

private fun DrawScope.drawChapterAtmosphere(
    w: Float,
    h: Float,
    theme: String,
    phase: Float,
    radarAngle: Float,
    progress: Float
) {
    // Holographic grid lines
    val gridCount = 6
    val cellW = w / gridCount
    val cellH = h / gridCount
    for (i in 0..gridCount) {
        drawLine(
            color = TacticalTeal.copy(alpha = 0.08f),
            start = Offset(i * cellW, 0f),
            end = Offset(i * cellW, h),
            strokeWidth = 1f
        )
        drawLine(
            color = TacticalTeal.copy(alpha = 0.08f),
            start = Offset(0f, i * cellH),
            end = Offset(w, i * cellH),
            strokeWidth = 1f
        )
    }

    // Weather particulate rendering
    when (theme) {
        "SNOW" -> {
            // Blizzard snow streaks
            val rand = Random(42)
            for (i in 0..60) {
                val sx = (rand.nextFloat() * w + phase * 300f) % w
                val sy = (rand.nextFloat() * h + phase * 600f) % h
                val len = rand.nextFloat() * 12f + 4f
                drawLine(
                    color = Color.White.copy(alpha = rand.nextFloat() * 0.7f + 0.3f),
                    start = Offset(sx, sy),
                    end = Offset(sx - len * 0.6f, sy + len),
                    strokeWidth = 1.8f
                )
            }
        }
        "URBAN", "PORT" -> {
            // Rain streaks
            val rand = Random(88)
            for (i in 0..50) {
                val rx = (rand.nextFloat() * w)
                val ry = (rand.nextFloat() * h + phase * 800f) % h
                val len = rand.nextFloat() * 20f + 10f
                drawLine(
                    color = TacticalTeal.copy(alpha = rand.nextFloat() * 0.4f + 0.2f),
                    start = Offset(rx, ry),
                    end = Offset(rx - len * 0.2f, ry + len),
                    strokeWidth = 1.2f
                )
            }
        }
        "DESERT" -> {
            // Sandstorm heat distortion waves
            val rand = Random(99)
            for (i in 0..40) {
                val dx = (rand.nextFloat() * w + phase * 500f) % w
                val dy = rand.nextFloat() * h
                drawCircle(
                    color = TacticalAmber.copy(alpha = rand.nextFloat() * 0.35f + 0.1f),
                    radius = rand.nextFloat() * 3f + 1f,
                    center = Offset(dx, dy)
                )
            }
        }
    }

    // Rotating Radar Sweep Ring in Corner
    val radarCenter = Offset(w - 50.dp.toPx(), 90.dp.toPx())
    val radarRadius = 32.dp.toPx()
    drawCircle(
        color = TacticalTeal.copy(alpha = 0.25f),
        radius = radarRadius,
        center = radarCenter,
        style = Stroke(width = 1.5.dp.toPx())
    )
    drawCircle(
        color = TacticalTeal.copy(alpha = 0.15f),
        radius = radarRadius * 0.5f,
        center = radarCenter,
        style = Stroke(width = 1.dp.toPx())
    )
    val sweepRad = Math.toRadians(radarAngle.toDouble())
    val sweepEnd = Offset(
        (radarCenter.x + cos(sweepRad) * radarRadius).toFloat(),
        (radarCenter.y + sin(sweepRad) * radarRadius).toFloat()
    )
    drawLine(
        color = TacticalTeal.copy(alpha = 0.8f),
        start = radarCenter,
        end = sweepEnd,
        strokeWidth = 2.dp.toPx()
    )
}
