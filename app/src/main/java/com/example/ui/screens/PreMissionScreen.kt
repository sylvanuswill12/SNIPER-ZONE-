package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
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
import com.example.model.MissionIntel
import com.example.model.WeaponSpecs
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pre-Mission Operative Showcase & Tactical Briefing Screen.
 * Displays the player character (sniper operative) in full animated view with their equipped rifle,
 * gear, camouflage, rank insignia, stance, and mission intelligence before initiating deployment.
 */
@Composable
fun PreMissionScreen(
    mission: MissionIntel,
    player: PlayerEntity?,
    weapons: List<WeaponProgressEntity>,
    onStartDeployment: () -> Unit,
    onOpenArmory: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val equippedWeaponSpec = GameContent.weaponsCatalog.find { it.id == player?.equippedWeaponId }
        ?: GameContent.weaponsCatalog.first()
    val weaponProgress = weapons.find { it.weaponId == equippedWeaponSpec.id }

    // Interactive 3D Operative Rotation angle [-45 .. 45]
    var operativeRotationAngle by remember { mutableFloatStateOf(0f) }
    var selectedCamoIndex by remember { mutableIntStateOf(0) }
    val camoPatterns = listOf("NOIR TACTIQUE", "CAMO URBAIN", "CAMO DÉSERT", "CAMO ARCTIQUE")

    // Operative Idle Breathing & Stance Animation
    val infiniteTransition = rememberInfiniteTransition(label = "player_operative_anim")
    val breathPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "breath"
    )
    val laserGlow by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TacticalDark)
    ) {
        // Subtle Tactical Grid Background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 40.dp.toPx()
            for (x in 0..(size.width / step).toInt()) {
                drawLine(
                    color = TacticalBorder.copy(alpha = 0.15f),
                    start = Offset(x * step, 0f),
                    end = Offset(x * step, size.height),
                    strokeWidth = 0.5.dp.toPx()
                )
            }
            for (y in 0..(size.height / step).toInt()) {
                drawLine(
                    color = TacticalBorder.copy(alpha = 0.15f),
                    start = Offset(0f, y * step),
                    end = Offset(size.width, y * step),
                    strokeWidth = 0.5.dp.toPx()
                )
            }
        }

        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(TacticalSurfaceDark)
                        .testTag("pre_mission_back_btn")
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "BRIEFING OPÉRATEUR • POSTE D'INSPECTION",
                        style = TextStyle(
                            color = TacticalAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.5.sp
                        )
                    )
                    Text(
                        text = "OPÉRATION : ${mission.title.uppercase()}",
                        style = TextStyle(
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            // Operative Rank & Name Badge
            Surface(
                color = TacticalSurfaceDark,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, TacticalBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Shield, contentDescription = "Rank", tint = TacticalAmber, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = player?.rankTitle ?: "TIREUR D'ÉLITE",
                            style = TextStyle(color = TacticalAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        )
                        Text(
                            text = "NIVEAU ${player?.level ?: 1} • FANTÔME-01",
                            style = TextStyle(color = TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        )
                    }
                }
            }
        }

        // Two-Column Landscape Layout: [Left: Animated Player Operative] | [Right: Mission Intel & Deployment Controls]
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 64.dp, bottom = 12.dp, start = 20.dp, end = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // LEFT COLUMN: Interactive Full-Body Operative Showcase
            Card(
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxHeight()
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            operativeRotationAngle = (operativeRotationAngle + dragAmount.x * 0.4f).coerceIn(-45f, 45f)
                        }
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark.copy(alpha = 0.85f)),
                border = BorderStroke(1.dp, TacticalBorder)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Operative 3D Canvas
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawSniperOperative(
                            w = size.width,
                            h = size.height,
                            rotationAngle = operativeRotationAngle,
                            breathPhase = breathPhase,
                            laserGlow = laserGlow,
                            camoIndex = selectedCamoIndex,
                            weaponSpec = equippedWeaponSpec
                        )
                    }

                    // Top Left Operative Status Overlay
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                    ) {
                        Surface(
                            color = TacticalDark.copy(alpha = 0.75f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, TacticalBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(TacticalGreen)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "OPÉRATEUR PRÊT",
                                    style = TextStyle(color = TacticalGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                )
                            }
                        }
                    }

                    // Bottom Camouflage / Gear selector & Rotation Hint
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            camoPatterns.forEachIndexed { index, name ->
                                Surface(
                                    color = if (selectedCamoIndex == index) TacticalAmber else TacticalDark.copy(alpha = 0.8f),
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, if (selectedCamoIndex == index) TacticalAmber else TacticalBorder),
                                    modifier = Modifier.clickable { selectedCamoIndex = index }
                                ) {
                                    Text(
                                        text = name.take(4),
                                        style = TextStyle(
                                            color = if (selectedCamoIndex == index) Color.Black else TextSecondary,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        ),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Glisser pour pivoter ➔",
                            style = TextStyle(color = TextSecondary.copy(alpha = 0.7f), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        )
                    }
                }
            }

            // RIGHT COLUMN: Mission Briefing, Weapon Stats & Action Buttons
            Column(
                modifier = Modifier
                    .weight(1.15f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Mission Directive Card
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark),
                    border = BorderStroke(1.dp, TacticalBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "OBJECTIF TACTIQUE",
                                style = TextStyle(
                                    color = TacticalAmber,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 1.sp
                                )
                            )
                            Surface(
                                color = TacticalRed.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(1.dp, TacticalRed.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = "PRIORITÉ ABSOLUE",
                                    style = TextStyle(color = TacticalRed, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = mission.briefing,
                            style = TextStyle(color = TextPrimary, fontSize = 13.sp, lineHeight = 18.sp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Target Name Pill
                            Surface(
                                color = TacticalDark,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, TacticalBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Adjust, contentDescription = null, tint = TacticalRed, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text("CIBLE", style = TextStyle(color = TextSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace))
                                        Text(mission.targetName, style = TextStyle(color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold))
                                    }
                                }
                            }

                            // Distance Pill
                            Surface(
                                color = TacticalDark,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, TacticalBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Straighten, contentDescription = null, tint = TacticalTeal, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text("DISTANCE", style = TextStyle(color = TextSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace))
                                        Text("${mission.distanceMeters} mètres", style = TextStyle(color = TacticalTeal, fontSize = 12.sp, fontWeight = FontWeight.Bold))
                                    }
                                }
                            }
                        }
                    }
                }

                // Equipped Weapon Inspection Card
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark),
                    border = BorderStroke(1.dp, TacticalBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "ARME PRINCIPALE ÉQUIPÉE",
                                    style = TextStyle(color = TacticalTeal, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                )
                                Text(
                                    text = equippedWeaponSpec.name,
                                    style = TextStyle(color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                )
                            }

                            OutlinedButton(
                                onClick = onOpenArmory,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = TacticalAmber),
                                border = BorderStroke(1.dp, TacticalAmber.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("ARMURERIE", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Real Weapon Photo Banner
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(TacticalDark)
                        ) {
                            Image(
                                painter = painterResource(
                                    id = if (equippedWeaponSpec.imageRes != 0) equippedWeaponSpec.imageRes else R.drawable.img_weapons_showcase
                                ),
                                contentDescription = equippedWeaponSpec.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color(0x99000000))
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = TacticalDark.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = equippedWeaponSpec.caliber,
                                        style = TextStyle(color = TacticalAmber, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Surface(
                                    color = TacticalDark.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = equippedWeaponSpec.manufacturer,
                                        style = TextStyle(color = TextSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Weapon Stat Bars
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatBar(label = "DÉGÂTS", value = (equippedWeaponSpec.baseDamage / 600f).coerceIn(0f, 1f), color = TacticalRed, modifier = Modifier.weight(1f))
                            StatBar(label = "STABILITÉ", value = equippedWeaponSpec.baseStability, color = TacticalTeal, modifier = Modifier.weight(1f))
                            StatBar(label = "ZOOM MAX", value = (equippedWeaponSpec.maxZoom / 18f).coerceIn(0f, 1f), color = TacticalAmber, modifier = Modifier.weight(1f))
                        }
                    }
                }

                // Primary Action Button: "COMMENCER LE DÉPLOIEMENT"
                Button(
                    onClick = onStartDeployment,
                    colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("start_mission_deployment_btn")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "COMMENCER LE DÉPLOIEMENT",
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

@Composable
private fun StatBar(label: String, value: Float, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = TextStyle(color = TextSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace))
            Text("${(value * 100).toInt()}%", style = TextStyle(color = color, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace))
        }
        Spacer(modifier = Modifier.height(3.dp))
        LinearProgressIndicator(
            progress = { value },
            color = color,
            trackColor = TacticalDark,
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
        )
    }
}

/**
 * Draws the tactical sniper operative character in full gear with equipped sniper rifle.
 */
private fun DrawScope.drawSniperOperative(
    w: Float,
    h: Float,
    rotationAngle: Float,
    breathPhase: Float,
    laserGlow: Float,
    camoIndex: Int,
    weaponSpec: WeaponSpecs
) {
    val centerX = w / 2f
    val centerY = h / 2f + 25f
    val scale = (h / 380f).coerceIn(0.85f, 1.4f)
    val u = 10f * scale

    val uniformColor = when (camoIndex) {
        1 -> Color(0xFF374151) // Urban Grey
        2 -> Color(0xFF9A845C) // Desert Sand
        3 -> Color(0xFFCBD5E1) // Arctic Camo
        else -> Color(0xFF1E293B) // Tactical Stealth Dark
    }
    val vestColor = when (camoIndex) {
        2 -> Color(0xFF786240)
        3 -> Color(0xFF94A3B8)
        else -> Color(0xFF0F172A)
    }

    val breatheY = sin(breathPhase) * 1.5f * scale

    withTransform({
        translate(centerX, centerY + breatheY)
        rotate(rotationAngle)
    }) {
        // Holographic Platform Ring
        drawOval(
            brush = Brush.radialGradient(
                listOf(TacticalAmber.copy(alpha = 0.35f), TacticalAmber.copy(alpha = 0.08f), Color.Transparent),
                center = Offset(0f, 13 * u),
                radius = 12 * u
            ),
            topLeft = Offset(-10 * u, 11 * u),
            size = Size(20 * u, 5 * u)
        )
        drawOval(
            color = TacticalAmber.copy(alpha = 0.6f),
            topLeft = Offset(-8 * u, 12 * u),
            size = Size(16 * u, 3.5f * u),
            style = Stroke(width = 1.5.dp.toPx())
        )

        // LEGS & TACTICAL PANTS
        // Left Leg
        drawRoundRect(
            color = uniformColor,
            topLeft = Offset(-3.6f * u, 2f * u),
            size = Size(3.0f * u, 10f * u),
            cornerRadius = CornerRadius(1.2f * u)
        )
        // Right Leg
        drawRoundRect(
            color = uniformColor,
            topLeft = Offset(0.6f * u, 2f * u),
            size = Size(3.0f * u, 10f * u),
            cornerRadius = CornerRadius(1.2f * u)
        )

        // Knee Pads
        drawRoundRect(
            color = Color(0xFF0A0D14),
            topLeft = Offset(-3.6f * u, 5.5f * u),
            size = Size(3.0f * u, 2.5f * u),
            cornerRadius = CornerRadius(0.8f * u)
        )
        drawRoundRect(
            color = Color(0xFF0A0D14),
            topLeft = Offset(0.6f * u, 5.5f * u),
            size = Size(3.0f * u, 2.5f * u),
            cornerRadius = CornerRadius(0.8f * u)
        )

        // Combat Boots
        drawRoundRect(
            color = Color(0xFF090A0F),
            topLeft = Offset(-3.8f * u, 11f * u),
            size = Size(3.5f * u, 2.0f * u),
            cornerRadius = CornerRadius(0.6f * u)
        )
        drawRoundRect(
            color = Color(0xFF090A0F),
            topLeft = Offset(0.4f * u, 11f * u),
            size = Size(3.5f * u, 2.0f * u),
            cornerRadius = CornerRadius(0.6f * u)
        )

        // TORSO & TACTICAL PLATE CARRIER
        drawRoundRect(
            color = uniformColor,
            topLeft = Offset(-4.5f * u, -7.5f * u),
            size = Size(9.0f * u, 10.0f * u),
            cornerRadius = CornerRadius(2.0f * u)
        )
        // MOLLE Plate Carrier Vest
        drawRoundRect(
            color = vestColor,
            topLeft = Offset(-4.0f * u, -7.0f * u),
            size = Size(8.0f * u, 8.5f * u),
            cornerRadius = CornerRadius(1.5f * u)
        )

        // Triple Mag Pouches on Chest
        for (i in -1..1) {
            drawRoundRect(
                color = Color(0xFF090A0F),
                topLeft = Offset(i * 2.3f * u - 0.9f * u, -3.5f * u),
                size = Size(1.8f * u, 3.2f * u),
                cornerRadius = CornerRadius(0.4f * u)
            )
        }

        // Tactical Radio & Antenna on Shoulder
        drawRoundRect(
            color = Color(0xFF090A0F),
            topLeft = Offset(-3.8f * u, -7.8f * u),
            size = Size(1.4f * u, 2.2f * u),
            cornerRadius = CornerRadius(0.3f * u)
        )
        drawLine(
            color = Color(0xFF475569),
            start = Offset(-3.1f * u, -7.8f * u),
            end = Offset(-3.1f * u, -11.0f * u),
            strokeWidth = 1.2.dp.toPx()
        )

        // ARMS & HANDS HOLDING SNIPER RIFLE
        // Left Arm (supporting front handguard)
        drawRoundRect(
            color = uniformColor,
            topLeft = Offset(-5.8f * u, -6.5f * u),
            size = Size(2.2f * u, 7.0f * u),
            cornerRadius = CornerRadius(1.0f * u)
        )
        // Right Arm (holding grip & trigger)
        drawRoundRect(
            color = uniformColor,
            topLeft = Offset(3.6f * u, -6.5f * u),
            size = Size(2.2f * u, 7.0f * u),
            cornerRadius = CornerRadius(1.0f * u)
        )

        // Tactical Gloves
        drawCircle(color = Color(0xFF0F172A), radius = 1.2f * u, center = Offset(-4.5f * u, 0.5f * u))
        drawCircle(color = Color(0xFF0F172A), radius = 1.2f * u, center = Offset(4.0f * u, 0.5f * u))

        // THE EQUIPPED SNIPER RIFLE (High Detail M24 / Barrett / CheyTac)
        withTransform({
            translate(0f, -0.5f * u)
            rotate(-12f)
        }) {
            // Rifle Body / Receiver
            drawRoundRect(
                color = Color(0xFF1E293B),
                topLeft = Offset(-7.5f * u, -1.0f * u),
                size = Size(15.0f * u, 2.2f * u),
                cornerRadius = CornerRadius(0.4f * u)
            )
            // Long Sniper Barrel
            drawRect(
                color = Color(0xFF0A0D14),
                topLeft = Offset(7.5f * u, -0.4f * u),
                size = Size(8.5f * u, 1.0f * u)
            )
            // Muzzle Brake / Suppressor
            drawRoundRect(
                color = Color(0xFF334155),
                topLeft = Offset(16.0f * u, -0.8f * u),
                size = Size(2.5f * u, 1.8f * u),
                cornerRadius = CornerRadius(0.3f * u)
            )
            // Large Sniper Optical Scope
            drawRoundRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(-1.5f * u, -2.8f * u),
                size = Size(6.5f * u, 1.6f * u),
                cornerRadius = CornerRadius(0.4f * u)
            )
            // Scope Lenses (Green reflective tint)
            drawCircle(color = TacticalTeal.copy(alpha = 0.85f), radius = 0.7f * u, center = Offset(5.0f * u, -2.0f * u))

            // Tactical Laser Beam Indicator
            drawLine(
                brush = Brush.linearGradient(
                    listOf(TacticalAmber.copy(alpha = laserGlow * 0.9f), Color.Transparent),
                    start = Offset(18.5f * u, 0f),
                    end = Offset(38.0f * u, 0f)
                ),
                start = Offset(18.5f * u, 0f),
                end = Offset(38.0f * u, 0f),
                strokeWidth = 1.5.dp.toPx()
            )
        }

        // HEAD & FAST TACTICAL HELMET + NVG GOGGLES
        // Balaclava Face
        drawCircle(
            color = Color(0xFF1E293B),
            radius = 3.2f * u,
            center = Offset(0f, -10.5f * u)
        )

        // Tactical FAST Helmet
        drawRoundRect(
            color = vestColor,
            topLeft = Offset(-3.6f * u, -14.2f * u),
            size = Size(7.2f * u, 4.8f * u),
            cornerRadius = CornerRadius(2.2f * u)
        )

        // NVG Night Vision Goggles / Balaclava Eyepiece
        drawRoundRect(
            color = Color(0xFF090A0F),
            topLeft = Offset(-2.8f * u, -11.2f * u),
            size = Size(5.6f * u, 1.6f * u),
            cornerRadius = CornerRadius(0.5f * u)
        )
        // Dual NVG Lenses (Cyan / Amber glow)
        drawCircle(color = TacticalTeal, radius = 0.6f * u, center = Offset(-1.4f * u, -10.4f * u))
        drawCircle(color = TacticalTeal, radius = 0.6f * u, center = Offset(1.4f * u, -10.4f * u))
    }
}
