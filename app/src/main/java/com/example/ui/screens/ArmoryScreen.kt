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
import androidx.compose.foundation.lazy.items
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
import com.example.model.WeaponSpecs
import com.example.ui.theme.*

/**
 * AAA Military FPS Weapon Selection & Gunsmith Screen (Armurerie & Sélection d'Armes).
 * Inspired directly by modern tactical shooter interfaces (e.g. image-9.jpg reference).
 * Features:
 * - 3D Character standing in tactical pose on the left.
 * - Large Weapon showcase with stats (Dégâts, Précision, Portée, Stabilité, Cadence de tir, Temps de rechargement).
 * - Attachments & Equipment slots (Muzzle/Silencer, Optics, Extended Mag, Grip/Bipod).
 * - Action buttons: ÉQUIPER, AMÉLIORER, PERSONNALISER.
 */
@Composable
fun ArmoryScreen(
    player: PlayerEntity?,
    weapons: List<WeaponProgressEntity>,
    onEquipWeapon: (String) -> Unit,
    onUnlockWeapon: (String) -> Unit,
    onUpgradeStat: (weaponId: String, stat: String, cost: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val weaponsCatalog = GameContent.weaponsCatalog
    var selectedWeaponId by remember {
        mutableStateOf(player?.equippedWeaponId ?: weaponsCatalog.first().id)
    }
    var selectedCategory by remember { mutableStateOf("ALL") } // "ALL", "SNIPER", "ASSAULT", "PISTOL", "SMG"
    var showCustomizationDialog by remember { mutableStateOf(false) }
    var showUpgradeDialog by remember { mutableStateOf(false) }

    val filteredWeapons = remember(selectedCategory) {
        if (selectedCategory == "ALL") weaponsCatalog
        else weaponsCatalog.filter { it.category == selectedCategory }
    }

    val selectedWeaponSpec = weaponsCatalog.find { it.id == selectedWeaponId } ?: weaponsCatalog.first()
    val selectedWeaponProgress = weapons.find { it.weaponId == selectedWeaponId }

    val isUnlocked = selectedWeaponProgress?.isUnlocked ?: (selectedWeaponSpec.costGold == 0 && selectedWeaponSpec.costGems == 0)
    val isEquipped = player?.equippedWeaponId == selectedWeaponId

    val playerGold = player?.gold ?: 0
    val playerGems = player?.gems ?: 0

    // Stat upgrades calculation
    val damageLevel = selectedWeaponProgress?.damageLevel ?: 1
    val stabilityLevel = selectedWeaponProgress?.stabilityLevel ?: 1
    val reloadLevel = selectedWeaponProgress?.reloadLevel ?: 1
    val zoomLevel = selectedWeaponProgress?.zoomLevel ?: 1

    val currentDamage = selectedWeaponSpec.baseDamage + (damageLevel - 1) * 35
    val currentStability = (selectedWeaponSpec.baseStability + (stabilityLevel - 1) * 0.05f).coerceIn(0.2f, 0.99f)
    val currentReload = (selectedWeaponSpec.baseReloadSec - (reloadLevel - 1) * 0.2f).coerceAtLeast(1.0f)
    val currentAccuracy = (selectedWeaponSpec.accuracyPercent + (zoomLevel - 1) * 2).coerceIn(50, 100)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TacticalDark)
    ) {
        // Background Gunsmith Workshop
        Image(
            painter = painterResource(id = R.drawable.img_weapons_showcase),
            contentDescription = "Gunsmith Workshop",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Contrast Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFA090D14),
                            Color(0xEE090D14),
                            Color(0x99090D14)
                        )
                    )
                )
        )

        // Main Landscape Layout: 2 Columns (Left: 3D Character & Weapon Carousel / Right: Big Weapon Showcase & Stats)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // LEFT COLUMN (Width: 260dp): 3D Character Model + Weapon List Carousel
            Column(
                modifier = Modifier
                    .width(260.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Category Filter Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val categories = listOf("ALL" to "TOUS", "SNIPER" to "SNIPER", "ASSAULT" to "ASSAUT", "PISTOL" to "PISTOL")
                    categories.forEach { (catKey, catLabel) ->
                        val isSelected = selectedCategory == catKey
                        Surface(
                            color = if (isSelected) TacticalAmber else TacticalSurfaceDark,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, if (isSelected) TacticalAmber else TacticalBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(28.dp)
                                .clickable { selectedCategory = catKey }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = catLabel,
                                    style = TextStyle(
                                        color = if (isSelected) Color.Black else TextSecondary,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                )
                            }
                        }
                    }
                }

                // Operative 3D Preview with Gun
                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 6.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_operator_hero),
                            contentDescription = "3D Operator in Full Gear",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter
                        )

                        // Vignette
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color(0x33000000),
                                            Color(0xEE090D14)
                                        )
                                    )
                                )
                        )

                        // Operator Loadout Tag
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "OPÉRATEUR CHARGÉ",
                                style = TextStyle(color = TacticalAmber, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            )
                            Text(
                                text = "TENUE COMBAT TACTIQUE",
                                style = TextStyle(color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                            )
                        }
                    }
                }

                // Weapon Selector Horizontal List
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredWeapons) { weapon ->
                        val isSelected = weapon.id == selectedWeaponId
                        val isEquip = player?.equippedWeaponId == weapon.id
                        val weaponProg = weapons.find { it.weaponId == weapon.id }
                        val isWpnUnlocked = weaponProg?.isUnlocked ?: (weapon.costGold == 0 && weapon.costGems == 0)

                        Surface(
                            color = if (isSelected) TacticalSurfaceHighlight else TacticalSurfaceDark,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                1.5.dp,
                                if (isSelected) TacticalAmber else if (isEquip) TacticalTeal else TacticalBorder
                            ),
                            modifier = Modifier
                                .width(82.dp)
                                .fillMaxHeight()
                                .clickable { selectedWeaponId = weapon.id }
                                .testTag("weapon_select_${weapon.id}")
                        ) {
                            Box(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                                Image(
                                    painter = painterResource(
                                        id = if (weapon.imageRes != 0) weapon.imageRes else R.drawable.img_rifle_m40a5
                                    ),
                                    contentDescription = weapon.name,
                                    modifier = Modifier.fillMaxSize(0.8f).align(Alignment.Center),
                                    contentScale = ContentScale.Fit
                                )

                                if (isEquip) {
                                    Surface(
                                        color = TacticalTeal,
                                        shape = RoundedCornerShape(2.dp),
                                        modifier = Modifier.align(Alignment.TopEnd)
                                    ) {
                                        Text(
                                            text = "ÉQUIPÉ",
                                            style = TextStyle(color = Color.Black, fontSize = 7.sp, fontWeight = FontWeight.Black),
                                            modifier = Modifier.padding(horizontal = 2.dp)
                                        )
                                    }
                                } else if (!isWpnUnlocked) {
                                    Icon(
                                        Icons.Default.Lock,
                                        contentDescription = "Locked",
                                        tint = TacticalAmber,
                                        modifier = Modifier.size(12.dp).align(Alignment.TopEnd)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // RIGHT COLUMN (Rest of width): Big Weapon Showcase, Full Stats, Equipment Slots & Action Buttons
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Header: Weapon Title, Manufacturer & Caliber
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = TacticalAmber,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = selectedWeaponSpec.category,
                                    style = TextStyle(
                                        color = Color.Black,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = selectedWeaponSpec.name.uppercase(),
                                style = TextStyle(
                                    color = TextPrimary,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                        }
                        Text(
                            text = "${selectedWeaponSpec.manufacturer} • ${selectedWeaponSpec.caliber}",
                            style = TextStyle(color = TacticalTeal, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        )
                    }

                    // Gold & Gems Balance
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = TacticalSurfaceDark,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, TacticalBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = TacticalGold, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("%,d".format(playerGold), style = TextStyle(color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace))
                            }
                        }
                        Surface(
                            color = TacticalSurfaceDark,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, TacticalBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Diamond, contentDescription = null, tint = TacticalTeal, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("%,d".format(playerGems), style = TextStyle(color = TacticalTeal, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace))
                            }
                        }
                    }
                }

                // Center: Big Weapon Display Card with Metallic Tactical Finish
                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(115.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(
                                id = if (selectedWeaponSpec.imageRes != 0) selectedWeaponSpec.imageRes else R.drawable.img_rifle_m40a5
                            ),
                            contentDescription = selectedWeaponSpec.name,
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .fillMaxHeight(0.85f)
                                .align(Alignment.Center),
                            contentScale = ContentScale.Fit
                        )

                        // Attachments Icons overlay (Lunette, Silencieux, Chargeur, Poignée)
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TacticalSlotBadge("OPTIQUE", Icons.Default.Visibility)
                            TacticalSlotBadge("SILENCIEUX", Icons.Default.VolumeOff)
                            TacticalSlotBadge("CHARGEUR", Icons.Default.Inventory2)
                            TacticalSlotBadge("BIPIED", Icons.Default.VerticalAlignBottom)
                        }
                    }
                }

                // Full Weapon Stats Grid (Dégâts, Précision, Portée, Stabilité, Cadence de tir, Temps de rechargement)
                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            // Column 1: Dégâts, Précision, Portée
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                SegmentedStatBar(label = "DÉGÂTS", value = currentDamage, maxVal = 600, color = TacticalRed)
                                SegmentedStatBar(label = "PRÉCISION", value = currentAccuracy, maxVal = 100, isPercentage = true, color = TacticalTeal)
                                SegmentedStatBar(label = "PORTÉE", value = selectedWeaponSpec.baseRange, maxVal = 2200, suffix = "m", color = TacticalOliveLight)
                            }
                            // Column 2: Stabilité, Cadence, Rechargement
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                SegmentedStatBar(label = "STABILITÉ", value = (currentStability * 100).toInt(), maxVal = 100, isPercentage = true, color = TacticalAmber)
                                SegmentedStatBar(label = "CADENCE", value = selectedWeaponSpec.fireRateRpm, maxVal = 1200, suffix = " c/m", color = TacticalAmberLight)
                                SegmentedStatBar(label = "RECHARGEMENT", value = (currentReload * 10).toInt(), maxVal = 40, isInverse = true, suffix = "s", color = TextSecondary)
                            }
                        }
                    }
                }

                // Bottom Action Buttons: ÉQUIPER, AMÉLIORER, PERSONNALISER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // PERSONNALISER Button (Camo & Attachments)
                    OutlinedButton(
                        onClick = { showCustomizationDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TacticalAmber),
                        border = BorderStroke(1.dp, TacticalAmber),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).height(44.dp).testTag("armory_customize_btn")
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = "Customize", tint = TacticalAmber, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PERSONNALISER", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }

                    // AMÉLIORER Button (Gunsmith upgrades)
                    OutlinedButton(
                        onClick = { showUpgradeDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TacticalTeal),
                        border = BorderStroke(1.dp, TacticalTeal),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).height(44.dp).testTag("armory_upgrade_btn")
                    ) {
                        Icon(Icons.Default.Upgrade, contentDescription = "Upgrade", tint = TacticalTeal, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("AMÉLIORER", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }

                    // ÉQUIPER or DÉBLOQUER Button
                    if (isEquipped) {
                        Button(
                            onClick = { /* Already equipped */ },
                            colors = ButtonDefaults.buttonColors(containerColor = TacticalTealDark, contentColor = TacticalTeal),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1.2f).height(44.dp).testTag("armory_equipped_btn")
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Equipped", tint = TacticalTeal, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ÉQUIPÉ", fontSize = 12.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                        }
                    } else if (isUnlocked) {
                        Button(
                            onClick = { onEquipWeapon(selectedWeaponId) },
                            colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1.2f).height(44.dp).testTag("armory_equip_btn")
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Equip", tint = Color.Black, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ÉQUIPER", fontSize = 12.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                        }
                    } else {
                        val canAfford = playerGold >= selectedWeaponSpec.costGold && playerGems >= selectedWeaponSpec.costGems
                        Button(
                            onClick = { onUnlockWeapon(selectedWeaponId) },
                            enabled = canAfford,
                            colors = ButtonDefaults.buttonColors(containerColor = TacticalGold, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1.2f).height(44.dp).testTag("armory_unlock_btn")
                        ) {
                            Icon(Icons.Default.LockOpen, contentDescription = "Unlock", tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "DÉBLOQUER (${selectedWeaponSpec.costGold} OR)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }

    // Customization Camouflage Dialog
    if (showCustomizationDialog) {
        AlertDialog(
            onDismissRequest = { showCustomizationDialog = false },
            containerColor = TacticalSurfaceDark,
            title = {
                Text(
                    text = "PERSONNALISATION TACTIQUE : ${selectedWeaponSpec.name.uppercase()}",
                    style = TextStyle(color = TacticalAmber, fontSize = 14.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Camouflages militaires disponibles :", color = TextSecondary, fontSize = 11.sp)
                    val camos = listOf("Camouflage Forêt Nordique", "Digital Désert Opérationnel", "Carbone Noir Black Ops", "Artique Neige Frigide", "Tigre Doré Vétéran")
                    camos.forEachIndexed { idx, camo ->
                        Surface(
                            color = if (idx == 0) TacticalAmber.copy(alpha = 0.2f) else TacticalDark,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, if (idx == 0) TacticalAmber else TacticalBorder),
                            modifier = Modifier.fillMaxWidth().clickable { showCustomizationDialog = false }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(camo, color = TextPrimary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                if (idx == 0) {
                                    Text("ACTIF", color = TacticalAmber, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                } else {
                                    Text("ÉQUIPER", color = TacticalTeal, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCustomizationDialog = false }) {
                    Text("FERMER", color = TacticalAmber, fontFamily = FontFamily.Monospace)
                }
            }
        )
    }

    // Gunsmith Upgrade Dialog
    if (showUpgradeDialog) {
        val upgradeCost = damageLevel * 1200
        val canUpgrade = playerGold >= upgradeCost

        AlertDialog(
            onDismissRequest = { showUpgradeDialog = false },
            containerColor = TacticalSurfaceDark,
            title = {
                Text(
                    text = "AMÉLIORATION DU SYSTÈME D'ARME",
                    style = TextStyle(color = TacticalTeal, fontSize = 14.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    UpgradeRow(
                        title = "Canon Lourd (+Dégâts)",
                        level = damageLevel,
                        cost = upgradeCost,
                        canAfford = canUpgrade,
                        onUpgrade = { onUpgradeStat(selectedWeaponId, "damage", upgradeCost) }
                    )
                    UpgradeRow(
                        title = "Crosse Ergonomique (+Stabilité)",
                        level = stabilityLevel,
                        cost = stabilityLevel * 1000,
                        canAfford = playerGold >= stabilityLevel * 1000,
                        onUpgrade = { onUpgradeStat(selectedWeaponId, "stability", stabilityLevel * 1000) }
                    )
                    UpgradeRow(
                        title = "Culasse Légère (-Temps Rechargement)",
                        level = reloadLevel,
                        cost = reloadLevel * 800,
                        canAfford = playerGold >= reloadLevel * 800,
                        onUpgrade = { onUpgradeStat(selectedWeaponId, "reload", reloadLevel * 800) }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showUpgradeDialog = false }) {
                    Text("TERMINER", color = TacticalAmber, fontFamily = FontFamily.Monospace)
                }
            }
        )
    }
}

@Composable
private fun TacticalSlotBadge(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Surface(
        color = TacticalDark.copy(alpha = 0.9f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, TacticalBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = title, tint = TacticalTeal, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(3.dp))
            Text(title, style = TextStyle(color = TextSecondary, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace))
        }
    }
}

@Composable
private fun SegmentedStatBar(
    label: String,
    value: Int,
    maxVal: Int,
    isPercentage: Boolean = false,
    isInverse: Boolean = false,
    suffix: String = "",
    color: Color = TacticalAmber
) {
    val fraction = (value.toFloat() / maxVal.toFloat()).coerceIn(0.05f, 1f)
    val displayVal = if (isPercentage) "$value%" else if (suffix == "s") "%.1fs".format(value / 10f) else "$value$suffix"

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = TextStyle(color = TextMuted, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace))
            Text(displayVal, style = TextStyle(color = TextPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace))
        }
        Spacer(modifier = Modifier.height(2.dp))
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(2.5.dp)),
            color = color,
            trackColor = TacticalSurfaceHighlight
        )
    }
}

@Composable
private fun UpgradeRow(
    title: String,
    level: Int,
    cost: Int,
    canAfford: Boolean,
    onUpgrade: () -> Unit
) {
    Surface(
        color = TacticalDark,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, TacticalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(title, style = TextStyle(color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace))
                Text("Niveau actuel : Lvl $level / 10", style = TextStyle(color = TacticalTeal, fontSize = 9.sp))
            }
            Button(
                onClick = onUpgrade,
                enabled = canAfford,
                colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber, contentColor = Color.Black),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text("$cost OR", fontSize = 10.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
            }
        }
    }
}
