package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedFilterChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.InventoryUiState
import com.example.ui.SortOrder
import com.example.ui.theme.MedAmberContainer
import com.example.ui.theme.MedAmberWarning
import com.example.ui.theme.MedGreenContainer
import com.example.ui.theme.MedGreenSafe
import com.example.ui.theme.MedRedContainer
import com.example.ui.theme.MedRedDanger
import com.example.ui.theme.MedTealContainer
import com.example.ui.theme.MedTealPrimary
import com.example.util.ExpiryStatus
import com.example.util.MedDateUtils
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterAndSortBar(
    uiState: InventoryUiState,
    onSearchChange: (String) -> Unit,
    onFilterChange: (ExpiryStatus?) -> Unit,
    onSortChange: (SortOrder) -> Unit,
    onCutoffDaysChange: (Long) -> Unit,
    onReferenceDateChange: (LocalDate) -> Unit,
    onScanSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isSortMenuOpen by remember { mutableStateOf(false) }
    var isSettingsOpen by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        // Search Input with Barcode Camera Scanner Icon
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_medicine_input"),
            placeholder = { Text("Search by Batch ID or Medicine name...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search icon",
                    tint = MedTealPrimary
                )
            },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchChange("") },
                            modifier = Modifier.testTag("clear_search_button")
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                    IconButton(
                        onClick = onScanSearchClick,
                        modifier = Modifier.testTag("scan_to_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Scan barcode to search",
                            tint = MedTealPrimary
                        )
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Status Filter Chips Row & Sort Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Horizontal scrollable filter chips
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // ALL
                ElevatedFilterChip(
                    selected = uiState.statusFilter == null,
                    onClick = { onFilterChange(null) },
                    label = { Text("All (${uiState.totalBatchesCount})", fontSize = 12.sp) },
                    colors = FilterChipDefaults.elevatedFilterChipColors(
                        selectedContainerColor = MedTealPrimary,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("filter_all")
                )

                // EXPIRED
                ElevatedFilterChip(
                    selected = uiState.statusFilter == ExpiryStatus.EXPIRED,
                    onClick = { onFilterChange(ExpiryStatus.EXPIRED) },
                    label = { Text("Expired (${uiState.expiredCount})", fontSize = 12.sp) },
                    colors = FilterChipDefaults.elevatedFilterChipColors(
                        selectedContainerColor = MedRedDanger,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("filter_expired")
                )

                // EXPIRING SOON
                ElevatedFilterChip(
                    selected = uiState.statusFilter == ExpiryStatus.EXPIRING_SOON,
                    onClick = { onFilterChange(ExpiryStatus.EXPIRING_SOON) },
                    label = { Text("Expiring Soon (${uiState.expiringSoonCount})", fontSize = 12.sp) },
                    colors = FilterChipDefaults.elevatedFilterChipColors(
                        selectedContainerColor = MedAmberWarning,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("filter_expiring_soon")
                )

                // SAFE
                ElevatedFilterChip(
                    selected = uiState.statusFilter == ExpiryStatus.SAFE,
                    onClick = { onFilterChange(ExpiryStatus.SAFE) },
                    label = { Text("Safe (${uiState.safeCount})", fontSize = 12.sp) },
                    colors = FilterChipDefaults.elevatedFilterChipColors(
                        selectedContainerColor = MedGreenSafe,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("filter_safe")
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Sort & Settings Buttons
            Row {
                Box {
                    IconButton(
                        onClick = { isSortMenuOpen = true },
                        modifier = Modifier.testTag("sort_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sort,
                            contentDescription = "Sort batches",
                            tint = if (uiState.sortOrder == SortOrder.FEFO_NEAREST) MedTealPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    DropdownMenu(
                        expanded = isSortMenuOpen,
                        onDismissRequest = { isSortMenuOpen = false }
                    ) {
                        SortOrder.values().forEach { order ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = order.label,
                                        fontWeight = if (uiState.sortOrder == order) FontWeight.Bold else FontWeight.Normal,
                                        color = if (uiState.sortOrder == order) MedTealPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                onClick = {
                                    onSortChange(order)
                                    isSortMenuOpen = false
                                }
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { isSettingsOpen = !isSettingsOpen },
                    modifier = Modifier.testTag("toggle_expiry_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Expiry cutoff settings",
                        tint = if (isSettingsOpen) MedTealPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // FEFO Quick Sort Indicator & One-Click Sort Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Order: ${uiState.sortOrder.label}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )

            if (uiState.sortOrder != SortOrder.FEFO_NEAREST) {
                TextButton(
                    onClick = { onSortChange(SortOrder.FEFO_NEAREST) },
                    modifier = Modifier.testTag("quick_fefo_sort_button")
                ) {
                    Icon(Icons.Default.HourglassBottom, contentDescription = null, modifier = Modifier.size(14.dp), tint = MedTealPrimary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sort FEFO (Nearest)", fontSize = 11.sp, color = MedTealPrimary, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Expandable Alert Settings: Cutoff Days & Reference "Today's Date"
        AnimatedVisibility(visible = isSettingsOpen) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Expiry Alert Thresholds (FEFO Rules)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MedTealPrimary
                        )

                        TextButton(
                            onClick = {
                                onCutoffDaysChange(45L)
                                onReferenceDateChange(LocalDate.now())
                            }
                        ) {
                            Text("Reset", fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Expiring Soon Cutoff: ${uiState.cutoffDays} days from reference date",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(15L, 30L, 45L, 60L, 90L, 180L).forEach { days ->
                            AssistChip(
                                onClick = { onCutoffDaysChange(days) },
                                label = { Text("$days Days", fontSize = 11.sp) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = if (uiState.cutoffDays == days) MedAmberContainer else MaterialTheme.colorScheme.surface
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Reference Date simulation
                    Text(
                        text = "Reference Date (Today): ${MedDateUtils.formatToDisplay(uiState.referenceDate.format(MedDateUtils.ISO_FORMATTER))}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AssistChip(
                            onClick = { onReferenceDateChange(LocalDate.now()) },
                            label = { Text("Actual Today", fontSize = 11.sp) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (uiState.referenceDate == LocalDate.now()) MedTealContainer else MaterialTheme.colorScheme.surface
                            )
                        )
                        AssistChip(
                            onClick = { onReferenceDateChange(LocalDate.now().plusMonths(1)) },
                            label = { Text("+1 Month Ahead", fontSize = 11.sp) }
                        )
                        AssistChip(
                            onClick = { onReferenceDateChange(LocalDate.now().plusMonths(3)) },
                            label = { Text("+3 Months Ahead", fontSize = 11.sp) }
                        )
                    }
                }
            }
        }
    }
}
