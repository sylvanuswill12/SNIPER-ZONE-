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
import com.example.db.MissionRecordEntity
import com.example.model.ChapterInfo
import com.example.model.MissionIntel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MissionMapScreen(
    selectedChapterId: Int,
    missionRecords: List<MissionRecordEntity>,
    onSelectChapter: (Int) -> Unit,
    onStartMission: (MissionIntel) -> Unit,
    onReplayChapterPrologue: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val chapters = GameContent.chapters
    val allMissions = remember { GameContent.getAllMissions() }
    val currentChapter = chapters.find { it.id == selectedChapterId } ?: chapters.first()
    val chapterMissions = allMissions.filter { it.chapterId == selectedChapterId }

    val totalStarsEarned = missionRecords.sumOf { it.starsEarned }

    var inspectingMission by remember { mutableStateOf<MissionIntel?>(null) }

    Box(modifier = modifier.fillMaxSize().background(TacticalDark)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Theater Header Banner
            item {
                Card(
                    shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_combat_theater),
                            contentDescription = "Combat Theater",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color(0xAA000000), TacticalSurfaceDark)
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "THÉÂTRE DES OPÉRATIONS",
                                        style = TextStyle(
                                            color = TacticalAmber,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    )
                                    Text(
                                        text = "${currentChapter.id}. ${currentChapter.name.uppercase()}",
                                        style = TextStyle(
                                            color = TextPrimary,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    )
                                    Text(
                                        text = currentChapter.location,
                                        style = TextStyle(
                                            color = TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Replay Chapter Prologue Button
                                    Surface(
                                        color = TacticalSurfaceDark.copy(alpha = 0.85f),
                                        shape = RoundedCornerShape(8.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, TacticalTeal),
                                        modifier = Modifier.clickable { onReplayChapterPrologue(currentChapter.id) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Default.Movie,
                                                contentDescription = "Prologue",
                                                tint = TacticalTeal,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "PROLOGUE",
                                                style = TextStyle(
                                                    color = TacticalTeal,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            )
                                        }
                                    }

                                    Surface(
                                        color = TacticalSurfaceElevated,
                                        shape = RoundedCornerShape(8.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, TacticalAmber)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Default.Star,
                                                contentDescription = "Stars",
                                                tint = TacticalAmber,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "$totalStarsEarned / 180",
                                                style = TextStyle(
                                                    color = TextPrimary,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Chapter Selector Carousel
            item {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Text(
                        text = "CHAPITRES DE CAMPAGNE",
                        style = TextStyle(
                            color = TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        ),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        items(chapters) { chap ->
                            val isSelected = chap.id == selectedChapterId
                            val isLocked = totalStarsEarned < chap.minStarsRequired

                            Surface(
                                color = if (isSelected) TacticalAmberDark else TacticalSurfaceDark,
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) TacticalAmber else TacticalBorder
                                ),
                                modifier = Modifier
                                    .clickable(enabled = !isLocked) { onSelectChapter(chap.id) }
                                    .testTag("chapter_tab_${chap.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (isLocked) {
                                            Icon(
                                                Icons.Default.Lock,
                                                contentDescription = "Locked",
                                                tint = TextMuted,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                        }
                                        Text(
                                            text = "CHAPITRE ${chap.id}",
                                            style = TextStyle(
                                                color = if (isSelected) Color.Black else (if (isLocked) TextMuted else TacticalAmber),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        )
                                    }
                                    Text(
                                        text = chap.name,
                                        style = TextStyle(
                                            color = if (isSelected) Color.White else (if (isLocked) TextMuted else TextPrimary),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    if (isLocked) {
                                        Text(
                                            text = "${chap.minStarsRequired} ★ requises",
                                            style = TextStyle(
                                                color = TextMuted,
                                                fontSize = 10.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Missions List of the Selected Chapter
            item {
                Text(
                    text = "MISSIONS DISPONIBLES (${chapterMissions.size})",
                    style = TextStyle(
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    ),
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
                )
            }

            items(chapterMissions) { mission ->
                val record = missionRecords.find { it.missionId == mission.id }
                val stars = record?.starsEarned ?: 0
                val isCompleted = record?.isCompleted ?: false

                MissionCard(
                    mission = mission,
                    stars = stars,
                    isCompleted = isCompleted,
                    onInspect = { inspectingMission = mission }
                )
            }
        }

        // Detailed Mission Briefing Modal Bottom Sheet
        if (inspectingMission != null) {
            val mission = inspectingMission!!
            ModalBottomSheet(
                onDismissRequest = { inspectingMission = null },
                containerColor = TacticalSurfaceDark,
                contentColor = TextPrimary
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .navigationBarsPadding()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (mission.isBossMission) TacticalRed else TacticalAmber,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = if (mission.isBossMission) "BOSS • CIBLE PRIORITAIRE" else "MISSION ${mission.missionNumber}",
                                style = TextStyle(
                                    color = Color.Black,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        Text(
                            text = "${mission.distanceMeters} MÈTRES",
                            style = TextStyle(
                                color = TacticalTeal,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = mission.title,
                        style = TextStyle(
                            color = TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black
                        )
                    )

                    Text(
                        text = mission.briefing,
                        style = TextStyle(
                            color = TextSecondary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        ),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    // Target Intel Card
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = TacticalSurfaceElevated),
                        border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = "Target",
                                    tint = TacticalRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "DOSSIER CIBLE : ${mission.targetName.uppercase()}",
                                    style = TextStyle(
                                        color = TacticalRed,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                )
                            }
                            Text(
                                text = "Rôle : ${mission.targetRole}",
                                style = TextStyle(color = TextPrimary, fontSize = 12.sp)
                            )
                            Text(
                                text = "Signalement : ${mission.targetClue}",
                                style = TextStyle(color = TacticalAmber, fontSize = 12.sp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Mission Intel Grid (Wind & Rewards)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IntelPill("VENT", "${String.format("%.1f", mission.windSpeedMps)} m/s", Icons.Default.Air)
                        IntelPill("RÉCOMPENSE", "+${mission.rewardGold} OR", Icons.Default.MonetizationOn)
                        IntelPill("BONUS", "+${mission.rewardGems} GEMMES", Icons.Default.Diamond)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Big Deploy Button
                    Button(
                        onClick = {
                            val targetM = mission
                            inspectingMission = null
                            onStartMission(targetM)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("deploy_mission_confirm_btn")
                    ) {
                        Icon(
                            Icons.Default.PlayArrow,
                            contentDescription = "Deploy",
                            tint = Color.Black,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ENGAGER LE TIR (DÉPLOYER)",
                            style = TextStyle(
                                color = Color.Black,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun MissionCard(
    mission: MissionIntel,
    stars: Int,
    isCompleted: Boolean,
    onInspect: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (mission.isBossMission) TacticalRed.copy(alpha = 0.6f) else TacticalBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onInspect() }
            .testTag("mission_item_${mission.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                // Mission Number Badge
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (mission.isBossMission) TacticalRedDark else TacticalSurfaceElevated)
                        .border(1.dp, if (mission.isBossMission) TacticalRed else TacticalBorder, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (mission.isBossMission) "BOSS" else "#${mission.missionNumber}",
                        style = TextStyle(
                            color = if (mission.isBossMission) Color.White else TacticalAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = mission.title,
                        style = TextStyle(
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "${mission.targetName} • ${mission.distanceMeters}m",
                        style = TextStyle(
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    )

                    // Stars rating
                    Row(modifier = Modifier.padding(top = 4.dp)) {
                        for (s in 1..3) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = "Star",
                                tint = if (s <= stars) TacticalAmber else TacticalBorder,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // Reward preview and Action
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "+${mission.rewardGold} OR",
                    style = TextStyle(
                        color = TacticalAmber,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                )
                Surface(
                    color = if (isCompleted) TacticalGreen.copy(alpha = 0.2f) else TacticalAmber.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = if (isCompleted) "TERMINÉ" else "JOUER",
                        style = TextStyle(
                            color = if (isCompleted) TacticalGreen else TacticalAmber,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        ),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun IntelPill(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Surface(
        color = TacticalSurfaceElevated,
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder),
        modifier = Modifier.width(100.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = TacticalTeal, modifier = Modifier.size(16.dp))
            Text(text = label, style = TextStyle(color = TextSecondary, fontSize = 9.sp))
            Text(
                text = value,
                style = TextStyle(
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            )
        }
    }
}
