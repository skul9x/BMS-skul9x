package com.example.bms_skul9x.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.bms_skul9x.ui.theme.AmberWarning
import com.example.bms_skul9x.ui.theme.CardBorder
import com.example.bms_skul9x.ui.theme.CardSurface
import com.example.bms_skul9x.ui.theme.CardSurfaceElevated
import com.example.bms_skul9x.ui.theme.CyanAccent
import com.example.bms_skul9x.ui.theme.EmeraldGreen
import com.example.bms_skul9x.ui.theme.TextPrimary
import com.example.bms_skul9x.ui.theme.TextSecondary
import com.example.bms_skul9x.ui.theme.TrackBackground

/**
 * High-reliability hardware switch control tile with integrated confirmation safety dialog.
 *
 * @param title Name of the switch (e.g. "Charge MOS", "Discharge MOS", "Active Balancer").
 * @param isEnabled Current ON/OFF state of the switch.
 * @param onToggleRequested Callback invoked with the new boolean target state only after user confirmation.
 * @param modifier Layout modifier.
 * @param description Short descriptor of the hardware function.
 * @param enabled Whether interaction is currently permitted (e.g. false when disconnected).
 */
@Composable
fun SwitchControlTile(
    title: String,
    isEnabled: Boolean,
    onToggleRequested: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    enabled: Boolean = true
) {
    var showConfirmDialog by remember { mutableStateOf(false) }
    var pendingTargetState by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.wrapContentHeight(),
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, if (isEnabled) CyanAccent.copy(alpha = 0.5f) else CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .wrapContentHeight()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = if (isEnabled) "[ON]" else "[OFF]",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                        ),
                        color = if (isEnabled) EmeraldGreen else TextSecondary,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                if (description != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall.copy(
                            platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                        ),
                        color = TextSecondary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Switch(
                checked = isEnabled,
                onCheckedChange = { newState ->
                    pendingTargetState = newState
                    showConfirmDialog = true
                },
                enabled = enabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = CyanAccent,
                    checkedTrackColor = CyanAccent.copy(alpha = 0.3f),
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = TrackBackground
                )
            )
        }
    }

    if (showConfirmDialog) {
        val actionText = if (pendingTargetState) "ENABLE (Turn ON)" else "DISABLE (Turn OFF)"
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Warning",
                    tint = AmberWarning,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Confirm $title Toggle",
                    style = MaterialTheme.typography.titleLarge.copy(
                        platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                    ),
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to $actionText the $title?\n\nThis will send a direct hardware command to the BMS over Bluetooth.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                    ),
                    color = TextSecondary
                )
            },
            confirmButton = {
                OutlinedButton(
                    onClick = {
                        showConfirmDialog = false
                        onToggleRequested(pendingTargetState)
                    },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (pendingTargetState) EmeraldGreen else AmberWarning
                    ),
                    border = BorderStroke(1.dp, if (pendingTargetState) EmeraldGreen else AmberWarning)
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = CardSurfaceElevated,
            shape = RoundedCornerShape(16.dp)
        )
    }
}
