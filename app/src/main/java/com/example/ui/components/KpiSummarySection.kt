package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.InventoryUiState
import com.example.ui.theme.MedAmberContainer
import com.example.ui.theme.MedAmberWarning
import com.example.ui.theme.MedGreenContainer
import com.example.ui.theme.MedGreenSafe
import com.example.ui.theme.MedOnAmberContainer
import com.example.ui.theme.MedOnRedContainer
import com.example.ui.theme.MedRedContainer
import com.example.ui.theme.MedRedDanger
import com.example.ui.theme.MedTealContainer
import com.example.ui.theme.MedTealPrimary
import com.example.util.ExpiryStatus

@Composable
fun KpiSummarySection(
    uiState: InventoryUiState,
    onFilterSelect: (ExpiryStatus?) -> Unit,
    onUndoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Total Batches KPI
            KpiCard(
                title = "Total Batches",
                value = "${uiState.totalBatchesCount}",
                subText = "${uiState.totalUnitsCount} total units",
                icon = Icons.Default.Inventory2,
                containerColor = MedTealContainer.copy(alpha = 0.7f),
                contentColor = MedTealPrimary,
                isSelected = uiState.statusFilter == null,
                onClick = { onFilterSelect(null) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("kpi_total_batches")
            )

            // Expired KPI
            KpiCard(
                title = "Expired",
                value = "${uiState.expiredCount}",
                subText = if (uiState.expiredCount > 0) "Immediate action" else "Zero expired",
                icon = Icons.Default.ReportProblem,
                containerColor = MedRedContainer,
                contentColor = MedRedDanger,
                isSelected = uiState.statusFilter == ExpiryStatus.EXPIRED,
                onClick = { onFilterSelect(ExpiryStatus.EXPIRED) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("kpi_expired")
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Expiring Soon KPI
            KpiCard(
                title = "Expiring Soon",
                value = "${uiState.expiringSoonCount}",
                subText = "Within ${uiState.cutoffDays} days",
                icon = Icons.Default.HourglassTop,
                containerColor = MedAmberContainer,
                contentColor = MedAmberWarning,
                isSelected = uiState.statusFilter == ExpiryStatus.EXPIRING_SOON,
                onClick = { onFilterSelect(ExpiryStatus.EXPIRING_SOON) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("kpi_expiring_soon")
            )

            // Undo Stack KPI
            KpiCard(
                title = "Undo Stack",
                value = "${uiState.undoStack.size}",
                subText = if (uiState.undoStack.isNotEmpty()) "Tap to restore" else "Stack empty",
                icon = Icons.Default.Undo,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                isSelected = false,
                onClick = onUndoClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("kpi_undo_stack")
            )
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subText: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        ),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, contentColor) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = contentColor
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(contentColor.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subText,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.85f),
                fontSize = 11.sp
            )
        }
    }
}
