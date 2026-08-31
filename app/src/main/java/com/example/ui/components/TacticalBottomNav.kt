package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import com.example.ui.viewmodel.GameScreen

data class NavItem(
    val screen: GameScreen,
    val label: String,
    val icon: ImageVector,
    val tag: String
)

@Composable
fun TacticalBottomNav(
    currentScreen: GameScreen,
    onSelectScreen: (GameScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        NavItem(GameScreen.HOME_HQ, "QG Base", Icons.Default.Home, "nav_hq"),
        NavItem(GameScreen.MISSION_MAP, "Missions", Icons.Default.Explore, "nav_missions"),
        NavItem(GameScreen.ARMORY_GUNSMITH, "Armurerie", Icons.Default.Shield, "nav_armory"),
        NavItem(GameScreen.SKILL_TREE, "Aptitudes", Icons.Default.MilitaryTech, "nav_skills"),
        NavItem(GameScreen.OPERATIONS_DAILY, "Défis", Icons.Default.Assignment, "nav_operations"),
        NavItem(GameScreen.BLACK_MARKET_STORE, "Boutique", Icons.Default.ShoppingCart, "nav_store")
    )

    NavigationBar(
        containerColor = BentoSurfaceDark,
        contentColor = BentoTextPrimary,
        windowInsets = WindowInsets.navigationBars,
        modifier = modifier.drawBehind {
            drawLine(
                color = BentoBorder,
                start = Offset(0f, 0f),
                end = Offset(size.width, 0f),
                strokeWidth = 1.dp.toPx()
            )
        }
    ) {
        items.forEach { item ->
            val isSelected = currentScreen == item.screen
            NavigationBarItem(
                selected = isSelected,
                onClick = { onSelectScreen(item.screen) },
                icon = {
                    Icon(
                        item.icon,
                        contentDescription = item.label,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = { Text(item.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BentoPrimary,
                    selectedTextColor = BentoPrimary,
                    indicatorColor = BentoNavIndicator,
                    unselectedIconColor = BentoTextSecondary,
                    unselectedTextColor = BentoTextSecondary
                ),
                modifier = Modifier.testTag(item.tag)
            )
        }
    }
}

