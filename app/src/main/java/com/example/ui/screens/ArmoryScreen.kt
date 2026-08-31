package com.example.ui.screens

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

    val selectedWeaponSpec = weaponsCatalog.find { it.id == selectedWeaponId } ?: weaponsCatalog.first()
    val selectedWeaponProgress = weapons.find { it.weaponId == selectedWeaponId }

    val isUnlocked = selectedWeaponProgress?.isUnlocked ?: false
    val isEquipped = player?.equippedWeaponId == selectedWeaponId

    val playerGold = player?.gold ?: 0
    val playerGems = player?.gems ?: 0

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(TacticalDark)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        // Real Weapon Showcase Artwork
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, TacticalBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(220.dp)) {
                    Image(
                        painter = painterResource(
                            id = if (selectedWeaponSpec.imageRes != 0) selectedWeaponSpec.imageRes else R.drawable.img_weapons_showcase
                        ),
                        contentDescription = selectedWeaponSpec.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0x22000000),
                                        Color(0x88000000),
                                        Color(0xE60D0E15)
                                    )
                                )
                            )
                    )

                    // Top badges (Manufacturer & Classification)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = TacticalSurfaceDark.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(6.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Verified,
                                    contentDescription = "Manufacturer",
                                    tint = TacticalTeal,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = selectedWeaponSpec.manufacturer.uppercase(),
                                    style = TextStyle(
                                        color = TextPrimary,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                )
                            }
                        }

                        Surface(
                            color = TacticalAmber,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = selectedWeaponSpec.typeName.uppercase(),
                                style = TextStyle(
                                    color = Color.Black,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Bottom info block
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = selectedWeaponSpec.name.uppercase(),
                            style = TextStyle(
                                color = TextPrimary,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "CALIBRE : ${selectedWeaponSpec.caliber}",
                            style = TextStyle(
                                color = TacticalAmber,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = selectedWeaponSpec.description,
                            style = TextStyle(
                                color = TextSecondary,
                                fontSize = 11.sp
                            ),
                            maxLines = 2
                        )
                    }
                }
            }
        }

        // Weapon Selector Horizontal Carousel with Real Thumbnails
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(weaponsCatalog) { weapon ->
                    val isSelected = weapon.id == selectedWeaponId
                    val prog = weapons.find { it.weaponId == weapon.id }
                    val unlocked = prog?.isUnlocked ?: false
                    val equipped = player?.equippedWeaponId == weapon.id

                    Surface(
                        color = if (isSelected) TacticalAmberDark.copy(alpha = 0.85f) else TacticalSurfaceDark,
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.5.dp,
                            if (isSelected) TacticalAmber else (if (equipped) TacticalTeal else TacticalBorder)
                        ),
                        modifier = Modifier
                            .width(160.dp)
                            .clickable { selectedWeaponId = weapon.id }
                            .testTag("armory_weapon_${weapon.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp)
                        ) {
                            // Rifle Real Thumbnail Box
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(TacticalDark)
                            ) {
                                if (weapon.imageRes != 0) {
                                    Image(
                                        painter = painterResource(id = weapon.imageRes),
                                        contentDescription = weapon.name,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, Color(0x66000000))
                                            )
                                        )
                                )

                                // Status Icon Badge overlay
                                if (!unlocked) {
                                    Surface(
                                        color = Color(0xCC000000),
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(20.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.Lock,
                                                contentDescription = "Locked",
                                                tint = TacticalAmber,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                } else if (equipped) {
                                    Surface(
                                        color = TacticalTeal,
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(20.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.Check,
                                                contentDescription = "Equipped",
                                                tint = Color.Black,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = weapon.name,
                                style = TextStyle(
                                    color = if (isSelected) Color.White else (if (unlocked) TextPrimary else TextMuted),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = weapon.caliber,
                                style = TextStyle(
                                    color = if (isSelected) TacticalAmber else TextSecondary,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Equip / Unlock Action Button
        item {
            if (!isUnlocked) {
                Button(
                    onClick = { onUnlockWeapon(selectedWeaponSpec.id) },
                    enabled = playerGold >= selectedWeaponSpec.costGold && playerGems >= selectedWeaponSpec.costGems,
                    colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("unlock_weapon_btn")
                ) {
                    Icon(
                        Icons.Default.LockOpen,
                        contentDescription = "Unlock",
                        tint = Color.Black,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DÉBLOQUER : ${selectedWeaponSpec.costGold} OR ${if (selectedWeaponSpec.costGems > 0) "+ ${selectedWeaponSpec.costGems} GEMMES" else ""}",
                        style = TextStyle(
                            color = Color.Black,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            } else if (!isEquipped) {
                Button(
                    onClick = { onEquipWeapon(selectedWeaponSpec.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = TacticalTeal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("equip_weapon_btn")
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Equip",
                        tint = Color.Black,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ÉQUIPER POUR LE COMBAT",
                        style = TextStyle(
                            color = Color.Black,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            } else {
                Surface(
                    color = TacticalTealDark.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, TacticalTeal),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Active", tint = TacticalTeal, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "FUSIL ACTUELLEMENT ÉQUIPÉ",
                            style = TextStyle(
                                color = TacticalTeal,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }
                }
            }
        }

        // Stats Upgrades Panel
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "AMÉLIORATION DES MODULES DE TIR",
                        style = TextStyle(
                            color = TacticalAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val dmgLvl = selectedWeaponProgress?.damageLevel ?: 1
                    val dmgCost = dmgLvl * 1200
                    UpgradeStatRow(
                        title = "Dégâts & Pénétration",
                        level = dmgLvl,
                        progress = dmgLvl / 10f,
                        valueLabel = "${selectedWeaponSpec.baseDamage + (dmgLvl - 1) * 40} DMG",
                        costGold = dmgCost,
                        canUpgrade = isUnlocked && playerGold >= dmgCost && dmgLvl < 10,
                        onUpgrade = { onUpgradeStat(selectedWeaponSpec.id, "DAMAGE", dmgCost) },
                        tag = "upgrade_dmg"
                    )

                    val stabLvl = selectedWeaponProgress?.stabilityLevel ?: 1
                    val stabCost = stabLvl * 900
                    UpgradeStatRow(
                        title = "Stabilité & Contrôle du Souffle",
                        level = stabLvl,
                        progress = stabLvl / 10f,
                        valueLabel = "${((selectedWeaponSpec.baseStability + (stabLvl - 1) * 0.04f) * 100).toInt()}%",
                        costGold = stabCost,
                        canUpgrade = isUnlocked && playerGold >= stabCost && stabLvl < 10,
                        onUpgrade = { onUpgradeStat(selectedWeaponSpec.id, "STABILITY", stabCost) },
                        tag = "upgrade_stab"
                    )

                    val relLvl = selectedWeaponProgress?.reloadLevel ?: 1
                    val relCost = relLvl * 800
                    UpgradeStatRow(
                        title = "Cadence de Réarmement",
                        level = relLvl,
                        progress = relLvl / 10f,
                        valueLabel = "${String.format("%.1f", (selectedWeaponSpec.baseReloadSec - (relLvl - 1) * 0.15f).coerceAtLeast(0.8f))}s",
                        costGold = relCost,
                        canUpgrade = isUnlocked && playerGold >= relCost && relLvl < 10,
                        onUpgrade = { onUpgradeStat(selectedWeaponSpec.id, "RELOAD", relCost) },
                        tag = "upgrade_reload"
                    )

                    val zoomLvl = selectedWeaponProgress?.zoomLevel ?: 1
                    val zoomCost = zoomLvl * 1000
                    UpgradeStatRow(
                        title = "Lunette & Grossissement Optique",
                        level = zoomLvl,
                        progress = zoomLvl / 10f,
                        valueLabel = "${String.format("%.1f", selectedWeaponSpec.maxZoom + (zoomLvl - 1) * 1.2f)}x",
                        costGold = zoomCost,
                        canUpgrade = isUnlocked && playerGold >= zoomCost && zoomLvl < 10,
                        onUpgrade = { onUpgradeStat(selectedWeaponSpec.id, "ZOOM", zoomCost) },
                        tag = "upgrade_zoom"
                    )
                }
            }
        }
    }
}

@Composable
private fun UpgradeStatRow(
    title: String,
    level: Int,
    progress: Float,
    valueLabel: String,
    costGold: Int,
    canUpgrade: Boolean,
    onUpgrade: () -> Unit,
    tag: String
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = title,
                    style = TextStyle(color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Niveau $level/10 • $valueLabel",
                    style = TextStyle(color = TacticalTeal, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                )
            }

            Button(
                onClick = onUpgrade,
                enabled = canUpgrade,
                colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.testTag(tag)
            ) {
                Text(
                    text = if (level >= 10) "MAX" else "$costGold OR",
                    style = TextStyle(
                        color = if (canUpgrade) Color.Black else TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = TacticalAmber,
            trackColor = TacticalSurfaceElevated
        )
    }
}
