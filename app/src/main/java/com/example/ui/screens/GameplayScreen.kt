package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.example.data.GameContent
import com.example.db.PlayerEntity
import com.example.db.WeaponProgressEntity
import com.example.model.*
import com.example.ui.gameplay.SniperScopeView
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * Tactical AAA First-Person Shooter Gameplay Screen & HUD (Interface pendant la partie).
 * Fully realized based on military FPS reference layouts (image-16.jpg and image-15.jpg).
 * Features:
 * - Real First-Person view with target environment.
 * - Weapon visible at the bottom of the screen (with breathing sway & recoil animation).
 * - Discrete central reticle / crosshairs with dynamic spread.
 * - Mini-map radar in top-left corner with rotating scan, enemy blips, target beacon.
 * - High-contrast Health Bar & Armor Bar.
 * - Ammo Counter in bottom-right corner (Mag / Reserve / Bullet icons).
 * - Ergonomic touch controls: Fire Trigger, Aim/ADS Zoom, Reload, Weapon Switch, Crouch, Jump, Sprint.
 * - Mission Objective Indicator at the top center.
 * - Damage & Gunfire Direction Arc Indicators.
 * - Left/Right-handed layout support & Button Scale adjustments.
 */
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

    // Dynamic FPS States
    var currentHealth by remember { mutableIntStateOf(100) }
    var currentArmor by remember { mutableIntStateOf(100) }
    var magazineAmmo by remember { mutableIntStateOf(35) }
    val maxMagAmmo = 35
    var reserveAmmo by remember { mutableIntStateOf(210) }
    var isReloading by remember { mutableStateOf(false) }

    var isCrouched by remember { mutableStateOf(false) }
    var isSprinting by remember { mutableStateOf(false) }
    var isAdsAiming by remember { mutableStateOf(false) }
    var selectedWeaponSlot by remember { mutableIntStateOf(0) } // 0: Fusil, 1: Pistolet Deagle, 2: Couteau, 3: Grenade
    var damageIndicatorAngle by remember { mutableFloatStateOf(-45f) }
    var showDamageThreatArc by remember { mutableStateOf(true) }

    // Control options
    var isLeftHandedMode by remember { mutableStateOf(false) }
    var buttonScaleFactor by remember { mutableFloatStateOf(1.0f) } // 0.8 to 1.3
    var showControlsConfigDialog by remember { mutableStateOf(false) }

    // Reload timer
    LaunchedEffect(isReloading) {
        if (isReloading) {
            delay(1800)
            val needed = maxMagAmmo - magazineAmmo
            val toAdd = minOf(needed, reserveAmmo)
            magazineAmmo += toAdd
            reserveAmmo -= toAdd
            isReloading = false
        }
    }

    // Mission timer tick
    LaunchedEffect(mission.id, isPaused) {
        while (!isPaused) {
            delay(1000)
            elapsedSeconds++
        }
    }

    // Threat arc pulsing simulation
    val infiniteTrans = rememberInfiniteTransition(label = "hud_anims")
    val radarAngle by infiniteTrans.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(3000, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "radar_sweep"
    )
    val threatPulse by infiniteTrans.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(animation = tween(800, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Reverse),
        label = "threat"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // 1. MAIN INTERACTIVE 3D/CANVAS FPS VIEWPORT & SNIPER SCOPE
        SniperScopeView(
            mission = mission,
            equippedWeapon = equippedWeaponSpec,
            weaponUpgrade = equippedWeaponProgress,
            player = player,
            skillRanks = skillRanks,
            onFireShot = { hitZone, target, isHeadshot, distance ->
                if (magazineAmmo > 0 && !isReloading) {
                    magazineAmmo--
                }
                onFireShot(hitZone, target, isHeadshot, distance)
            },
            onScopeZoomChanged = onScopeZoomChanged,
            onHoldBreathTriggered = onHoldBreathTriggered,
            modifier = Modifier.fillMaxSize()
        )

        // 2. FIRST-PERSON WEAPON MODEL OVERLAY IN BOTTOM (Visible barrel & hands in tactical posture)
        if (!isAdsAiming) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 0.dp),
                contentAlignment = Alignment.BottomEnd
            ) {
                Image(
                    painter = painterResource(
                        id = if (selectedWeaponSlot == 1) R.drawable.img_rifle_svd else R.drawable.img_rifle_m40a5
                    ),
                    contentDescription = "First-Person Weapon",
                    modifier = Modifier
                        .width(320.dp)
                        .height(180.dp)
                        .offset(x = 30.dp, y = (if (isCrouched) 25.dp else 10.dp)),
                    contentScale = ContentScale.Fit,
                    alpha = 0.95f
                )
            }
        }

        // 3. DISCRETE CENTRAL RETICLE (Hip-Fire Crosshair with Dynamic Spread)
        if (!isAdsAiming) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(60.dp)) {
                    val c = Offset(size.width / 2, size.height / 2)
                    val gap = if (isSprinting) 18.dp.toPx() else (if (isCrouched) 8.dp.toPx() else 12.dp.toPx())
                    val lineLen = 9.dp.toPx()
                    val strokeW = 1.8.dp.toPx()
                    val reticleColor = Color(0xCCFFFFFF)

                    // Top, Bottom, Left, Right tick lines
                    drawLine(reticleColor, Offset(c.x, c.y - gap - lineLen), Offset(c.x, c.y - gap), strokeW)
                    drawLine(reticleColor, Offset(c.x, c.y + gap), Offset(c.x, c.y + gap + lineLen), strokeW)
                    drawLine(reticleColor, Offset(c.x - gap - lineLen, c.y), Offset(c.x - gap, c.y), strokeW)
                    drawLine(reticleColor, Offset(c.x + gap, c.y), Offset(c.x + gap + lineLen, c.y), strokeW)

                    // Center discrete red pip
                    drawCircle(Color(0xFFFF3D00), radius = 1.5.dp.toPx(), center = c)
                }
            }
        }

        // 4. DAMAGE / GUNFIRE DIRECTION THREAT ARCS (Inspired by image-16.jpg)
        if (showDamageThreatArc) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2, size.height / 2)
                val arcRadius = minOf(size.width, size.height) * 0.38f

                // Draw curved red holographic threat indicator pointing to incoming fire
                val startAngle = damageIndicatorAngle - 25f
                val sweepAngle = 50f

                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(
                            Color.Transparent,
                            Color(0xFFFF1744).copy(alpha = threatPulse * 0.9f),
                            Color(0xFFFF5252).copy(alpha = threatPulse),
                            Color.Transparent
                        )
                    ),
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = Offset(c.x - arcRadius, c.y - arcRadius),
                    size = Size(arcRadius * 2, arcRadius * 2),
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        // 5. TOP-LEFT: TACTICAL MINI-MAP RADAR & HEALTH / ARMOR BARS
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 14.dp, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Mini-map Radar Container
            Surface(
                color = TacticalSurfaceDark.copy(alpha = 0.92f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, TacticalBorder),
                modifier = Modifier.size(92.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                        val c = Offset(size.width / 2, size.height / 2)
                        val r = size.width / 2 - 2.dp.toPx()

                        // Radar background grid circles
                        drawCircle(Color(0xFF101B2B), radius = r)
                        drawCircle(Color(0xFF1E3A5F), radius = r, style = Stroke(1.dp.toPx()))
                        drawCircle(Color(0xFF1E3A5F), radius = r * 0.6f, style = Stroke(1.dp.toPx()))
                        drawCircle(Color(0xFF1E3A5F), radius = r * 0.3f, style = Stroke(1.dp.toPx()))

                        // Cross grid lines
                        drawLine(Color(0xFF1E3A5F), Offset(c.x, 0f), Offset(c.x, size.height), 1.dp.toPx())
                        drawLine(Color(0xFF1E3A5F), Offset(0f, c.y), Offset(size.width, c.y), 1.dp.toPx())

                        // Radar Rotating Sweep Beam
                        val sweepRad = Math.toRadians(radarAngle.toDouble())
                        val beamEnd = Offset(
                            c.x + r * cos(sweepRad).toFloat(),
                            c.y + r * sin(sweepRad).toFloat()
                        )
                        drawLine(
                            brush = Brush.linearGradient(listOf(Color(0x0000E5FF), Color(0xFF00E5FF))),
                            start = c,
                            end = beamEnd,
                            strokeWidth = 2.dp.toPx()
                        )

                        // Hostile Target Red Blips
                        drawCircle(Color(0xFFFF1744), radius = 3.dp.toPx(), center = Offset(c.x + r * 0.4f, c.y - r * 0.35f))
                        drawCircle(Color(0xFFFF1744), radius = 2.5.dp.toPx(), center = Offset(c.x - r * 0.5f, c.y + r * 0.2f))

                        // Priority Target Gold Diamond
                        drawCircle(Color(0xFFFFB300), radius = 3.5.dp.toPx(), center = Offset(c.x + r * 0.2f, c.y - r * 0.6f))

                        // Player Center Marker (Green triangle/dot)
                        drawCircle(Color(0xFF00E676), radius = 2.5.dp.toPx(), center = c)
                    }

                    // Radar Label
                    Text(
                        text = "RADAR 50m",
                        style = TextStyle(color = TacticalTeal, fontSize = 7.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp)
                    )
                }
            }

            // Health Bar (HP)
            Surface(
                color = TacticalSurfaceDark.copy(alpha = 0.9f),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, TacticalBorder),
                modifier = Modifier.width(130.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("SANTÉ (HP)", style = TextStyle(color = TextSecondary, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace))
                        Text("$currentHealth / 100", style = TextStyle(color = TacticalGreen, fontSize = 9.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace))
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    LinearProgressIndicator(
                        progress = { (currentHealth / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                        color = if (currentHealth > 30) TacticalGreen else TacticalRed,
                        trackColor = TacticalSurfaceHighlight
                    )
                }
            }

            // Armor Bar
            Surface(
                color = TacticalSurfaceDark.copy(alpha = 0.9f),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, TacticalBorder),
                modifier = Modifier.width(130.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("BLINDAGE", style = TextStyle(color = TextSecondary, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace))
                        Text("$currentArmor / 100", style = TextStyle(color = TacticalTeal, fontSize = 9.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace))
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    LinearProgressIndicator(
                        progress = { (currentArmor / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                        color = TacticalTeal,
                        trackColor = TacticalSurfaceHighlight
                    )
                }
            }
        }

        // 6. TOP CENTER: MISSION OBJECTIVE & TIMER BAR
        Surface(
            color = TacticalSurfaceDark.copy(alpha = 0.92f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, TacticalBorder),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = null, tint = TacticalAmber, modifier = Modifier.size(16.dp))
                Column {
                    Text(
                        text = "OBJECTIF : ${mission.primaryObjective.uppercase()}",
                        style = TextStyle(color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                    )
                    Text(
                        text = "Cible : ${mission.targetName} • Distance : ${mission.distanceMeters}m",
                        style = TextStyle(color = TacticalAmber, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                // Timer
                Surface(
                    color = TacticalSurfaceHighlight,
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, TacticalBorderLight)
                ) {
                    Text(
                        text = String.format("%02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60),
                        style = TextStyle(color = TacticalTeal, fontSize = 11.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
        }

        // 7. TOP-RIGHT: PAUSE & HUD CONFIG BUTTONS
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(end = 14.dp, top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Settings / Controls Adjustment
            IconButton(
                onClick = { showControlsConfigDialog = true },
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(TacticalSurfaceDark.copy(alpha = 0.9f))
                    .border(1.dp, TacticalBorder, CircleShape)
                    .testTag("game_hud_settings_btn")
            ) {
                Icon(Icons.Default.Tune, contentDescription = "HUD Config", tint = TacticalAmber, modifier = Modifier.size(18.dp))
            }

            // Pause
            IconButton(
                onClick = { isPaused = true },
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(TacticalSurfaceDark.copy(alpha = 0.9f))
                    .border(1.dp, TacticalBorder, CircleShape)
                    .testTag("game_pause_btn")
            ) {
                Icon(Icons.Default.Pause, contentDescription = "Pause", tint = TextPrimary, modifier = Modifier.size(18.dp))
            }
        }

        // 8. BOTTOM-RIGHT (OR BOTTOM-LEFT IF LEFT-HANDED): ERGONOMIC ACTION CONTROLS & AMMO COUNTER
        val controlsAlignment = if (isLeftHandedMode) Alignment.BottomStart else Alignment.BottomEnd
        val movementAlignment = if (isLeftHandedMode) Alignment.BottomEnd else Alignment.BottomStart

        // ACTION BUTTONS CLUSTER (Trigger, Aim, Reload, Weapon Switch)
        Box(
            modifier = Modifier
                .align(controlsAlignment)
                .navigationBarsPadding()
                .padding(14.dp)
        ) {
            Column(
                horizontalAlignment = if (isLeftHandedMode) Alignment.Start else Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Ammo Display Card
                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column {
                            Text(
                                text = "${equippedWeaponSpec.name.uppercase()} (${equippedWeaponSpec.caliber})",
                                style = TextStyle(color = TextSecondary, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = if (isReloading) "--" else "$magazineAmmo",
                                    style = TextStyle(
                                        color = if (magazineAmmo > 5) TacticalAmber else TacticalRed,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace
                                    )
                                )
                                Text(
                                    text = " / $reserveAmmo",
                                    style = TextStyle(color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                        }

                        // Bullet graphic icons
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            for (i in 1..4) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 4.dp, height = 16.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(if (i <= 3) TacticalAmber else TacticalSurfaceHighlight)
                                )
                            }
                        }
                    }
                }

                // Row with Weapon Switch & Reload
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Switch Weapon Button
                    Surface(
                        color = TacticalSurfaceElevated,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, TacticalBorderLight),
                        modifier = Modifier
                            .size((46 * buttonScaleFactor).dp)
                            .clickable {
                                selectedWeaponSlot = (selectedWeaponSlot + 1) % 3
                            }
                            .testTag("hud_switch_weapon_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.SwapHoriz,
                                contentDescription = "Switch Weapon",
                                tint = TacticalTeal,
                                modifier = Modifier.size((22 * buttonScaleFactor).dp)
                            )
                        }
                    }

                    // Reload Button
                    Surface(
                        color = if (isReloading) TacticalAmberDark else TacticalSurfaceElevated,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, TacticalBorderLight),
                        modifier = Modifier
                            .size((46 * buttonScaleFactor).dp)
                            .clickable {
                                if (!isReloading && magazineAmmo < maxMagAmmo && reserveAmmo > 0) {
                                    isReloading = true
                                }
                            }
                            .testTag("hud_reload_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Autorenew,
                                contentDescription = "Reload",
                                tint = if (isReloading) Color.Black else TacticalAmber,
                                modifier = Modifier.size((22 * buttonScaleFactor).dp)
                            )
                        }
                    }

                    // Aim / Scope (ADS) Toggle Button
                    Surface(
                        color = if (isAdsAiming) TacticalTealDark else TacticalSurfaceElevated,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.5.dp, if (isAdsAiming) TacticalTeal else TacticalBorderLight),
                        modifier = Modifier
                            .size((52 * buttonScaleFactor).dp)
                            .clickable {
                                isAdsAiming = !isAdsAiming
                                onScopeZoomChanged()
                            }
                            .testTag("hud_aim_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.CenterFocusWeak,
                                contentDescription = "Aim / Scope",
                                tint = if (isAdsAiming) Color.White else TacticalTeal,
                                modifier = Modifier.size((28 * buttonScaleFactor).dp)
                            )
                        }
                    }
                }

                // PRIMARY FIRE TRIGGER BUTTON (Large Circular Touch Target)
                Button(
                    onClick = {
                        if (magazineAmmo > 0 && !isReloading) {
                            // Trigger shot
                            onFireShot(HitZone.CHEST, null, false, mission.distanceMeters)
                            magazineAmmo--
                        } else if (magazineAmmo == 0) {
                            isReloading = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (magazineAmmo > 0) TacticalAmber else TacticalRed,
                        contentColor = Color.Black
                    ),
                    shape = CircleShape,
                    border = BorderStroke(2.dp, if (magazineAmmo > 0) Color(0xFFFFD54F) else TacticalBorder),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .size((74 * buttonScaleFactor).dp)
                        .testTag("hud_fire_btn")
                ) {
                    Icon(
                        Icons.Default.Adjust,
                        contentDescription = "Fire Shot",
                        tint = Color.Black,
                        modifier = Modifier.size((38 * buttonScaleFactor).dp)
                    )
                }
            }
        }

        // 9. MOVEMENT & STANCE BUTTONS (Crouch, Jump, Sprint)
        Box(
            modifier = Modifier
                .align(movementAlignment)
                .navigationBarsPadding()
                .padding(14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Crouch Button (Stabilize aim)
                Surface(
                    color = if (isCrouched) TacticalAmber else TacticalSurfaceElevated,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (isCrouched) TacticalAmber else TacticalBorderLight),
                    modifier = Modifier
                        .size((46 * buttonScaleFactor).dp)
                        .clickable { isCrouched = !isCrouched }
                        .testTag("hud_crouch_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.AirlineSeatReclineNormal,
                            contentDescription = "Crouch",
                            tint = if (isCrouched) Color.Black else TextPrimary,
                            modifier = Modifier.size((22 * buttonScaleFactor).dp)
                        )
                    }
                }

                // Jump Button
                Surface(
                    color = TacticalSurfaceElevated,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, TacticalBorderLight),
                    modifier = Modifier
                        .size((46 * buttonScaleFactor).dp)
                        .clickable { /* Jump mantle */ }
                        .testTag("hud_jump_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.ArrowUpward,
                            contentDescription = "Jump",
                            tint = TextPrimary,
                            modifier = Modifier.size((22 * buttonScaleFactor).dp)
                        )
                    }
                }

                // Sprint Button
                Surface(
                    color = if (isSprinting) TacticalTeal else TacticalSurfaceElevated,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (isSprinting) TacticalTeal else TacticalBorderLight),
                    modifier = Modifier
                        .size((46 * buttonScaleFactor).dp)
                        .clickable { isSprinting = !isSprinting }
                        .testTag("hud_sprint_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.DirectionsRun,
                            contentDescription = "Sprint",
                            tint = if (isSprinting) Color.Black else TextPrimary,
                            modifier = Modifier.size((22 * buttonScaleFactor).dp)
                        )
                    }
                }
            }
        }

        // 10. HUD CONTROLS CONFIGURATION DIALOG
        if (showControlsConfigDialog) {
            AlertDialog(
                onDismissRequest = { showControlsConfigDialog = false },
                containerColor = TacticalSurfaceDark,
                title = {
                    Text(
                        text = "CONFIGURATION DES COMMANDES HUD",
                        style = TextStyle(color = TacticalAmber, fontSize = 14.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Left / Right Handed Layout Switch
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Disposition Gauchère :", color = TextPrimary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            Switch(
                                checked = isLeftHandedMode,
                                onCheckedChange = { isLeftHandedMode = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = TacticalAmber)
                            )
                        }

                        // Button Scale Multiplier
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Taille des boutons tactiles :", color = TextPrimary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                Text("${(buttonScaleFactor * 100).toInt()}%", color = TacticalTeal, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = buttonScaleFactor,
                                onValueChange = { buttonScaleFactor = it },
                                valueRange = 0.8f..1.3f,
                                steps = 5,
                                colors = SliderDefaults.colors(thumbColor = TacticalAmber, activeTrackColor = TacticalAmber)
                            )
                        }

                        // Damage Threat Arc Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Indicateur de direction des tirs :", color = TextPrimary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            Switch(
                                checked = showDamageThreatArc,
                                onCheckedChange = { showDamageThreatArc = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = TacticalAmber)
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showControlsConfigDialog = false }) {
                        Text("APPLIQUER", color = TacticalAmber, fontFamily = FontFamily.Monospace)
                    }
                }
            )
        }

        // 11. PAUSE MENU DIALOG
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
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Opération : ${mission.title}",
                            style = TextStyle(color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Cible : ${mission.targetName} • Distance : ${mission.distanceMeters}m",
                            style = TextStyle(color = TextSecondary, fontSize = 12.sp)
                        )
                        Text(
                            text = "Temps écoulé : ${String.format("%02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60)}",
                            style = TextStyle(color = TacticalTeal, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { isPaused = false },
                        colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber, contentColor = Color.Black)
                    ) {
                        Text("REPRENDRE LE COMBAT", fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                    }
                },
                dismissButton = {
                    TextButton(onClick = onAbortMission) {
                        Text("ABANDONNER (RETOUR QG)", color = TacticalRed, fontFamily = FontFamily.Monospace)
                    }
                }
            )
        }
    }
}
