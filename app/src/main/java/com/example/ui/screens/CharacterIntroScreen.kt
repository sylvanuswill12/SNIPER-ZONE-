package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.model.OperatorProfile
import com.example.ui.theme.*

/**
 * Modern Military FPS Character Selection Screen (Écran de Sélection du Personnage).
 * Features:
 * - Full-body 3D Operatives in natural combat postures.
 * - Detailed tactical equipment breakdown: Casque, Gilet pare-balles, Gants, Bottes, Accessoires.
 * - Outfits and equipment gear customization.
 * - Action buttons: SÉLECTIONNER and PERSONNALISER.
 */
@Composable
fun CharacterIntroScreen(
    player: PlayerEntity?,
    onFinishCharacterIntro: () -> Unit,
    modifier: Modifier = Modifier
) {
    val operators = GameContent.operators
    var selectedIndex by remember { mutableIntStateOf(0) }
    var showGearCustomizationDialog by remember { mutableStateOf(false) }

    val currentOperator = operators[selectedIndex.coerceIn(0, operators.size - 1)]

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TacticalDark)
    ) {
        // High Quality Warzone Base Backdrop
        Image(
            painter = painterResource(id = currentOperator.imageRes),
            contentDescription = currentOperator.name,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center
        )

        // Dark Atmospheric Contrast Gradients
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFA090D14),
                            Color(0xCC090D14),
                            Color(0x33090D14),
                            Color(0xFA090D14)
                        )
                    )
                )
        )

        // Main Landscape Layout: 3 Columns (Left: Operative Roster / Center: 3D Body & Tactical Traits / Right: Gear Breakdown & Actions)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // LEFT COLUMN (Width: 200dp): Operative Selector Cards
            Column(
                modifier = Modifier
                    .width(200.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Header
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onFinishCharacterIntro,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TacticalAmber)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "OPÉRATEURS 3D",
                        style = TextStyle(
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }

                // List of Operatives
                Column(
                    modifier = Modifier.weight(1f).padding(vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    operators.forEachIndexed { index, op ->
                        val isSelected = index == selectedIndex
                        Surface(
                            color = if (isSelected) TacticalAmber.copy(alpha = 0.2f) else TacticalSurfaceDark,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.5.dp, if (isSelected) TacticalAmber else TacticalBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clickable { selectedIndex = index }
                                .testTag("select_operator_$index")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, if (isSelected) TacticalAmber else TacticalBorder, CircleShape)
                                ) {
                                    Image(
                                        painter = painterResource(id = op.imageRes),
                                        contentDescription = op.name,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = op.callsign,
                                        style = TextStyle(
                                            color = if (isSelected) TacticalAmber else TextPrimary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    )
                                    Text(
                                        text = op.role,
                                        style = TextStyle(color = TextSecondary, fontSize = 8.sp),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Operator Quote Tag
                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp)
                ) {
                    Text(
                        text = "\"${currentOperator.quote}\"",
                        style = TextStyle(color = TacticalTeal, fontSize = 9.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            // CENTER AREA (Flexible): Live 3D Operator Model & Badges
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                // Holographic Base Platform
                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = currentOperator.name.uppercase(),
                                style = TextStyle(
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                            Text(
                                text = "${currentOperator.unit} • ${currentOperator.specialTrait}",
                                style = TextStyle(color = TacticalAmber, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            )
                        }

                        Surface(
                            color = TacticalTeal.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, TacticalTeal)
                        ) {
                            Text(
                                text = "MODÈLE 3D PRÊT",
                                style = TextStyle(color = TacticalTeal, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // RIGHT COLUMN (Width: 260dp): Detailed Equipment Breakdown & Action Buttons
            Column(
                modifier = Modifier
                    .width(260.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header Equipment
                Surface(
                    color = TacticalSurfaceDark,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "ÉQUIPEMENT TACTIQUE COMPLET",
                        style = TextStyle(
                            color = TacticalAmber,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                // Equipment Items List: Casque, Gilet, Gants, Bottes, Accessoires
                Column(
                    modifier = Modifier.weight(1f).padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TacticalEquipmentItem(
                        slotName = "CASQUE & VISION",
                        itemName = "FAST Balistique + Lunettes NVG",
                        icon = Icons.Default.Security,
                        color = TacticalTeal
                    )
                    TacticalEquipmentItem(
                        slotName = "GILET PARE-BALLES",
                        itemName = "Plate Carrier MOLLE Céramique",
                        icon = Icons.Default.Shield,
                        color = TacticalAmber
                    )
                    TacticalEquipmentItem(
                        slotName = "GANTS TACTIQUES",
                        itemName = "Oakley Kevlar Grip Intervention",
                        icon = Icons.Default.PanTool,
                        color = TacticalOliveLight
                    )
                    TacticalEquipmentItem(
                        slotName = "BOTTES MILITAIRES",
                        itemName = "Lowa Zephyr GTX Tout-Terrain",
                        icon = Icons.Default.DirectionsWalk,
                        color = TextSecondary
                    )
                    TacticalEquipmentItem(
                        slotName = "ACCESSOIRES",
                        itemName = "Radio Satellite + Holster CQC",
                        icon = Icons.Default.SettingsInputAntenna,
                        color = TacticalAmberLight
                    )
                }

                // Action Buttons: SÉLECTIONNER and PERSONNALISER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // PERSONNALISER
                    OutlinedButton(
                        onClick = { showGearCustomizationDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TacticalTeal),
                        border = BorderStroke(1.dp, TacticalTeal),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).height(44.dp).testTag("operator_customize_btn")
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = "Customize", tint = TacticalTeal, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PERSONNALISER", fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }

                    // SÉLECTIONNER
                    Button(
                        onClick = onFinishCharacterIntro,
                        colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber, contentColor = Color.Black),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1.1f).height(44.dp).testTag("operator_select_btn")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Select", tint = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("SÉLECTIONNER", fontSize = 11.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }

    // Outfit & Equipment Customization Dialog
    if (showGearCustomizationDialog) {
        AlertDialog(
            onDismissRequest = { showGearCustomizationDialog = false },
            containerColor = TacticalSurfaceDark,
            title = {
                Text(
                    text = "PERSONNALISATION DE L'OPÉRATEUR : ${currentOperator.callsign}",
                    style = TextStyle(color = TacticalAmber, fontSize = 14.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tenues & Uniformes opérationnels :", color = TextSecondary, fontSize = 11.sp)
                    val outfits = listOf(
                        "Treillis Camouflage Woodland Standard",
                        "Combinaison Noire Infiltration Nocturne",
                        "Tenue Désert Shifting Sands",
                        "Ensemble Arctique Tempête Blanche"
                    )
                    outfits.forEachIndexed { idx, outfit ->
                        Surface(
                            color = if (idx == 0) TacticalAmber.copy(alpha = 0.2f) else TacticalDark,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, if (idx == 0) TacticalAmber else TacticalBorder),
                            modifier = Modifier.fillMaxWidth().clickable { showGearCustomizationDialog = false }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(outfit, color = TextPrimary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                if (idx == 0) {
                                    Text("ÉQUIPÉ", color = TacticalAmber, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                } else {
                                    Text("CHOISIR", color = TacticalTeal, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGearCustomizationDialog = false }) {
                    Text("VALIDER", color = TacticalAmber, fontFamily = FontFamily.Monospace)
                }
            }
        )
    }
}

@Composable
private fun TacticalEquipmentItem(
    slotName: String,
    itemName: String,
    icon: ImageVector,
    color: Color
) {
    Surface(
        color = TacticalSurfaceDark.copy(alpha = 0.9f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, TacticalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = slotName, tint = color, modifier = Modifier.size(14.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(slotName, style = TextStyle(color = color, fontSize = 7.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace))
                Text(itemName, style = TextStyle(color = TextPrimary, fontSize = 9.5.sp, fontWeight = FontWeight.Medium), maxLines = 1)
            }
        }
    }
}
