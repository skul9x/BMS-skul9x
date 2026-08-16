package com.example.bms_skul9x.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bms_skul9x.domain.model.BmsPasswordType
import com.example.bms_skul9x.ui.theme.AmberWarning
import com.example.bms_skul9x.ui.theme.CardBorder
import com.example.bms_skul9x.ui.theme.CardBorderHighlight
import com.example.bms_skul9x.ui.theme.CardSurface
import com.example.bms_skul9x.ui.theme.CardSurfaceElevated
import com.example.bms_skul9x.ui.theme.CoralRed
import com.example.bms_skul9x.ui.theme.CyanAccent
import com.example.bms_skul9x.ui.theme.DarkSlateBg
import com.example.bms_skul9x.ui.theme.EmeraldGreen
import com.example.bms_skul9x.ui.theme.TextPrimary
import com.example.bms_skul9x.ui.theme.TextSecondary
import com.example.bms_skul9x.ui.theme.TextTertiary

/**
 * Modern Material 3 Dialog allowing users to modify the hardware password on a JK-BMS device via 0x06 frame.
 *
 * @param macAddress MAC address of the connected BMS peripheral.
 * @param initialPasswordType Default password type (Connection PIN or Admin PIN).
 * @param isSubmitting True when command transmission is in flight.
 * @param errorMessage Inline error string if modification fails.
 * @param onDismiss Callback invoked when user cancels or dismisses dialog.
 * @param onConfirm Callback invoked with old password, new password, and selected password type.
 */
@Composable
fun ChangePasswordDialog(
    macAddress: String,
    initialPasswordType: BmsPasswordType = BmsPasswordType.CONNECTION,
    isSubmitting: Boolean = false,
    errorMessage: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (oldPassword: String, newPassword: String, type: BmsPasswordType) -> Unit
) {
    var selectedType by remember { mutableStateOf(initialPasswordType) }
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var oldPasswordVisible by remember { mutableStateOf(false) }
    var newPasswordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    val requiredLength = when (selectedType) {
        BmsPasswordType.CONNECTION -> 4
        BmsPasswordType.ADMIN -> 6
    }

    val isOldValid = (oldPassword.length == 4 || oldPassword.length == 6) && oldPassword.all { it.isDigit() }
    val isNewLengthValid = (newPassword.length == requiredLength) && newPassword.all { it.isDigit() }
    val isConfirmValid = confirmPassword == newPassword
    val isDifferentFromOld = newPassword != oldPassword && newPassword.isNotEmpty()

    val canSubmit = !isSubmitting &&
            isOldValid &&
            isNewLengthValid &&
            isConfirmValid &&
            isDifferentFromOld

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        icon = {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyanAccent.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.4f)),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.LockReset,
                        contentDescription = "Modify Password",
                        tint = CyanAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        },
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Change BMS Password",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                    ),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Hardware Target: $macAddress",
                    style = MaterialTheme.typography.bodySmall.copy(
                        platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                    ),
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Inline Error Banner
                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = CoralRed.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, CoralRed)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Error",
                                tint = CoralRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                                ),
                                color = CoralRed
                            )
                        }
                    }
                }

                // Password Type Selector Chips
                Text(
                    text = "Password Type",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                    ),
                    color = TextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedType == BmsPasswordType.CONNECTION,
                        onClick = {
                            selectedType = BmsPasswordType.CONNECTION
                            newPassword = ""
                            confirmPassword = ""
                        },
                        label = {
                            Text(
                                text = "Connection (4 Digits)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                                )
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Bluetooth,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = if (selectedType == BmsPasswordType.CONNECTION) DarkSlateBg else CyanAccent
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanAccent,
                            selectedLabelColor = DarkSlateBg,
                            containerColor = CardSurface,
                            labelColor = TextPrimary
                        ),
                        border = BorderStroke(1.dp, if (selectedType == BmsPasswordType.CONNECTION) CyanAccent else CardBorder),
                        modifier = Modifier.weight(1f)
                    )

                    FilterChip(
                        selected = selectedType == BmsPasswordType.ADMIN,
                        onClick = {
                            selectedType = BmsPasswordType.ADMIN
                            newPassword = ""
                            confirmPassword = ""
                        },
                        label = {
                            Text(
                                text = "Admin (6 Digits)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                                )
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = if (selectedType == BmsPasswordType.ADMIN) DarkSlateBg else CyanAccent
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanAccent,
                            selectedLabelColor = DarkSlateBg,
                            containerColor = CardSurface,
                            labelColor = TextPrimary
                        ),
                        border = BorderStroke(1.dp, if (selectedType == BmsPasswordType.ADMIN) CyanAccent else CardBorder),
                        modifier = Modifier.weight(1f)
                    )
                }

                // 1. Current / Old Password
                OutlinedTextField(
                    value = oldPassword,
                    onValueChange = { input ->
                        oldPassword = input.filter { it.isDigit() }.take(6)
                    },
                    label = { Text("Current Password") },
                    placeholder = { Text("Enter current PIN") },
                    singleLine = true,
                    visualTransformation = if (oldPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Next
                    ),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Current Password",
                            tint = CyanAccent
                        )
                    },
                    trailingIcon = {
                        val icon = if (oldPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                        IconButton(onClick = { oldPasswordVisible = !oldPasswordVisible }) {
                            Icon(imageVector = icon, contentDescription = null, tint = TextSecondary)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanAccent,
                        unfocusedBorderColor = CardBorderHighlight,
                        focusedLabelColor = CyanAccent,
                        unfocusedLabelColor = TextSecondary,
                        cursorColor = CyanAccent,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // 2. New Password
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { input ->
                        newPassword = input.filter { it.isDigit() }.take(requiredLength)
                    },
                    label = { Text("New $requiredLength-Digit PIN") },
                    placeholder = { Text("Enter new PIN") },
                    singleLine = true,
                    visualTransformation = if (newPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Next
                    ),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = "New Password",
                            tint = CyanAccent
                        )
                    },
                    trailingIcon = {
                        val icon = if (newPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                        IconButton(onClick = { newPasswordVisible = !newPasswordVisible }) {
                            Icon(imageVector = icon, contentDescription = null, tint = TextSecondary)
                        }
                    },
                    isError = (newPassword.isNotEmpty() && !isNewLengthValid) ||
                            (newPassword.isNotEmpty() && newPassword == oldPassword),
                    supportingText = {
                        when {
                            newPassword.isNotEmpty() && newPassword == oldPassword -> {
                                Text("New PIN cannot be identical to current PIN", color = AmberWarning)
                            }
                            newPassword.isNotEmpty() && !isNewLengthValid -> {
                                Text("PIN must be exactly $requiredLength digits", color = AmberWarning)
                            }
                            else -> {
                                Text("Requires exactly $requiredLength numeric digits", color = TextTertiary)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanAccent,
                        unfocusedBorderColor = CardBorderHighlight,
                        focusedLabelColor = CyanAccent,
                        unfocusedLabelColor = TextSecondary,
                        cursorColor = CyanAccent,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        errorBorderColor = AmberWarning,
                        errorLabelColor = AmberWarning,
                        errorSupportingTextColor = AmberWarning
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // 3. Confirm New Password
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { input ->
                        confirmPassword = input.filter { it.isDigit() }.take(requiredLength)
                    },
                    label = { Text("Confirm New PIN") },
                    placeholder = { Text("Re-enter new PIN") },
                    singleLine = true,
                    visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (canSubmit) {
                                onConfirm(oldPassword, newPassword, selectedType)
                            }
                        }
                    ),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.LockReset,
                            contentDescription = "Confirm New Password",
                            tint = CyanAccent
                        )
                    },
                    trailingIcon = {
                        val icon = if (confirmPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                        IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                            Icon(imageVector = icon, contentDescription = null, tint = TextSecondary)
                        }
                    },
                    isError = confirmPassword.isNotEmpty() && !isConfirmValid,
                    supportingText = {
                        if (confirmPassword.isNotEmpty() && !isConfirmValid) {
                            Text("Passwords do not match", color = CoralRed)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanAccent,
                        unfocusedBorderColor = CardBorderHighlight,
                        focusedLabelColor = CyanAccent,
                        unfocusedLabelColor = TextSecondary,
                        cursorColor = CyanAccent,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        errorBorderColor = CoralRed,
                        errorLabelColor = CoralRed,
                        errorSupportingTextColor = CoralRed
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(oldPassword, newPassword, selectedType) },
                enabled = canSubmit,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldGreen,
                    contentColor = DarkSlateBg,
                    disabledContainerColor = CardBorder,
                    disabledContentColor = TextSecondary
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = DarkSlateBg,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Updating...", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                } else {
                    Text(
                        text = "Update PIN 🔒",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                        )
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSubmitting
            ) {
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.labelLarge.copy(
                        platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                    ),
                    color = TextSecondary
                )
            }
        },
        containerColor = CardSurfaceElevated,
        shape = RoundedCornerShape(16.dp)
    )
}
