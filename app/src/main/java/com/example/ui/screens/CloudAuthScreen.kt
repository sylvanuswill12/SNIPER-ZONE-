package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.db.PlayerEntity
import com.example.ui.theme.*

enum class AuthMode {
    REGISTER,
    LOGIN
}

/**
 * Tactical Military Cloud Database Authentication & Operator Registration Screen.
 * Connects the player profile, marksman rankings, armory unlocks, and mission data
 * to the secure Cloud Database.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloudAuthScreen(
    player: PlayerEntity?,
    isAuthenticating: Boolean,
    onAuthenticate: (callsign: String, email: String, unit: String, isCloudSync: Boolean) -> Unit,
    onQuickGuestPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    var authMode by remember { mutableStateOf(AuthMode.REGISTER) }

    var callsignInput by remember(player?.callsign) {
        mutableStateOf(player?.callsign ?: "Spectre-01")
    }
    var emailInput by remember(player?.cloudEmail) {
        mutableStateOf(player?.cloudEmail ?: "spectre01@sniperzone.hq")
    }
    var passwordInput by remember { mutableStateOf("••••••••") }
    var passwordVisible by remember { mutableStateOf(false) }

    var selectedUnit by remember(player?.specialUnit) {
        mutableStateOf(player?.specialUnit ?: "USMC Scout Sniper Recon")
    }
    var autoCloudSync by remember(player?.isCloudSynced) {
        mutableStateOf(player?.isCloudSynced ?: true)
    }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val specialUnitsList = listOf(
        "USMC Scout Sniper Recon",
        "SAS Special Operations 22nd",
        "Commandos Marine - Hubert",
        "GIGN Tireur Haute Précision",
        "Delta Force Operator"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF07090E))
    ) {
        // Satellite Cloud Backdrop
        Image(
            painter = painterResource(id = R.drawable.img_tactical_satellite),
            contentDescription = "Tactical Satellite Network",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Dark Gradients
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xCC07090E),
                            Color(0xEE07090E),
                            Color(0xFD07090E)
                        )
                    )
                )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Cloud Database Live Telemetry Badge
            item {
                Surface(
                    color = TacticalSurfaceDark.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(100.dp),
                    border = BorderStroke(1.dp, TacticalBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(TacticalTeal)
                        )
                        Text(
                            text = "CLOUD DATABASE : EN LIGNE • SERVEUR SÉCURISÉ (TLS 1.3) • PING: 24ms",
                            style = TextStyle(
                                color = TacticalTeal,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }
                }
            }

            // Main Title & Subtitle
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "TERMINAL D'ACCRÉDITATION MILITAIRE",
                        style = TextStyle(
                            color = TacticalAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 2.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (authMode == AuthMode.REGISTER) "ENRÔLEMENT RECRUE" else "CONNEXION OPÉRATEUR",
                        style = TextStyle(
                            color = TextPrimary,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Synchronisez vos statistiques de tir, armurerie et progression de rang sur le Cloud",
                        style = TextStyle(
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    )
                }
            }

            // Tabs (Enrôlement vs Connexion)
            item {
                Surface(
                    color = TacticalSurfaceDark,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        Surface(
                            color = if (authMode == AuthMode.REGISTER) TacticalAmber else Color.Transparent,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    authMode = AuthMode.REGISTER
                                    errorMessage = null
                                }
                                .testTag("tab_auth_register")
                        ) {
                            Text(
                                text = "ENRÔLEMENT RECRUE",
                                style = TextStyle(
                                    color = if (authMode == AuthMode.REGISTER) Color.Black else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                ),
                                modifier = Modifier
                                    .padding(vertical = 10.dp)
                                    .wrapContentWidth(Alignment.CenterHorizontally)
                            )
                        }

                        Surface(
                            color = if (authMode == AuthMode.LOGIN) TacticalAmber else Color.Transparent,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    authMode = AuthMode.LOGIN
                                    errorMessage = null
                                }
                                .testTag("tab_auth_login")
                        ) {
                            Text(
                                text = "CONNEXION OPÉRATEUR",
                                style = TextStyle(
                                    color = if (authMode == AuthMode.LOGIN) Color.Black else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                ),
                                modifier = Modifier
                                    .padding(vertical = 10.dp)
                                    .wrapContentWidth(Alignment.CenterHorizontally)
                            )
                        }
                    }
                }
            }

            // Form Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = TacticalDark.copy(alpha = 0.95f)),
                    border = BorderStroke(1.5.dp, TacticalBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Callsign Field
                        OutlinedTextField(
                            value = callsignInput,
                            onValueChange = { callsignInput = it },
                            label = { Text("INDICATIF OPÉRATEUR (CALLSIGN)") },
                            placeholder = { Text("Ex: Spectre-01, Viper-Lead...") },
                            leadingIcon = {
                                Icon(Icons.Default.Badge, contentDescription = "Callsign", tint = TacticalAmber)
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TacticalAmber,
                                unfocusedBorderColor = TacticalBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedLabelColor = TacticalAmber,
                                unfocusedLabelColor = TextSecondary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_callsign")
                        )

                        // Email / Cloud ID
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text("EMAIL MILITAIRE / ID CLOUD") },
                            placeholder = { Text("spectre01@sniperzone.hq") },
                            leadingIcon = {
                                Icon(Icons.Default.Cloud, contentDescription = "Email", tint = TacticalTeal)
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TacticalTeal,
                                unfocusedBorderColor = TacticalBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedLabelColor = TacticalTeal,
                                unfocusedLabelColor = TextSecondary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_email")
                        )

                        // Password Field
                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = { passwordInput = it },
                            label = { Text("MOT DE PASSE / ACCRÉDITATION") },
                            leadingIcon = {
                                Icon(Icons.Default.Lock, contentDescription = "Password", tint = TacticalAmber)
                            },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Toggle password",
                                        tint = TextSecondary
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TacticalAmber,
                                unfocusedBorderColor = TacticalBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedLabelColor = TacticalAmber,
                                unfocusedLabelColor = TextSecondary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_password")
                        )

                        // Unit Selection (Only on Register)
                        if (authMode == AuthMode.REGISTER) {
                            Text(
                                text = "UNITÉ D'ÉLITE D'AFFECTATION :",
                                style = TextStyle(
                                    color = TacticalAmber,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                specialUnitsList.take(3).forEach { unit ->
                                    val isSelected = selectedUnit == unit
                                    Surface(
                                        color = if (isSelected) TacticalAmberDark else TacticalSurfaceDark,
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(1.dp, if (isSelected) TacticalAmber else TacticalBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { selectedUnit = unit }
                                    ) {
                                        Text(
                                            text = unit.substringBefore(" -").substringBefore(" 22nd"),
                                            style = TextStyle(
                                                color = if (isSelected) Color.White else TextSecondary,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace
                                            ),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Cloud Auto-Sync Switch
                        Surface(
                            color = TacticalSurfaceDark,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, TacticalBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.CloudSync,
                                        contentDescription = "Sync",
                                        tint = TacticalTeal,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Synchronisation Cloud Database",
                                            style = TextStyle(color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            text = "Sauvegarde en temps réel de votre progression",
                                            style = TextStyle(color = TextSecondary, fontSize = 10.sp)
                                        )
                                    }
                                }
                                Switch(
                                    checked = autoCloudSync,
                                    onCheckedChange = { autoCloudSync = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.Black,
                                        checkedTrackColor = TacticalTeal
                                    )
                                )
                            }
                        }

                        // Error Message if any
                        errorMessage?.let { error ->
                            Surface(
                                color = TacticalRed.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, TacticalRed)
                            ) {
                                Text(
                                    text = error,
                                    style = TextStyle(color = TacticalRed, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Submit Button
                        Button(
                            onClick = {
                                if (callsignInput.isBlank()) {
                                    errorMessage = "Veuillez saisir un indicatif opérateur."
                                    return@Button
                                }
                                onAuthenticate(callsignInput, emailInput, selectedUnit, autoCloudSync)
                            },
                            enabled = !isAuthenticating,
                            colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_submit_cloud_auth")
                        ) {
                            if (isAuthenticating) {
                                CircularProgressIndicator(
                                    color = Color.Black,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.5.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "SYNCHRONISATION AU CLOUD DATABASE...",
                                    style = TextStyle(
                                        color = Color.Black,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace
                                    )
                                )
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        if (authMode == AuthMode.REGISTER) Icons.Default.AppRegistration else Icons.Default.Login,
                                        contentDescription = "Action",
                                        tint = Color.Black,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (authMode == AuthMode.REGISTER) "S'ENRÔLER & ACCÉDER AU QG ➔" else "CONNEXION AU QG TACTIQUE ➔",
                                        style = TextStyle(
                                            color = Color.Black,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    )
                                }
                            }
                        }

                        // Quick Guest Access
                        OutlinedButton(
                            onClick = onQuickGuestPlay,
                            enabled = !isAuthenticating,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, TacticalTeal.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TacticalTeal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("btn_guest_play")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Shield,
                                    contentDescription = "Guest",
                                    tint = TacticalTeal,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "DÉPLOIEMENT RAPIDE (OPÉRATEUR INVITÉ)",
                                    style = TextStyle(
                                        color = TacticalTeal,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Security Note
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.Security,
                        contentDescription = "Security",
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Protocole de sécurité militaire chiffré de bout en bout • Cloud Sync activé",
                        style = TextStyle(
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            }
        }
    }
}
