package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.util.LocalAppStrings
import com.example.ui.theme.HesabTheme

@Composable
fun LockScreenOverlay(
    hasRecoveryPhrase: Boolean,
    cooldownSecondsLeft: Int,
    pinError: String,
    biometricEnabled: Boolean,
    canUseBiometric: Boolean,
    onBiometricRequest: () -> Unit,
    onUnlockAttempt: (String) -> Unit,
    onVerifyRecovery: (String) -> Boolean,
    onResetApp: () -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    var pinInput by remember { mutableStateOf("") }
    var showForgotDialog by remember { mutableStateOf(false) }

    LaunchedEffect(biometricEnabled, canUseBiometric) {
        if (biometricEnabled && canUseBiometric && cooldownSecondsLeft == 0) {
            onBiometricRequest()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF0B131E), Color(0xFF142030))
                )
            )
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = hc.card),
            border = BorderStroke(1.dp, hc.cardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HesabLogoMark(size = 80.dp)
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = str.appName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = hc.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = str.enterPinPrompt,
                    style = MaterialTheme.typography.bodySmall,
                    color = hc.textSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { if (it.length <= 16) pinInput = it },
                    placeholder = {
                        Text(
                            "••••",
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (cooldownSecondsLeft == 0 && pinInput.isNotEmpty()) {
                                onUnlockAttempt(pinInput)
                            }
                        }
                    ),
                    singleLine = true,
                    textStyle = TextStyle(
                        fontSize = 22.sp,
                        letterSpacing = 6.sp,
                        textAlign = TextAlign.Center,
                        color = hc.textPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("unlock_pin_input")
                )

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onUnlockAttempt(pinInput) },
                    enabled = cooldownSecondsLeft == 0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = hc.gold,
                        contentColor = hc.onGold
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("unlock_button")
                ) {
                    Text(
                        text = if (cooldownSecondsLeft > 0) str.waitSeconds(cooldownSecondsLeft) else str.unlockBtn,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (biometricEnabled && canUseBiometric) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FilledTonalButton(
                        onClick = onBiometricRequest,
                        enabled = cooldownSecondsLeft == 0,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = hc.surfaceElevated,
                            contentColor = hc.gold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("biometric_unlock_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fingerprint,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(str.biometricUnlockBtn, fontWeight = FontWeight.Bold)
                    }
                }

                if (pinError.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = pinError,
                        color = hc.red,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = { showForgotDialog = true },
                    modifier = Modifier
                        .heightIn(min = 46.dp)
                        .testTag("forgot_pin_button")
                ) {
                    Text(
                        text = str.forgotPinLink,
                        textDecoration = TextDecoration.Underline,
                        color = hc.gold,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                BmSoftBrandText(fontSize = 12.sp)
            }
        }
    }

    if (showForgotDialog) {
        if (hasRecoveryPhrase) {
            var recoveryInput by remember { mutableStateOf("") }
            var recoveryError by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { showForgotDialog = false },
                containerColor = hc.card,
                title = { Text(str.recoverAccessTitle, color = hc.textPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = str.recoverAccessPrompt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = hc.textSecondary
                        )
                        OutlinedTextField(
                            value = recoveryInput,
                            onValueChange = {
                                recoveryInput = it
                                recoveryError = ""
                            },
                            textStyle = MaterialTheme.typography.bodyLarge,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        )
                        if (recoveryError.isNotBlank()) {
                            Text(
                                text = recoveryError,
                                color = hc.red,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (onVerifyRecovery(recoveryInput)) {
                                showForgotDialog = false
                            } else {
                                recoveryError = str.wrongRecoveryError
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = hc.gold, contentColor = hc.onGold),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(str.unlockAccessBtn, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showForgotDialog = false },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(str.cancel, color = hc.textSecondary)
                    }
                }
            )
        } else {
            AlertDialog(
                onDismissRequest = { showForgotDialog = false },
                containerColor = hc.card,
                title = { Text(str.forgotPinTitle, color = hc.textPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        text = str.noRecoveryHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = hc.textSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onResetApp()
                            showForgotDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = hc.red,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(str.resetAppBtn, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showForgotDialog = false },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(str.backBtn, color = hc.textSecondary)
                    }
                }
            )
        }
    }
}
