package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameContent
import com.example.db.PlayerEntity
import com.example.db.SkillRankEntity
import com.example.model.TacticalSkillInfo
import com.example.ui.theme.*

@Composable
fun SkillTreeScreen(
    player: PlayerEntity?,
    skillRanks: List<SkillRankEntity>,
    onUpgradeSkill: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val skillsCatalog = GameContent.skillsCatalog
    val availablePoints = player?.skillPoints ?: 0

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(TacticalDark)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        // Skill Points Header Summary Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(TacticalAmberDark.copy(alpha = 0.25f))
                                .border(1.dp, TacticalAmber, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.MilitaryTech,
                                contentDescription = "Skills",
                                tint = TacticalAmber,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "APTITUDES D'ÉLITE",
                                style = TextStyle(
                                    color = TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                            Text(
                                text = "Points disponibles : $availablePoints PT(S)",
                                style = TextStyle(
                                    color = TacticalAmber,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Surface(
                        color = TacticalSurfaceElevated,
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, TacticalTeal)
                    ) {
                        Text(
                            text = "+2 PT / NIVEAU",
                            style = TextStyle(
                                color = TacticalTeal,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Skills List
        items(skillsCatalog) { skill ->
            val rankEntity = skillRanks.find { it.skillId == skill.id }
            val currentLvl = rankEntity?.currentLevel ?: 0
            val isMaxed = currentLvl >= skill.maxLevel
            val canUpgrade = availablePoints > 0 && !isMaxed

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (currentLvl > 0) TacticalAmber.copy(alpha = 0.5f) else TacticalBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("skill_card_${skill.id}")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (currentLvl > 0) TacticalAmberDark else TacticalSurfaceElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    tint = if (currentLvl > 0) TacticalAmber else TextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = skill.name,
                                    style = TextStyle(
                                        color = TextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "Rang $currentLvl / ${skill.maxLevel}",
                                    style = TextStyle(
                                        color = TacticalAmber,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                )
                            }
                        }

                        Button(
                            onClick = { onUpgradeSkill(skill.id) },
                            enabled = canUpgrade,
                            colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("upgrade_skill_${skill.id}")
                        ) {
                            Text(
                                text = if (isMaxed) "MAX" else "AMÉLIORER (1 PT)",
                                style = TextStyle(
                                    color = if (canUpgrade) Color.Black else TextMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = skill.description,
                        style = TextStyle(color = TextSecondary, fontSize = 12.sp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Progress level pips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (i in 1..skill.maxLevel) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(2.5.dp))
                                    .background(if (i <= currentLvl) TacticalAmber else TacticalSurfaceElevated)
                            )
                        }
                    }
                }
            }
        }
    }
}
