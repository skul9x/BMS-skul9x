package com.example.bms_skul9x.ui.screen.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.bms_skul9x.data.protocol.model.CellVoltage
import com.example.bms_skul9x.ui.components.CellCard
import com.example.bms_skul9x.ui.theme.AmberWarning
import com.example.bms_skul9x.ui.theme.CoralRed
import com.example.bms_skul9x.ui.theme.CyanAccent
import com.example.bms_skul9x.ui.theme.TextPrimary
import com.example.bms_skul9x.ui.theme.TextSecondary
import java.util.Locale

/**
 * Adaptive Cell Voltage Visualizer grid rendering 4S to 32S battery packs.
 *
 * @param cells List of decoded cell voltages and status flags.
 * @param deltaMv Calculated voltage difference between highest and lowest cell in mV.
 * @param avgVoltage Average cell voltage in Volts.
 * @param modifier Layout modifier.
 */
@Composable
fun CellVoltagesGrid(
    cells: List<CellVoltage>,
    deltaMv: Float,
    avgVoltage: Float,
    modifier: Modifier = Modifier
) {
    if (cells.isEmpty()) return

    val minPackVoltage = cells.minOfOrNull { it.voltage } ?: 2.5f
    val maxPackVoltage = cells.maxOfOrNull { it.voltage } ?: 3.65f

    val deltaColor = when {
        deltaMv > 50f -> CoralRed
        deltaMv > 25f -> AmberWarning
        else -> CyanAccent
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        // Section Header: Cells (1-N) | Delta: X mV | Avg: Y V
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Cells (1-${cells.size})",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                ),
                color = TextPrimary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = String.format(Locale.US, "Delta: %.0f mV", deltaMv),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                    ),
                    color = deltaColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = String.format(Locale.US, "Avg: %.3f V", avgVoltage),
                    style = MaterialTheme.typography.labelSmall.copy(
                        platformStyle = @Suppress("DEPRECATION") PlatformTextStyle(includeFontPadding = false)
                    ),
                    color = TextSecondary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Adaptive Cell Grid: automatically scales from 3-4 columns on phones to 6-8 on tablets
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 82.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 1200.dp),
            userScrollEnabled = false
        ) {
            items(
                items = cells,
                key = { it.cellIndex }
            ) { cell ->
                CellCard(
                    cell = cell,
                    minPackVoltage = minPackVoltage,
                    maxPackVoltage = maxPackVoltage
                )
            }
        }
    }
}
