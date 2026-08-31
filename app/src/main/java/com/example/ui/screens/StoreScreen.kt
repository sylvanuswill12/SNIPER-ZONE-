package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.db.PlayerEntity
import com.example.ui.theme.*

@Composable
fun StoreScreen(
    player: PlayerEntity?,
    onBuyCrate: (type: String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(TacticalDark)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        // Black Market Header
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Surface(
                        color = TacticalAmber,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "MARCHÉ NOIR & LOGISTIQUE",
                            style = TextStyle(
                                color = Color.Black,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "LIVRAISONS D'ARMEMENT & CAISSES",
                        style = TextStyle(
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                    )
                    Text(
                        text = "Ravitaillement tactique, caisses d'armes d'élite et packs de ressources.",
                        style = TextStyle(color = TextSecondary, fontSize = 12.sp)
                    )
                }
            }
        }

        // Free Supply Drop (Daily Ad / Free Crate)
        item {
            StoreItemCard(
                title = "Largage de Ravitaillement Quotidien",
                description = "Contient : 800 Or + 5 Gemmes tactiques",
                priceLabel = "GRATUIT (QG)",
                containerColor = TacticalGreenDark,
                accentColor = TacticalGreen,
                onBuy = { onBuyCrate("FREE") },
                tag = "store_free_crate"
            )
        }

        // Silver Tactical Crate
        item {
            StoreItemCard(
                title = "Caisse de Tireur d'Élite Argent",
                description = "Contient : 5,000 Or + 20 Gemmes d'amélioration",
                priceLabel = "2.99 € / 5000 OR",
                containerColor = TacticalSurfaceDark,
                accentColor = TacticalTeal,
                onBuy = { onBuyCrate("SILVER") },
                tag = "store_silver_crate"
            )
        }

        // Gold Special Ops Crate
        item {
            StoreItemCard(
                title = "Coffre d'Opérateur Or Black Ops",
                description = "Contient : 15,000 Or + 80 Gemmes + Pièces légendaires",
                priceLabel = "7.99 € / 15000 OR",
                containerColor = TacticalSurfaceDark,
                accentColor = TacticalAmber,
                onBuy = { onBuyCrate("GOLD") },
                tag = "store_gold_crate"
            )
        }

        // Diamond Apex Arsenal Crate
        item {
            StoreItemCard(
                title = "Arsenal Complet Apex Diamant",
                description = "Contient : 50,000 Or + 300 Gemmes + Prototype Railgun",
                priceLabel = "19.99 € / 50000 OR",
                containerColor = TacticalAmberDark.copy(alpha = 0.25f),
                accentColor = TacticalAmber,
                onBuy = { onBuyCrate("DIAMOND") },
                tag = "store_diamond_crate"
            )
        }

        // VIP Pass & No-Ads
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = TacticalSurfaceDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, TacticalTeal),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PASS ÉLITE VIP SANS PUB",
                            style = TextStyle(
                                color = TacticalTeal,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                        Text(
                            text = "Supprime toutes les publicités forcées + double permanent des gains de mission.",
                            style = TextStyle(color = TextSecondary, fontSize = 11.sp)
                        )
                    }

                    Button(
                        onClick = { onBuyCrate("DIAMOND") },
                        colors = ButtonDefaults.buttonColors(containerColor = TacticalTeal),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("buy_vip_pass_btn")
                    ) {
                        Text(
                            text = "4.99 €",
                            style = TextStyle(
                                color = Color.Black,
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

@Composable
private fun StoreItemCard(
    title: String,
    description: String,
    priceLabel: String,
    containerColor: Color,
    accentColor: Color,
    onBuy: () -> Unit,
    tag: String
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = TextStyle(
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = description,
                    style = TextStyle(
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                )
            }

            Button(
                onClick = onBuy,
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag(tag)
            ) {
                Text(
                    text = priceLabel,
                    style = TextStyle(
                        color = Color.Black,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                )
            }
        }
    }
}
