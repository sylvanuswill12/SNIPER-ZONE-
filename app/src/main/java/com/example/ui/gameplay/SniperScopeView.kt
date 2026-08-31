package com.example.ui.gameplay

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.audio.TacticalSoundEngine
import com.example.db.WeaponProgressEntity
import com.example.model.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.*
import kotlin.random.Random

// Atmospheric Particle System
private data class ScopeParticle(
    var x: Float,
    var y: Float,
    var speedX: Float,
    var speedY: Float,
    var size: Float,
    var alpha: Float,
    var phase: Float = 0f
)

// Bullet Tracer & Impact FX
private data class BulletTracer(
    val startX: Float,
    val startY: Float,
    val targetX: Float,
    val targetY: Float,
    var progress: Float = 0f,
    val hitZone: HitZone,
    val isCritical: Boolean
)

// Blood / Spark Particle
private data class ImpactSpark(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var alpha: Float = 1.0f,
    val color: Color,
    val size: Float
)

// Explosion FX
private data class ActiveExplosion(
    val x: Float,
    val y: Float,
    var progress: Float = 0f,
    val maxRadius: Float = 120f
)

@Composable
fun SniperScopeView(
    mission: MissionIntel,
    equippedWeapon: WeaponSpecs,
    weaponUpgrade: WeaponProgressEntity?,
    skillRanks: Map<String, Int>,
    player: com.example.db.PlayerEntity? = null,
    onFireShot: (hitZone: HitZone, target: TacticalTarget?, isHeadshot: Boolean, distanceMeters: Int) -> Unit,
    onScopeZoomChanged: () -> Unit,
    onHoldBreathTriggered: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val context = LocalContext.current
    val soundEngine = remember { TacticalSoundEngine(context) }

    // Upgraded stats
    val damageUpgrade = weaponUpgrade?.damageLevel ?: 1
    val stabilityUpgrade = weaponUpgrade?.stabilityLevel ?: 1
    val steadyHandsSkill = skillRanks["steady_hands"] ?: 0
    val ironLungsSkill = skillRanks["iron_lungs"] ?: 0
    val windReaderSkill = skillRanks["wind_reader"] ?: 0
    val maxZoomVal = equippedWeapon.maxZoom + (weaponUpgrade?.zoomLevel ?: 1) * 1.5f

    // Target and Smooth Aiming in normalized world coordinates [0..1]
    var targetAimX by remember { mutableFloatStateOf(0.5f) }
    var targetAimY by remember { mutableFloatStateOf(0.5f) }
    var actualAimX by remember { mutableFloatStateOf(0.5f) }
    var actualAimY by remember { mutableFloatStateOf(0.5f) }
    var aimVelocityX by remember { mutableFloatStateOf(0f) }
    var aimVelocityY by remember { mutableFloatStateOf(0f) }

    // Touch Drag Tracking State for FPS Look Controls
    var isTouchingScope by remember { mutableStateOf(false) }
    var touchOrigin by remember { mutableStateOf<Offset?>(null) }
    var touchCurrent by remember { mutableStateOf<Offset?>(null) }
    var touchDragVector by remember { mutableStateOf<Offset?>(null) }
    var showAimGuidanceHint by remember { mutableStateOf(true) }

    // Zoom level [1.0f .. maxZoomVal]
    var currentZoom by remember { mutableFloatStateOf(3.2f) }

    // Touch Aiming Sensitivity Multiplier (initialized from player profile)
    var aimSensitivityMultiplier by remember(player?.aimSensitivity) {
        mutableFloatStateOf(player?.aimSensitivity ?: 1.0f)
    }

    // Breath hold state & focus meter [0.0 .. 1.0]
    var isHoldingBreath by remember { mutableStateOf(false) }
    var breathMeter by remember { mutableFloatStateOf(1.0f) }
    val maxBreathDurationMs = 5500L + (ironLungsSkill * 1500L)

    // Thermal / Night vision goggles toggle
    var isThermalVision by remember { mutableStateOf(false) }
    var illuminatedReticle by remember { mutableStateOf(false) }

    // Bolt-action cycling reload animation [0.0 = ready, 0.0 -> 1.0 cycling]
    var boltCycleProgress by remember { mutableFloatStateOf(0f) }
    var isChambering by remember { mutableStateOf(false) }

    // Muzzle flash opacity [0.0 .. 1.0]
    var muzzleFlashAlpha by remember { mutableFloatStateOf(0f) }

    // Active Bullet Tracer & Impacts
    var activeTracer by remember { mutableStateOf<BulletTracer?>(null) }
    val impactSparks = remember { mutableStateListOf<ImpactSpark>() }
    val activeExplosions = remember { mutableStateListOf<ActiveExplosion>() }

    // Dynamic environmental particles (dust, rain, snow, embers)
    val particles = remember(mission.id) {
        val rand = Random(mission.id.hashCode())
        List(45) {
            ScopeParticle(
                x = rand.nextFloat(),
                y = rand.nextFloat(),
                speedX = when (mission.chapterId) {
                    4 -> rand.nextFloat() * 0.003f + 0.002f // desert sand wind
                    5 -> rand.nextFloat() * 0.002f + 0.001f // rain slant
                    6 -> rand.nextFloat() * 0.004f + 0.003f // blizzard
                    else -> (rand.nextFloat() - 0.5f) * 0.001f
                },
                speedY = when (mission.chapterId) {
                    5 -> rand.nextFloat() * 0.008f + 0.006f // heavy rain falling
                    6 -> rand.nextFloat() * 0.004f + 0.002f // snow drifting down
                    else -> (rand.nextFloat() - 0.5f) * 0.0006f
                },
                size = rand.nextFloat() * 2.5f + 1.2f,
                alpha = rand.nextFloat() * 0.6f + 0.2f,
                phase = rand.nextFloat() * 6.28f
            )
        }
    }

    // Weapon sway calculation
    val infiniteTransition = rememberInfiniteTransition(label = "sway")
    val swayPhase1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(3400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sway1"
    )
    val swayPhase2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sway2"
    )
    val searchlightAngle by infiniteTransition.animateFloat(
        initialValue = -35f,
        targetValue = 35f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "searchlight"
    )

    // Dynamic targets tracking state with realistic posture and animations
    val targetsState = remember(mission.id) {
        mission.targets.map {
            val initialPosture = when (it.type) {
                TargetType.HOSTAGE -> TargetPosture.KNEELING_HOSTAGE
                TargetType.ENEMY_SNIPER -> TargetPosture.CROUCHED_SNIPER
                TargetType.HIGH_OFFICER, TargetType.VIP_TARGET -> TargetPosture.COMMANDER_LOOKOUT
                TargetType.SURVEILLANCE_DRONE -> TargetPosture.FLYING_DRONE
                else -> if (it.patrolDistanceX > 0f) TargetPosture.PATROLLING_RIFLE else TargetPosture.STANDING_GUARD
            }
            TacticalTarget(
                id = it.id,
                name = it.name,
                type = it.type,
                baseNormalizedX = it.baseNormalizedX,
                baseNormalizedY = it.baseNormalizedY,
                currentX = it.baseNormalizedX,
                currentY = it.baseNormalizedY,
                patrolDistanceX = it.patrolDistanceX,
                patrolSpeed = it.patrolSpeed,
                patrolDirection = 1f,
                health = it.health,
                maxHealth = it.maxHealth,
                isPrimaryTarget = it.isPrimaryTarget,
                isHostage = it.isHostage,
                appearanceDescription = it.appearanceDescription,
                posture = initialPosture,
                facingDirection = if (it.patrolDistanceX > 0f) 1f else -1f
            )
        }
    }

    // Animation & Physics Main Loop
    LaunchedEffect(mission.id, isHoldingBreath) {
        val timeStepMs = 20L
        while (true) {
            val speedFactor = if (isHoldingBreath) 0.30f else 1.0f
            val dt = timeStepMs / 1000f

            // 1. Smooth Touch-to-Aim Damping & Kinetic Momentum Inertia (FPS Camera Smoothing)
            if (!isTouchingScope) {
                if (abs(aimVelocityX) > 0.000005f || abs(aimVelocityY) > 0.000005f) {
                    targetAimX = (targetAimX + aimVelocityX).coerceIn(0.04f, 0.96f)
                    targetAimY = (targetAimY + aimVelocityY).coerceIn(0.04f, 0.96f)
                    aimVelocityX *= 0.86f // Smooth cinematic drag inertia decay
                    aimVelocityY *= 0.86f
                }
            }
            // Exponential moving average for jitter-free sub-pixel reticle tracking
            val smoothingSpeed = if (isTouchingScope) 0.42f else 0.28f
            actualAimX += (targetAimX - actualAimX) * smoothingSpeed
            actualAimY += (targetAimY - actualAimY) * smoothingSpeed

            // 2. Update targets locomotion and death physics
            targetsState.forEach { target ->
                target.animCycle += dt * 5.0f * speedFactor

                if (target.isEliminated) {
                    if (target.deathFallProgress < 1.0f) {
                        target.deathFallProgress = (target.deathFallProgress + dt * 3.0f).coerceAtMost(1.0f)
                    }
                } else if (target.patrolDistanceX > 0f && target.type != TargetType.EXPLOSIVE_BARREL) {
                    val alertMultiplier = if (target.alertState == TargetAlertState.ALERTED_COMBAT) 1.7f else 1.0f
                    val delta = target.patrolSpeed * dt * target.patrolDirection * speedFactor * alertMultiplier
                    target.currentX += delta
                    if (target.currentX > target.baseNormalizedX + target.patrolDistanceX) {
                        target.currentX = target.baseNormalizedX + target.patrolDistanceX
                        target.patrolDirection = -1f
                        target.facingDirection = -1f
                    } else if (target.currentX < target.baseNormalizedX - target.patrolDistanceX) {
                        target.currentX = target.baseNormalizedX - target.patrolDistanceX
                        target.patrolDirection = 1f
                        target.facingDirection = 1f
                    }
                }
            }

            // 3. Update atmospheric particles
            particles.forEach { p ->
                p.x += p.speedX * speedFactor
                p.y += p.speedY * speedFactor
                p.phase += 0.05f
                if (p.x > 1.05f) p.x = -0.05f
                if (p.x < -0.05f) p.x = 1.05f
                if (p.y > 1.05f) p.y = -0.05f
                if (p.y < -0.05f) p.y = 1.05f
            }

            // 4. Update Bullet Tracer
            activeTracer?.let { tracer ->
                tracer.progress += dt * 3.5f
                if (tracer.progress >= 1.0f) {
                    activeTracer = null
                }
            }

            // 5. Update Impact Sparks & Explosions
            val itSparks = impactSparks.iterator()
            while (itSparks.hasNext()) {
                val spark = itSparks.next()
                spark.x += spark.vx * dt
                spark.y += spark.vy * dt
                spark.vy += 220f * dt // gravity
                spark.alpha -= dt * 2.2f
                if (spark.alpha <= 0f) itSparks.remove()
            }

            val itExplosions = activeExplosions.iterator()
            while (itExplosions.hasNext()) {
                val exp = itExplosions.next()
                exp.progress += dt * 2.0f
                if (exp.progress >= 1.0f) itExplosions.remove()
            }

            // 6. Fade Muzzle Flash
            if (muzzleFlashAlpha > 0f) {
                muzzleFlashAlpha = (muzzleFlashAlpha - dt * 6.0f).coerceAtLeast(0f)
            }

            // 7. Chambering Progress
            if (isChambering) {
                boltCycleProgress = (boltCycleProgress + dt * (1.0f / equippedWeapon.baseReloadSec)).coerceAtMost(1.0f)
                if (boltCycleProgress >= 1.0f) {
                    isChambering = false
                    boltCycleProgress = 0f
                }
            }

            delay(timeStepMs)
        }
    }

    // Breath depletion loop
    LaunchedEffect(isHoldingBreath) {
        if (isHoldingBreath) {
            onHoldBreathTriggered()
            while (isHoldingBreath && breathMeter > 0f) {
                delay(40)
                breathMeter = (breathMeter - (40f / maxBreathDurationMs)).coerceAtLeast(0f)
                if (breathMeter <= 0f) {
                    isHoldingBreath = false
                }
            }
        } else {
            // Recover breath steadily
            while (!isHoldingBreath && breathMeter < 1.0f) {
                delay(80)
                breathMeter = (breathMeter + 0.04f).coerceAtMost(1.0f)
            }
        }
    }

    // Recoil kick spring simulation
    var recoilOffset by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(recoilOffset) {
        if (recoilOffset > 0f) {
            delay(30)
            recoilOffset = (recoilOffset - 5.5f).coerceAtLeast(0f)
        }
    }

    // Kill cam feedback text
    var killCamFeedbackText by remember { mutableStateOf<String?>(null) }
    var isHitHeadshotBanner by remember { mutableStateOf(false) }

    // Natural sway magnitude
    val stabilityFactor = (equippedWeapon.baseStability + (stabilityUpgrade * 0.04f) + (steadyHandsSkill * 0.06f)).coerceIn(0.2f, 0.96f)
    val baseSwayAmount = (1.0f - stabilityFactor) * 0.016f / currentZoom
    val currentSwayX = if (isHoldingBreath) baseSwayAmount * 0.08f * sin(swayPhase1) else baseSwayAmount * sin(swayPhase1)
    val currentSwayY = if (isHoldingBreath) baseSwayAmount * 0.08f * cos(swayPhase2) else baseSwayAmount * cos(swayPhase2)

    val effectiveAimX = (actualAimX + currentSwayX).coerceIn(0.04f, 0.96f)
    val effectiveAimY = (actualAimY + currentSwayY - (recoilOffset * 0.0018f)).coerceIn(0.04f, 0.96f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF090A0F))
            // Custom Touch-to-Aim Drag Gesture Listener with FPS look responsiveness & pinch-to-zoom
            .pointerInput(currentZoom, aimSensitivityMultiplier, player?.invertedY, isHoldingBreath) {
                detectDragGestures(
                    onDragStart = { startOffset ->
                        isTouchingScope = true
                        touchOrigin = startOffset
                        touchCurrent = startOffset
                        touchDragVector = Offset.Zero
                        aimVelocityX = 0f
                        aimVelocityY = 0f
                        showAimGuidanceHint = false
                    },
                    onDragEnd = {
                        isTouchingScope = false
                        touchOrigin = null
                        touchCurrent = null
                        touchDragVector = null
                    },
                    onDragCancel = {
                        isTouchingScope = false
                        touchOrigin = null
                        touchCurrent = null
                        touchDragVector = null
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        touchCurrent = change.position
                        touchDragVector = dragAmount

                        // Invert Y option support
                        val isInvertedY = player?.invertedY == true
                        val ySign = if (isInvertedY) -1.0f else 1.0f

                        // Zoom-adaptive sensitivity: higher magnification gives finer micro-adjustment precision
                        val zoomDamping = 1.0f / currentZoom.pow(0.85f)
                        val breathPrecision = if (isHoldingBreath) 0.55f else 1.0f
                        val panSensitivity = 0.00085f * zoomDamping * aimSensitivityMultiplier * breathPrecision

                        val dx = dragAmount.x * panSensitivity
                        val dy = dragAmount.y * panSensitivity * ySign

                        targetAimX = (targetAimX + dx).coerceIn(0.04f, 0.96f)
                        targetAimY = (targetAimY + dy).coerceIn(0.04f, 0.96f)

                        // Kinetic momentum velocity for inertia coasting
                        aimVelocityX = dx * 0.42f
                        aimVelocityY = dy * 0.42f
                    }
                )
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, _, zoomChange, _ ->
                    if (zoomChange != 1.0f) {
                        currentZoom = (currentZoom * zoomChange).coerceIn(2.0f, maxZoomVal)
                        onScopeZoomChanged()
                    }
                }
            }
    ) {
        // Main World & Scope Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRealisticWorldAndScope(
                canvasSize = size,
                aimX = effectiveAimX,
                aimY = effectiveAimY,
                zoom = currentZoom,
                mission = mission,
                targets = targetsState,
                isThermal = isThermalVision,
                isHoldingBreath = isHoldingBreath,
                illuminatedReticle = illuminatedReticle,
                windReaderUnlocked = windReaderSkill > 0,
                searchlightAngle = searchlightAngle,
                particles = particles,
                activeTracer = activeTracer,
                impactSparks = impactSparks,
                activeExplosions = activeExplosions,
                textMeasurer = textMeasurer
            )

            // Dynamic Holographic Touch-to-Aim Visualizer
            if (isTouchingScope) {
                val cx = size.width / 2f
                val cy = size.height / 2f

                // Central Active Aiming Target Reticle Halo
                drawCircle(
                    color = TacticalTeal.copy(alpha = 0.35f),
                    radius = 28.dp.toPx(),
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.5.dp.toPx())
                )
                drawCircle(
                    color = TacticalAmber.copy(alpha = 0.85f),
                    radius = 4.dp.toPx(),
                    center = Offset(cx, cy)
                )

                // Drag Vector Direction Indicator on Screen
                touchCurrent?.let { currentPos ->
                    touchDragVector?.let { vec ->
                        if (vec.getDistance() > 1.5f) {
                            val vecAngle = atan2(vec.y, vec.x)
                            val arrowLen = (vec.getDistance() * 2.5f).coerceIn(15f, 50f)
                            val endX = cx + cos(vecAngle) * arrowLen
                            val endY = cy + sin(vecAngle) * arrowLen

                            drawLine(
                                color = TacticalAmber.copy(alpha = 0.75f),
                                start = Offset(cx, cy),
                                end = Offset(endX, endY),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            drawCircle(
                                color = TacticalAmber,
                                radius = 3.dp.toPx(),
                                center = Offset(endX, endY)
                            )
                        }
                    }

                    // Finger touch ripple indicator
                    drawCircle(
                        color = TacticalTeal.copy(alpha = 0.25f),
                        radius = 22.dp.toPx(),
                        center = currentPos,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            }
        }

        // Muzzle Flash Overlay
        if (muzzleFlashAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFFFEE88).copy(alpha = muzzleFlashAlpha * 0.45f))
            )
        }

        // Kill-Cam / Hit Feedback Tactical Banner
        if (killCamFeedbackText != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isHitHeadshotBanner) TacticalAmber.copy(alpha = 0.94f)
                        else TacticalRed.copy(alpha = 0.92f)
                    )
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = killCamFeedbackText ?: "",
                        style = TextStyle(
                            color = Color.Black,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                    if (isHitHeadshotBanner) {
                        Text(
                            text = "TIR MORTEL CRITIQUE • CIBLE NEUTRALISÉE",
                            style = TextStyle(
                                color = Color.Black.copy(alpha = 0.85f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }
                }
            }
        }

        // Touch-To-Aim Initial Guidance Banner
        if (showAimGuidanceHint && !isTouchingScope) {
            Surface(
                color = TacticalSurfaceDark.copy(alpha = 0.88f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, TacticalTeal.copy(alpha = 0.6f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 68.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.TouchApp,
                        contentDescription = "Touch to Aim",
                        tint = TacticalTeal,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "GLISSER LE DOIGT POUR VISER • TOUCH & DRAG TO AIM",
                        style = TextStyle(
                            color = TextPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.5.sp
                        )
                    )
                }
            }
        }

        // BOTTOM-LEFT: FPS Telemetry & Micro-Fine Adjustment D-Pad
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .navigationBarsPadding()
                .padding(start = 14.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Live Aim Telemetry readout
            Surface(
                color = TacticalSurfaceDark.copy(alpha = 0.82f),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, TacticalBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (isTouchingScope) TacticalAmber else TacticalTeal)
                    )
                    Text(
                        text = "X: ${String.format("%.1f", actualAimX * 100)}% | Y: ${String.format("%.1f", actualAimY * 100)}%",
                        style = TextStyle(
                            color = if (isTouchingScope) TacticalAmber else TextSecondary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                    if (player?.invertedY == true) {
                        Text(
                            text = "INV-Y",
                            style = TextStyle(
                                color = TacticalTeal,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }
                }
            }

            // Micro-Fine Aim Nudge & Center Controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Micro Up/Down/Left/Right Nudge for Pixel-Perfect Headshots
                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, TacticalBorder)
                ) {
                    Row(modifier = Modifier.padding(2.dp)) {
                        IconButton(
                            onClick = {
                                targetAimX = (targetAimX - 0.005f / currentZoom).coerceIn(0.04f, 0.96f)
                            },
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Nudge Left", tint = TextSecondary, modifier = Modifier.size(14.dp))
                        }
                        IconButton(
                            onClick = {
                                targetAimY = (targetAimY - 0.005f / currentZoom).coerceIn(0.04f, 0.96f)
                            },
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = "Nudge Up", tint = TextSecondary, modifier = Modifier.size(14.dp))
                        }
                        IconButton(
                            onClick = {
                                targetAimY = (targetAimY + 0.005f / currentZoom).coerceIn(0.04f, 0.96f)
                            },
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = "Nudge Down", tint = TextSecondary, modifier = Modifier.size(14.dp))
                        }
                        IconButton(
                            onClick = {
                                targetAimX = (targetAimX + 0.005f / currentZoom).coerceIn(0.04f, 0.96f)
                            },
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(Icons.Default.ArrowForward, contentDescription = "Nudge Right", tint = TextSecondary, modifier = Modifier.size(14.dp))
                        }
                    }
                }

                // Snap-to-Center Quick Button
                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier.clickable {
                        targetAimX = 0.5f
                        targetAimY = 0.5f
                        aimVelocityX = 0f
                        aimVelocityY = 0f
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CenterFocusStrong, contentDescription = "Recenter", tint = TacticalTeal, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "CENTRE",
                            style = TextStyle(
                                color = TacticalTeal,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }
                }
            }
        }

        // LEFT RAIL: Tactical Scope Controls (Zoom, Focus/Breath, Thermal Vision)
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Zoom In/Out Stepper
            Surface(
                color = TacticalSurfaceDark.copy(alpha = 0.88f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, TacticalBorder)
            ) {
                Column(
                    modifier = Modifier.padding(3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconButton(
                        onClick = {
                            currentZoom = (currentZoom + 1.2f).coerceAtMost(maxZoomVal)
                            onScopeZoomChanged()
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("zoom_in_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Zoom In", tint = TacticalAmber, modifier = Modifier.size(18.dp))
                    }

                    Text(
                        text = "${String.format("%.1f", currentZoom)}x",
                        style = TextStyle(
                            color = TacticalAmber,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        ),
                        modifier = Modifier.padding(vertical = 1.dp)
                    )

                    IconButton(
                        onClick = {
                            currentZoom = (currentZoom - 1.2f).coerceAtLeast(2.0f)
                            onScopeZoomChanged()
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("zoom_out_btn")
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Zoom Out", tint = TacticalAmber, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Breath Hold / Focus Button with Meter
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LinearProgressIndicator(
                    progress = { breathMeter },
                    modifier = Modifier
                        .width(60.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = if (breathMeter > 0.3f) TacticalTeal else TacticalRed,
                    trackColor = TacticalSurfaceDark
                )
                Spacer(modifier = Modifier.height(3.dp))
                Button(
                    onClick = { isHoldingBreath = !isHoldingBreath },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isHoldingBreath) TacticalTealDark else TacticalSurfaceDark.copy(alpha = 0.88f)
                    ),
                    border = BorderStroke(1.dp, if (isHoldingBreath) TacticalTeal else TacticalBorder),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp),
                    modifier = Modifier
                        .width(68.dp)
                        .testTag("hold_breath_btn")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = "Focus",
                            tint = if (isHoldingBreath) TacticalTeal else TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isHoldingBreath) "APNÉE" else "FOCUS",
                            style = TextStyle(
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }
                }
            }

            // Thermal Vision Mode Toggle
            Surface(
                color = if (isThermalVision) ThermalGreen.copy(alpha = 0.85f) else TacticalSurfaceDark.copy(alpha = 0.88f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, if (isThermalVision) ThermalGreen else TacticalBorder),
                modifier = Modifier
                    .width(68.dp)
                    .clickable { isThermalVision = !isThermalVision }
                    .testTag("thermal_vision_toggle")
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 5.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Visibility,
                        contentDescription = "Thermal Mode",
                        tint = if (isThermalVision) Color.Black else TextPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (isThermalVision) "THERMIQUE" else "OPTIQUE",
                        style = TextStyle(
                            color = if (isThermalVision) Color.Black else TextSecondary,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            }
        }

        // RIGHT RAIL: Combat & Trigger Controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 16.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Sensitivity & Reticle Light Setting Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Illuminated Reticle Toggle
                Surface(
                    color = if (illuminatedReticle) TacticalRed.copy(alpha = 0.85f) else TacticalSurfaceDark.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (illuminatedReticle) TacticalRed else TacticalBorder),
                    modifier = Modifier.clickable { illuminatedReticle = !illuminatedReticle }
                ) {
                    Icon(
                        Icons.Default.Highlight,
                        contentDescription = "Reticle Light",
                        tint = if (illuminatedReticle) Color.White else TextSecondary,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(16.dp)
                    )
                }

                // Sensitivity selector
                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, TacticalBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        listOf(0.5f to "0.5x", 0.8f to "0.8x", 1.0f to "1.0x", 1.5f to "1.5x", 2.0f to "2.0x").forEach { (sens, label) ->
                            val isSelected = abs(aimSensitivityMultiplier - sens) < 0.05f
                            Surface(
                                color = if (isSelected) TacticalAmber else Color.Transparent,
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.clickable { aimSensitivityMultiplier = sens }
                            ) {
                                Text(
                                    text = label,
                                    style = TextStyle(
                                        color = if (isSelected) Color.Black else TextSecondary,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    ),
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Chambering / Bolt Cycling Status
            if (isChambering) {
                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.95f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, TacticalAmber)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            progress = { boltCycleProgress },
                            color = TacticalAmber,
                            modifier = Modifier.size(12.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "RÉARMEMENT...",
                            style = TextStyle(
                                color = TacticalAmber,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }
                }
            }

            // Main Tactical Trigger Button (Big, Prominent, Ergonomic Right-Thumb access)
            Button(
                onClick = {
                    if (isChambering) return@Button

                    recoilOffset = 30f
                    muzzleFlashAlpha = 1.0f
                    isChambering = true
                    boltCycleProgress = 0f

                    // Play gunshot sound
                    soundEngine.playShotSound(heavy = true)

                    // Calculate Ballistics Hit
                    val (hitZone, hitTarget, isHeadshot) = calculateBallisticsHit(
                        aimX = effectiveAimX,
                        aimY = effectiveAimY,
                        zoom = currentZoom,
                        mission = mission,
                        targets = targetsState
                    )

                    // Spawn Bullet Tracer
                    activeTracer = BulletTracer(
                        startX = 0.5f,
                        startY = 0.8f,
                        targetX = effectiveAimX,
                        targetY = effectiveAimY,
                        hitZone = hitZone,
                        isCritical = isHeadshot
                    )

                    // Target Hit Reactions & Environmental Chain Reactions
                    if (hitZone == HitZone.EXPLOSIVE_BARREL) {
                        soundEngine.playExplosionSound()
                        hitTarget?.let { barrel ->
                            activeExplosions.add(ActiveExplosion(barrel.currentX, barrel.currentY))
                            // Eliminate nearby guards caught in blast radius
                            targetsState.forEach { other ->
                                if (!other.isEliminated && other.type != TargetType.EXPLOSIVE_BARREL) {
                                    val dist = sqrt((other.currentX - barrel.currentX).pow(2) + (other.currentY - barrel.currentY).pow(2))
                                    if (dist < 0.12f) {
                                        other.health = 0
                                        other.isEliminated = true
                                        other.lastHitZone = HitZone.EXPLOSIVE_BARREL
                                    }
                                }
                            }
                        }
                        killCamFeedbackText = "EXPLOSION EN CHAÎNE !"
                        isHitHeadshotBanner = true
                    } else if (hitZone == HitZone.HEAD) {
                        soundEngine.playMaterialImpact(HitMaterial.FLESH)
                        hitTarget?.let { target ->
                            target.lastHitZone = HitZone.HEAD
                            for (i in 0..12) {
                                val ang = Random.nextFloat() * 6.28f
                                val spd = Random.nextFloat() * 120f + 40f
                                impactSparks.add(
                                    ImpactSpark(
                                        x = target.currentX,
                                        y = target.currentY - 0.03f,
                                        vx = cos(ang) * spd,
                                        vy = sin(ang) * spd - 60f,
                                        color = if (isThermalVision) Color(0xFFFF5555) else Color(0xFF990000),
                                        size = Random.nextFloat() * 3.5f + 1.5f
                                    )
                                )
                            }
                        }
                        killCamFeedbackText = "HEADSHOT MORTEL !"
                        isHitHeadshotBanner = true
                    } else if (hitZone == HitZone.CHEST || hitZone == HitZone.LIMB) {
                        soundEngine.playMaterialImpact(HitMaterial.FLESH)
                        hitTarget?.let { target ->
                            target.lastHitZone = hitZone
                            for (i in 0..6) {
                                val ang = Random.nextFloat() * 6.28f
                                val spd = Random.nextFloat() * 80f + 20f
                                impactSparks.add(
                                    ImpactSpark(
                                        x = target.currentX,
                                        y = target.currentY,
                                        vx = cos(ang) * spd,
                                        vy = sin(ang) * spd,
                                        color = if (isThermalVision) Color(0xFFFF8844) else Color(0xFF881111),
                                        size = 2.5f
                                    )
                                )
                            }
                        }
                        killCamFeedbackText = if (hitZone == HitZone.CHEST) "IMPACT CORPOREL" else "TOUCHÉ AU MEMBRE"
                        isHitHeadshotBanner = false
                    } else if (hitZone == HitZone.HOSTAGE_CIVILIAN) {
                        soundEngine.playMaterialImpact(HitMaterial.FLESH)
                        killCamFeedbackText = "ÉCHEC : CIVIL TOUCHÉ !"
                        isHitHeadshotBanner = false
                    } else {
                        soundEngine.playMaterialImpact(HitMaterial.CONCRETE)
                        killCamFeedbackText = "TIR MANQUÉ"
                        isHitHeadshotBanner = false
                        targetsState.forEach { g ->
                            if (!g.isEliminated && !g.isHostage) {
                                g.alertState = TargetAlertState.ALERTED_COMBAT
                                g.isAlerted = true
                                g.posture = TargetPosture.PATROLLING_RIFLE
                            }
                        }
                    }

                    onFireShot(hitZone, hitTarget, isHeadshot, mission.distanceMeters)
                },
                enabled = !isChambering,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isChambering) TacticalSurfaceDark else TacticalRed,
                    disabledContainerColor = TacticalSurfaceDark
                ),
                shape = CircleShape,
                modifier = Modifier
                    .size(72.dp)
                    .testTag("fire_trigger_btn"),
                contentPadding = PaddingValues(0.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.GpsFixed,
                        contentDescription = "Fire",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = if (isChambering) "CYCLE" else "FEU",
                        style = TextStyle(
                            color = Color.White,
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

private fun calculateBallisticsHit(
    aimX: Float,
    aimY: Float,
    zoom: Float,
    mission: MissionIntel,
    targets: List<TacticalTarget>
): Triple<HitZone, TacticalTarget?, Boolean> {
    // Ballistics: Supersonic travel time, wind deflection and gravity drop
    val flightTimeSec = mission.distanceMeters / 950f
    val windDriftX = (mission.windSpeedMps * (if (mission.windDirectionDeg in 45f..135f) 1f else -1f) * 0.00032f * flightTimeSec)
    val bulletDropY = (0.00055f * flightTimeSec * (mission.distanceMeters / 300f))

    val impactX = aimX - windDriftX
    val impactY = aimY + bulletDropY

    for (target in targets) {
        if (target.isEliminated) continue

        val dx = (impactX - target.currentX) * zoom
        val dy = (impactY - target.currentY) * zoom

        // Head hitbox
        val headCenterY = target.currentY - 0.022f
        val headDy = (impactY - headCenterY) * zoom
        val headDistance = sqrt(dx * dx + headDy * headDy)

        if (headDistance < 0.038f) {
            target.health = 0
            target.isEliminated = true
            return if (target.isHostage) {
                Triple(HitZone.HOSTAGE_CIVILIAN, target, true)
            } else if (target.type == TargetType.EXPLOSIVE_BARREL) {
                Triple(HitZone.EXPLOSIVE_BARREL, target, false)
            } else {
                Triple(HitZone.HEAD, target, true)
            }
        }

        // Chest / Body hitbox
        val bodyDistance = sqrt(dx * dx + dy * dy)
        if (bodyDistance < 0.070f) {
            target.health -= 160
            if (target.health <= 0) target.isEliminated = true
            return if (target.isHostage) {
                Triple(HitZone.HOSTAGE_CIVILIAN, target, false)
            } else if (target.type == TargetType.EXPLOSIVE_BARREL) {
                Triple(HitZone.EXPLOSIVE_BARREL, target, false)
            } else {
                Triple(HitZone.CHEST, target, false)
            }
        }

        // Limb hitbox
        if (bodyDistance < 0.105f) {
            target.health -= 85
            if (target.health <= 0) target.isEliminated = true
            return Triple(HitZone.LIMB, target, false)
        }
    }

    return Triple(HitZone.MISS, null, false)
}

// -------------------------------------------------------------
// REALISTIC RENDERING ENGINE (WORLD, SCENERY, CHARACTERS, RETICLE)
// -------------------------------------------------------------
private fun DrawScope.drawRealisticWorldAndScope(
    canvasSize: Size,
    aimX: Float,
    aimY: Float,
    zoom: Float,
    mission: MissionIntel,
    targets: List<TacticalTarget>,
    isThermal: Boolean,
    isHoldingBreath: Boolean,
    illuminatedReticle: Boolean,
    windReaderUnlocked: Boolean,
    searchlightAngle: Float,
    particles: List<ScopeParticle>,
    activeTracer: BulletTracer?,
    impactSparks: List<ImpactSpark>,
    activeExplosions: List<ActiveExplosion>,
    textMeasurer: TextMeasurer
) {
    val w = canvasSize.width
    val h = canvasSize.height
    val centerX = w / 2f
    val centerY = h / 2f
    val scopeRadius = min(w, h) * 0.44f

    val worldOffsetX = (0.5f - aimX) * w * zoom
    val worldOffsetY = (0.5f - aimY) * h * zoom

    // 1. Distant Environment Backdrop (Atmospheric Layers)
    drawBackdropEnvironment(w, h, centerX, centerY, worldOffsetX, worldOffsetY, zoom, mission, isThermal, searchlightAngle)

    // 2. Realistic Characters & Tactical Objects
    targets.forEach { target ->
        val screenX = centerX + worldOffsetX + (target.currentX - 0.5f) * w * zoom
        val screenY = centerY + worldOffsetY + (target.currentY - 0.5f) * h * zoom

        val targetScale = (zoom * (600f / mission.distanceMeters)).coerceIn(1.3f, 4.8f)

        if (target.type == TargetType.EXPLOSIVE_BARREL) {
            drawRealisticExplosiveBarrel(screenX, screenY, targetScale, isThermal, target.isEliminated)
        } else if (target.type == TargetType.SURVEILLANCE_DRONE) {
            drawRealisticDrone(screenX, screenY, targetScale, isThermal, target.animCycle, target.isEliminated)
        } else {
            drawRealisticCharacter(
                screenX = screenX,
                screenY = screenY,
                target = target,
                scale = targetScale,
                isThermal = isThermal,
                isHoldingBreath = isHoldingBreath,
                chapterId = mission.chapterId
            )
        }
    }

    // 3. Active Explosions FX
    activeExplosions.forEach { exp ->
        val expScreenX = centerX + worldOffsetX + (exp.x - 0.5f) * w * zoom
        val expScreenY = centerY + worldOffsetY + (exp.y - 0.5f) * h * zoom
        val curRadius = exp.maxRadius * exp.progress * zoom * 0.8f
        val expAlpha = (1.0f - exp.progress).coerceIn(0f, 1f)

        // Core Fireball
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFFFFF), Color(0xFFFFD54F), Color(0xFFFF5722), Color(0x00212121)),
                center = Offset(expScreenX, expScreenY),
                radius = curRadius
            ),
            radius = curRadius,
            center = Offset(expScreenX, expScreenY),
            alpha = expAlpha
        )
    }

    // 4. Impact Sparks & Blood Bursts
    impactSparks.forEach { spark ->
        val sparkScreenX = centerX + worldOffsetX + (spark.x - 0.5f) * w * zoom
        val sparkScreenY = centerY + worldOffsetY + (spark.y - 0.5f) * h * zoom
        drawCircle(
            color = spark.color.copy(alpha = spark.alpha.coerceIn(0f, 1f)),
            radius = spark.size * zoom * 0.4f,
            center = Offset(sparkScreenX, sparkScreenY)
        )
    }

    // 5. Atmospheric Particles (Rain / Snow / Desert Dust)
    particles.forEach { p ->
        val px = (p.x * w + worldOffsetX * 0.2f) % w
        val py = (p.y * h + worldOffsetY * 0.2f) % h
        val partColor = when (mission.chapterId) {
            4 -> Color(0x99D97706) // Sand
            5 -> Color(0x8893C5FD) // Rain
            6 -> Color(0xCCFFFFFF) // Snow
            else -> Color(0x55FFFFFF) // Dust
        }
        if (mission.chapterId == 5) {
            // Rain streak
            drawLine(
                color = partColor,
                start = Offset(px, py),
                end = Offset(px - 4f, py + 14f),
                strokeWidth = 1.2f.dp.toPx()
            )
        } else {
            drawCircle(
                color = partColor.copy(alpha = p.alpha),
                radius = p.size.dp.toPx(),
                center = Offset(px, py)
            )
        }
    }

    // 6. Bullet Tracer Trail
    activeTracer?.let { tracer ->
        val tracerStartX = centerX
        val tracerStartY = centerY + scopeRadius * 0.5f
        val hitScreenX = centerX + worldOffsetX + (tracer.targetX - 0.5f) * w * zoom
        val hitScreenY = centerY + worldOffsetY + (tracer.targetY - 0.5f) * h * zoom

        val currHeadX = tracerStartX + (hitScreenX - tracerStartX) * tracer.progress
        val currHeadY = tracerStartY + (hitScreenY - tracerStartY) * tracer.progress
        val tailProgress = (tracer.progress - 0.25f).coerceAtLeast(0f)
        val currTailX = tracerStartX + (hitScreenX - tracerStartX) * tailProgress
        val currTailY = tracerStartY + (hitScreenY - tracerStartY) * tailProgress

        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color(0x00FFE082), Color(0xFFFFD54F), Color(0xFFFFFFFF)),
                start = Offset(currTailX, currTailY),
                end = Offset(currHeadX, currHeadY)
            ),
            start = Offset(currTailX, currTailY),
            end = Offset(currHeadX, currHeadY),
            strokeWidth = 3.5.dp.toPx()
        )
    }

    // 7. Optical Scope Vignette & Black Housing
    val scopePath = Path().apply {
        addOval(Rect(centerX - scopeRadius, centerY - scopeRadius, centerX + scopeRadius, centerY + scopeRadius))
    }

    val outerHousingPath = Path().apply {
        addRect(Rect(0f, 0f, w, h))
        op(this, scopePath, PathOperation.Difference)
    }
    drawPath(outerHousingPath, color = Color(0xFF040406))

    // Scope Metal Bezel
    drawCircle(
        brush = Brush.sweepGradient(
            listOf(Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF334155), Color(0xFF1E293B)),
            center = Offset(centerX, centerY)
        ),
        radius = scopeRadius + 6.dp.toPx(),
        center = Offset(centerX, centerY),
        style = Stroke(width = 16.dp.toPx())
    )
    drawCircle(
        color = Color(0xFF020617),
        radius = scopeRadius,
        center = Offset(centerX, centerY),
        style = Stroke(width = 4.dp.toPx())
    )

    // Glass Optical Glare & Lens Reflection
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color.Transparent, Color(0x0E06B6D4), Color(0x18000000), Color(0x35000000)),
            center = Offset(centerX - scopeRadius * 0.35f, centerY - scopeRadius * 0.35f),
            radius = scopeRadius * 1.1f
        ),
        radius = scopeRadius,
        center = Offset(centerX, centerY)
    )

    // 8. Precision Tactical Mil-Dot Reticle
    drawPrecisionReticle(
        centerX = centerX,
        centerY = centerY,
        scopeRadius = scopeRadius,
        isHoldingBreath = isHoldingBreath,
        illuminated = illuminatedReticle,
        windReaderUnlocked = windReaderUnlocked,
        mission = mission,
        textMeasurer = textMeasurer
    )
}

// -------------------------------------------------------------
// REALISTIC CHARACTER RENDERING (MICH Helmet, Tactical Vest, Poses)
// -------------------------------------------------------------
private fun DrawScope.drawRealisticCharacter(
    screenX: Float,
    screenY: Float,
    target: TacticalTarget,
    scale: Float,
    isThermal: Boolean,
    isHoldingBreath: Boolean,
    chapterId: Int
) {
    val isDead = target.isEliminated
    val deathProgress = target.deathFallProgress

    // Base Dimensions
    val unit = scale * 1.8f
    val headRadius = 4.5f * unit
    val torsoWidth = 9.0f * unit
    val torsoHeight = 15.0f * unit
    val legHeight = 14.0f * unit
    val armWidth = 3.2f * unit

    // Color Palette
    val skinColor = if (isThermal) Color(0xFFFF5252) else Color(0xFFD4A373)
    val uniformColor = when {
        isThermal -> Color(0xFFFFB74D)
        target.isHostage -> Color(0xFFE65100) // Hostage prisoner jumpsuit
        target.type == TargetType.HIGH_OFFICER -> Color(0xFF1E293B) // Dark Officer uniform
        chapterId == 4 -> Color(0xFFB49E78) // Desert camo
        chapterId == 6 -> Color(0xFFE2E8F0) // Winter snow camo
        else -> Color(0xFF334155) // Tactical grey/navy
    }
    val vestColor = when {
        isThermal -> Color(0xFFFFD54F)
        target.isHostage -> Color(0xFFCC4400)
        target.type == TargetType.HIGH_OFFICER -> Color(0xFF0F172A)
        else -> Color(0xFF1E293B) // MOLLE plate carrier
    }
    val helmetColor = when {
        isThermal -> Color(0xFFFFE082)
        target.type == TargetType.HIGH_OFFICER -> Color(0xFF991B1B) // Crimson Commander Beret
        chapterId == 4 -> Color(0xFF99815D)
        chapterId == 6 -> Color(0xFFCBD5E1)
        else -> Color(0xFF0F172A)
    }

    withTransform({
        if (isDead) {
            // Realistic Ragdoll Fall Physics
            val fallAngle = if (target.lastHitZone == HitZone.HEAD) 15f * deathProgress else 45f * deathProgress * target.facingDirection
            val dropY = 18f * unit * deathProgress
            translate(screenX, screenY + dropY)
            rotate(fallAngle)
        } else {
            translate(screenX, screenY)
        }
    }) {
        val anim = target.animCycle
        val walkOffset = if (!isDead && target.patrolDistanceX > 0f) sin(anim) * 3f * unit else 0f
        val breatheOffset = if (!isDead) sin(anim * 0.5f) * 0.8f * unit else 0f

        // Ground Shadow
        drawOval(
            color = Color(0x55000000),
            topLeft = Offset(-torsoWidth * 0.8f, torsoHeight * 0.5f + legHeight - 2f * unit),
            size = Size(torsoWidth * 1.6f, 4f * unit)
        )

        // 1. LEGS & BOOTS
        val leftLegAngle = if (!isDead && target.patrolDistanceX > 0f) sin(anim) * 20f else 0f
        val rightLegAngle = if (!isDead && target.patrolDistanceX > 0f) -sin(anim) * 20f else 0f

        // Left Leg
        drawRoundRect(
            color = uniformColor,
            topLeft = Offset(-torsoWidth * 0.38f, torsoHeight * 0.4f),
            size = Size(3.5f * unit, legHeight),
            cornerRadius = CornerRadius(2f * unit)
        )
        // Right Leg
        drawRoundRect(
            color = uniformColor,
            topLeft = Offset(torsoWidth * 0.05f, torsoHeight * 0.4f),
            size = Size(3.5f * unit, legHeight),
            cornerRadius = CornerRadius(2f * unit)
        )

        // Tactical Knee Pads
        if (!target.isHostage) {
            drawRoundRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(-torsoWidth * 0.38f, torsoHeight * 0.4f + legHeight * 0.45f),
                size = Size(3.5f * unit, 3.5f * unit),
                cornerRadius = CornerRadius(1.5f * unit)
            )
            drawRoundRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(torsoWidth * 0.05f, torsoHeight * 0.4f + legHeight * 0.45f),
                size = Size(3.5f * unit, 3.5f * unit),
                cornerRadius = CornerRadius(1.5f * unit)
            )
        }

        // Combat Boots
        drawRoundRect(
            color = Color(0xFF0A0D14),
            topLeft = Offset(-torsoWidth * 0.42f, torsoHeight * 0.4f + legHeight - 2.5f * unit),
            size = Size(4.2f * unit, 3.5f * unit),
            cornerRadius = CornerRadius(1.5f * unit)
        )
        drawRoundRect(
            color = Color(0xFF0A0D14),
            topLeft = Offset(torsoWidth * 0.02f, torsoHeight * 0.4f + legHeight - 2.5f * unit),
            size = Size(4.2f * unit, 3.5f * unit),
            cornerRadius = CornerRadius(1.5f * unit)
        )

        // 2. TORSO & MOLLE TACTICAL VEST
        val torsoY = -torsoHeight * 0.5f + breatheOffset
        drawRoundRect(
            color = uniformColor,
            topLeft = Offset(-torsoWidth * 0.5f, torsoY),
            size = Size(torsoWidth, torsoHeight),
            cornerRadius = CornerRadius(3f * unit)
        )

        // Ballistic Plate Carrier Vest
        if (!target.isHostage) {
            drawRoundRect(
                color = vestColor,
                topLeft = Offset(-torsoWidth * 0.45f, torsoY + 1.5f * unit),
                size = Size(torsoWidth * 0.9f, torsoHeight * 0.75f),
                cornerRadius = CornerRadius(2.5f * unit)
            )
            // MOLLE Mag Pouches (3 pouches on chest)
            for (p in 0..2) {
                drawRoundRect(
                    color = Color(0xFF0B1120),
                    topLeft = Offset(-torsoWidth * 0.38f + p * 2.6f * unit, torsoY + torsoHeight * 0.38f),
                    size = Size(2.2f * unit, 4.5f * unit),
                    cornerRadius = CornerRadius(1f * unit)
                )
            }
            // Comms Radio Antenna
            drawLine(
                color = Color.Black,
                start = Offset(-torsoWidth * 0.35f, torsoY + 2f * unit),
                end = Offset(-torsoWidth * 0.40f, torsoY - 6f * unit),
                strokeWidth = 1.2f * unit
            )
        }

        // 3. ARMS & WEAPON
        if (target.isHostage) {
            // Hostage Hands Bound Behind Back
            drawRoundRect(
                color = skinColor,
                topLeft = Offset(-torsoWidth * 0.25f, torsoY + torsoHeight * 0.45f),
                size = Size(torsoWidth * 0.5f, 3.5f * unit),
                cornerRadius = CornerRadius(1.5f * unit)
            )
            // White Nylon Zip-Tie Flexicuffs
            drawLine(
                color = Color.White,
                start = Offset(-torsoWidth * 0.2f, torsoY + torsoHeight * 0.5f),
                end = Offset(torsoWidth * 0.2f, torsoY + torsoHeight * 0.5f),
                strokeWidth = 2f * unit
            )
        } else {
            // Guard / Officer Rifle in Ready Stance
            val weaponAngle = if (target.alertState == TargetAlertState.ALERTED_COMBAT) -15f else 25f
            val weaponGunColor = if (isThermal) Color(0xFF334155) else Color(0xFF0F172A)

            // Right Arm
            drawRoundRect(
                color = uniformColor,
                topLeft = Offset(torsoWidth * 0.32f, torsoY + 2f * unit),
                size = Size(armWidth, torsoHeight * 0.65f),
                cornerRadius = CornerRadius(1.5f * unit)
            )
            // Left Arm
            drawRoundRect(
                color = uniformColor,
                topLeft = Offset(-torsoWidth * 0.48f, torsoY + 2f * unit),
                size = Size(armWidth, torsoHeight * 0.65f),
                cornerRadius = CornerRadius(1.5f * unit)
            )

            // Tactical Assault Rifle
            val rifleX = if (target.facingDirection > 0) 1.5f * unit else -7f * unit
            drawRoundRect(
                color = weaponGunColor,
                topLeft = Offset(rifleX, torsoY + 4f * unit),
                size = Size(10f * unit, 2.8f * unit),
                cornerRadius = CornerRadius(1f * unit)
            )
            // Rifle Barrel
            drawLine(
                color = Color.Black,
                start = Offset(rifleX + 10f * unit, torsoY + 5.2f * unit),
                end = Offset(rifleX + 15f * unit, torsoY + 5.2f * unit),
                strokeWidth = 1.6f * unit
            )
            // Magazine Box
            drawRect(
                color = Color.DarkGray,
                topLeft = Offset(rifleX + 5f * unit, torsoY + 6.8f * unit),
                size = Size(2.2f * unit, 3.5f * unit)
            )
        }

        // 4. HEAD & TACTICAL HELMET
        val headY = torsoY - headRadius * 1.1f
        // Neck
        drawRect(
            color = skinColor,
            topLeft = Offset(-2.2f * unit, headY + headRadius * 0.6f),
            size = Size(4.4f * unit, 3.5f * unit)
        )

        // Head Base
        drawCircle(
            color = skinColor,
            radius = headRadius,
            center = Offset(0f, headY)
        )

        // Balaclava / Mask / Eyes
        if (!target.isHostage && target.type != TargetType.HIGH_OFFICER) {
            // Dark Balaclava Mask
            drawCircle(
                color = Color(0xFF1E293B),
                radius = headRadius * 0.95f,
                center = Offset(0f, headY)
            )
            // Eye Slit Skin
            drawRoundRect(
                color = skinColor,
                topLeft = Offset(-3f * unit, headY - 1.5f * unit),
                size = Size(6f * unit, 2.5f * unit),
                cornerRadius = CornerRadius(1f * unit)
            )
        }

        // Helmet or Beret
        if (target.type == TargetType.HIGH_OFFICER) {
            // Red Officer Beret with Gold Emblem
            drawArc(
                color = helmetColor,
                startAngle = 170f,
                sweepAngle = 200f,
                useCenter = true,
                topLeft = Offset(-headRadius * 1.25f, headY - headRadius * 1.4f),
                size = Size(headRadius * 2.5f, headRadius * 2.0f)
            )
            // Gold Beret Crest
            drawCircle(
                color = Color(0xFFFFD700),
                radius = 1.6f * unit,
                center = Offset(-headRadius * 0.4f, headY - headRadius * 0.6f)
            )
            // Aviator Sunglasses
            drawRoundRect(
                color = Color(0xFF111827),
                topLeft = Offset(-3.5f * unit, headY - 1.8f * unit),
                size = Size(7f * unit, 2.6f * unit),
                cornerRadius = CornerRadius(1.2f * unit)
            )
        } else if (target.isHostage) {
            // Hostage Blindfold
            drawRect(
                color = Color(0xFF111827),
                topLeft = Offset(-headRadius * 0.9f, headY - 1.8f * unit),
                size = Size(headRadius * 1.8f, 3.2f * unit)
            )
        } else {
            // MICH Ballistic Tactical Helmet
            drawArc(
                color = helmetColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(-headRadius * 1.15f, headY - headRadius * 1.25f),
                size = Size(headRadius * 2.3f, headRadius * 2.1f)
            )
            // NVG Forehead Mount Shroud
            drawRoundRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(-1.8f * unit, headY - headRadius * 1.1f),
                size = Size(3.6f * unit, 2.8f * unit),
                cornerRadius = CornerRadius(0.8f * unit)
            )
            // Helmet Chin Strap
            drawLine(
                color = Color(0xFF0F172A),
                start = Offset(-headRadius * 0.9f, headY),
                end = Offset(0f, headY + headRadius * 0.9f),
                strokeWidth = 1.2f * unit
            )
            drawLine(
                color = Color(0xFF0F172A),
                start = Offset(headRadius * 0.9f, headY),
                end = Offset(0f, headY + headRadius * 0.9f),
                strokeWidth = 1.2f * unit
            )
        }

        // Alert Indicator Beacon
        if (target.alertState == TargetAlertState.ALERTED_COMBAT && !isDead) {
            drawCircle(
                color = Color.Red,
                radius = 4f * unit,
                center = Offset(0f, headY - headRadius * 2.2f)
            )
            drawLine(
                color = Color.White,
                start = Offset(0f, headY - headRadius * 2.8f),
                end = Offset(0f, headY - headRadius * 2.0f),
                strokeWidth = 2f * unit
            )
            drawCircle(
                color = Color.White,
                radius = 0.9f * unit,
                center = Offset(0f, headY - headRadius * 1.6f)
            )
        }

        // Tactical Target Outline Marker for Primary Targets
        if (target.isPrimaryTarget && !isDead) {
            drawCircle(
                color = TacticalAmber,
                radius = torsoHeight * 0.95f,
                center = Offset(0f, 0f),
                style = Stroke(
                    width = 1.4f * unit,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f * unit, 8f * unit), 0f)
                )
            )
        }
    }
}

// -------------------------------------------------------------
// REALISTIC EXPLOSIVE BARREL
// -------------------------------------------------------------
private fun DrawScope.drawRealisticExplosiveBarrel(
    screenX: Float,
    screenY: Float,
    scale: Float,
    isThermal: Boolean,
    isEliminated: Boolean
) {
    if (isEliminated) return

    val unit = scale * 1.8f
    val barrelWidth = 9f * unit
    val barrelHeight = 14f * unit

    val barrelColor = if (isThermal) Color(0xFFFF3333) else Color(0xFFDC2626)
    val rimColor = if (isThermal) Color(0xFFFF9999) else Color(0xFF991B1B)

    // Barrel Body (Metallic Gradient Shading)
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(rimColor, barrelColor, Color(0xFFFF6B6B), rimColor),
            startX = screenX - barrelWidth / 2,
            endX = screenX + barrelWidth / 2
        ),
        topLeft = Offset(screenX - barrelWidth / 2, screenY - barrelHeight / 2),
        size = Size(barrelWidth, barrelHeight),
        cornerRadius = CornerRadius(2f * unit)
    )

    // Stamped Structural Ribs (3 horizontal metallic rings)
    for (i in 1..3) {
        val ringY = screenY - barrelHeight / 2 + i * (barrelHeight / 4)
        drawLine(
            color = rimColor,
            start = Offset(screenX - barrelWidth / 2, ringY),
            end = Offset(screenX + barrelWidth / 2, ringY),
            strokeWidth = 1.8f * unit
        )
    }

    // Hazard Diamond Sign (Class 3 Flammable Symbol)
    val hazardPath = Path().apply {
        moveTo(screenX, screenY - 2.5f * unit)
        lineTo(screenX + 3f * unit, screenY)
        lineTo(screenX, screenY + 2.5f * unit)
        lineTo(screenX - 3f * unit, screenY)
        close()
    }
    drawPath(hazardPath, color = Color.White)
    drawCircle(color = Color.Black, radius = 1.2f * unit, center = Offset(screenX, screenY))
}

// -------------------------------------------------------------
// REALISTIC SURVEILLANCE DRONE
// -------------------------------------------------------------
private fun DrawScope.drawRealisticDrone(
    screenX: Float,
    screenY: Float,
    scale: Float,
    isThermal: Boolean,
    animCycle: Float,
    isEliminated: Boolean
) {
    if (isEliminated) return

    val unit = scale * 1.8f
    val bodyRadius = 5f * unit
    val armSpan = 14f * unit

    // Carbon fiber X-Arms
    drawLine(
        color = Color(0xFF1E293B),
        start = Offset(screenX - armSpan, screenY - armSpan * 0.6f),
        end = Offset(screenX + armSpan, screenY + armSpan * 0.6f),
        strokeWidth = 2.2f * unit
    )
    drawLine(
        color = Color(0xFF1E293B),
        start = Offset(screenX - armSpan, screenY + armSpan * 0.6f),
        end = Offset(screenX + armSpan, screenY - armSpan * 0.6f),
        strokeWidth = 2.2f * unit
    )

    // 4 Spinning Rotor Blades with motion blur
    val rotorCenters = listOf(
        Offset(screenX - armSpan, screenY - armSpan * 0.6f),
        Offset(screenX + armSpan, screenY - armSpan * 0.6f),
        Offset(screenX - armSpan, screenY + armSpan * 0.6f),
        Offset(screenX + armSpan, screenY + armSpan * 0.6f)
    )

    rotorCenters.forEachIndexed { idx, center ->
        // Spinning blade oval
        drawOval(
            color = Color(0x6694A3B8),
            topLeft = Offset(center.x - 6f * unit, center.y - 1.8f * unit),
            size = Size(12f * unit, 3.6f * unit)
        )
        // Rotor Motor Hub
        drawCircle(color = Color(0xFF0F172A), radius = 1.8f * unit, center = center)
        // Nav LED (Red on left, Green on right)
        val ledColor = if (idx % 2 == 0) Color.Red else Color.Green
        drawCircle(color = ledColor, radius = 1.2f * unit, center = center)
    }

    // Drone Central Chassis Body
    drawCircle(
        color = if (isThermal) Color(0xFFFFB74D) else Color(0xFF0F172A),
        radius = bodyRadius,
        center = Offset(screenX, screenY)
    )

    // Sensor Camera Eye
    drawCircle(
        color = if (isThermal) Color(0xFFFF3333) else Color(0xFF06B6D4),
        radius = 2.2f * unit,
        center = Offset(screenX, screenY + 1.2f * unit)
    )
}

// -------------------------------------------------------------
// ENVIRONMENT BACKDROP (CHAPTER THEMES & ARCHITECTURE)
// -------------------------------------------------------------
private fun DrawScope.drawBackdropEnvironment(
    w: Float,
    h: Float,
    centerX: Float,
    centerY: Float,
    worldOffsetX: Float,
    worldOffsetY: Float,
    zoom: Float,
    mission: MissionIntel,
    isThermal: Boolean,
    searchlightAngle: Float
) {
    val horizonY = centerY + worldOffsetY * 0.35f

    // 1. Dynamic Sky Gradients
    val skyBrush = when (mission.chapterId) {
        1 -> Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF334155))) // Training twilight
        2 -> Brush.verticalGradient(listOf(Color(0xFF020617), Color(0xFF0F172A), Color(0xFF1E1B4B))) // Urban midnight
        3 -> Brush.verticalGradient(listOf(Color(0xFF0A0F1D), Color(0xFF1E293B), Color(0xFF0F172A))) // Mountain base
        4 -> Brush.verticalGradient(listOf(Color(0xFF451A03), Color(0xFF78350F), Color(0xFFB45309))) // Desert sandstorm
        5 -> Brush.verticalGradient(listOf(Color(0xFF030712), Color(0xFF0F172A), Color(0xFF1F2937))) // Port stormy rain
        else -> Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF334155), Color(0xFFCBD5E1))) // Snow fortress
    }
    drawRect(brush = skyBrush)

    // 2. Far Skyline & Mountains
    val skylineColor = if (isThermal) Color(0xFF064E3B) else Color(0xFF090D16)
    for (i in 0..14) {
        val bldgX = centerX + worldOffsetX * 0.35f + (i - 7) * (w * 0.24f * zoom)
        val bldgW = w * 0.20f * zoom
        val bldgH = (h * (0.35f + ((i * 43) % 28) / 100f)) * zoom
        drawRect(
            color = skylineColor,
            topLeft = Offset(bldgX, horizonY - bldgH),
            size = Size(bldgW, bldgH + h)
        )

        // Realistic Illuminated Windows
        if (mission.chapterId == 2 || mission.chapterId == 5) {
            val winCol = if (isThermal) ThermalYellow.copy(alpha = 0.7f) else Color(0x88FDE047)
            for (row in 1..8) {
                for (col in 1..4) {
                    if ((i + row + col) % 3 != 0) {
                        drawRect(
                            color = winCol,
                            topLeft = Offset(bldgX + col * (bldgW / 5), horizonY - bldgH + row * 18.dp.toPx() * zoom * 0.3f),
                            size = Size(4.dp.toPx() * zoom * 0.3f, 6.dp.toPx() * zoom * 0.3f)
                        )
                    }
                }
            }
        }
    }

    // 3. Midground Tactical Facilities & Watchtowers
    val facilityColor = if (isThermal) Color(0xFF065F46) else Color(0xFF172033)
    val concreteColor = if (isThermal) Color(0xFF047857) else Color(0xFF1E293B)

    for (i in 0..5) {
        val platX = centerX + worldOffsetX + (i - 2.5f) * (w * 0.42f * zoom)
        val platY = centerY + worldOffsetY + (h * 0.08f)
        val platW = w * 0.36f * zoom
        val platH = h * 0.6f

        // Concrete Platform
        drawRect(
            color = concreteColor,
            topLeft = Offset(platX, platY),
            size = Size(platW, platH)
        )

        // Steel Guard Railings
        drawLine(
            color = if (isThermal) ThermalGreen else Color(0xFF475569),
            start = Offset(platX, platY),
            end = Offset(platX + platW, platY),
            strokeWidth = 3.5.dp.toPx()
        )
        // Railing vertical posts
        for (p in 0..6) {
            val postX = platX + p * (platW / 6)
            drawLine(
                color = if (isThermal) ThermalGreen else Color(0xFF475569),
                start = Offset(postX, platY),
                end = Offset(postX, platY + 12.dp.toPx()),
                strokeWidth = 2.dp.toPx()
            )
        }
    }

    // 4. Watchtower & Volumetric Sweeping Searchlight
    if (mission.chapterId == 1 || mission.chapterId == 3) {
        val towerX = centerX + worldOffsetX * 0.8f + w * 0.25f * zoom
        val towerY = centerY + worldOffsetY - h * 0.05f

        // Tower Timber / Steel Truss Pillars
        drawLine(color = Color(0xFF0F172A), start = Offset(towerX - 25.dp.toPx(), towerY), end = Offset(towerX - 40.dp.toPx(), towerY + 180.dp.toPx()), strokeWidth = 5.dp.toPx())
        drawLine(color = Color(0xFF0F172A), start = Offset(towerX + 25.dp.toPx(), towerY), end = Offset(towerX + 40.dp.toPx(), towerY + 180.dp.toPx()), strokeWidth = 5.dp.toPx())

        // Searchlight Spotlight Beam
        withTransform({
            translate(towerX, towerY)
            rotate(searchlightAngle)
        }) {
            val lightPath = Path().apply {
                moveTo(0f, 0f)
                lineTo(-140f * zoom, 400f * zoom)
                lineTo(140f * zoom, 400f * zoom)
                close()
            }
            drawPath(
                lightPath,
                brush = Brush.verticalGradient(
                    listOf(Color(0x77FDE047), Color(0x33FDE047), Color.Transparent),
                    startY = 0f,
                    endY = 400f * zoom
                )
            )
        }
    }
}

// -------------------------------------------------------------
// PRECISION MIL-DOT OPTICAL RETICLE
// -------------------------------------------------------------
private fun DrawScope.drawPrecisionReticle(
    centerX: Float,
    centerY: Float,
    scopeRadius: Float,
    isHoldingBreath: Boolean,
    illuminated: Boolean,
    windReaderUnlocked: Boolean,
    mission: MissionIntel,
    textMeasurer: TextMeasurer
) {
    val reticleColor = when {
        illuminated -> Color(0xFFFF2222)
        isHoldingBreath -> TacticalTeal
        else -> Color(0xDD0F172A)
    }

    val tickColor = when {
        illuminated -> Color(0xFFFF5555)
        isHoldingBreath -> TacticalTeal.copy(alpha = 0.85f)
        else -> Color(0xBB334155)
    }

    // Main Crosshairs
    drawLine(
        color = reticleColor,
        start = Offset(centerX - scopeRadius + 24f, centerY),
        end = Offset(centerX + scopeRadius - 24f, centerY),
        strokeWidth = 2.dp.toPx()
    )
    drawLine(
        color = reticleColor,
        start = Offset(centerX, centerY - scopeRadius + 24f),
        end = Offset(centerX, centerY + scopeRadius - 24f),
        strokeWidth = 2.dp.toPx()
    )

    // Mil-Dot Sub-Tensions & Elevation Holdover Grid
    val milSpacing = 22.dp.toPx()
    for (i in 1..8) {
        val yPos = centerY + i * milSpacing
        if (yPos < centerY + scopeRadius - 30f) {
            val tickLen = if (i % 2 == 0) 20.dp.toPx() else 10.dp.toPx()
            drawLine(
                color = tickColor,
                start = Offset(centerX - tickLen / 2, yPos),
                end = Offset(centerX + tickLen / 2, yPos),
                strokeWidth = 1.5.dp.toPx()
            )
            // Number markings on even mils
            if (i % 2 == 0) {
                drawText(
                    textMeasurer = textMeasurer,
                    text = "${i * 2}",
                    topLeft = Offset(centerX + tickLen / 2 + 4.dp.toPx(), yPos - 6.dp.toPx()),
                    style = TextStyle(color = tickColor, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                )
            }
        }

        // Horizontal Windage Hashes
        val xRight = centerX + i * milSpacing
        val xLeft = centerX - i * milSpacing
        if (xRight < centerX + scopeRadius - 30f) {
            drawLine(color = tickColor, start = Offset(xRight, centerY - 5.dp.toPx()), end = Offset(xRight, centerY + 5.dp.toPx()), strokeWidth = 1.5.dp.toPx())
            drawLine(color = tickColor, start = Offset(xLeft, centerY - 5.dp.toPx()), end = Offset(xLeft, centerY + 5.dp.toPx()), strokeWidth = 1.5.dp.toPx())
        }
    }

    // Center Red Dot
    drawCircle(
        color = if (illuminated) Color.Red else (if (isHoldingBreath) TacticalTeal else Color.Red),
        radius = 2.8.dp.toPx(),
        center = Offset(centerX, centerY)
    )

    // Wind Reader Live Compensation Indicator
    if (windReaderUnlocked) {
        val windDriftPix = (mission.windSpeedMps * (if (mission.windDirectionDeg in 45f..135f) 1f else -1f) * 11.5f)
        val bulletDropPix = (mission.distanceMeters / 400f * 13.5f)
        drawCircle(
            color = TacticalAmber,
            radius = 4.dp.toPx(),
            center = Offset(centerX + windDriftPix, centerY + bulletDropPix),
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}
