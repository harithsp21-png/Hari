package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.MedicineBatch
import com.example.ui.components.AddEditBatchDialog
import com.example.ui.components.BarcodeScannerDialog
import com.example.ui.components.BatchItemCard
import com.example.ui.components.DataStructureVisualizer
import com.example.ui.components.FilterAndSortBar
import com.example.ui.components.KpiSummarySection
import com.example.ui.theme.MedAmberWarning
import com.example.ui.theme.MedTealPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    viewModel: MedicineViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showTopMenu by remember { mutableStateOf(false) }

    // Handle user notices with Snackbar
    LaunchedEffect(uiState.userNotice) {
        val notice = uiState.userNotice
        if (notice != null) {
            val hasUndo = uiState.lastDeletedForUndo != null
            val result = snackbarHostState.showSnackbar(
                message = notice,
                actionLabel = if (hasUndo) "UNDO" else null,
                duration = if (hasUndo) SnackbarDuration.Short else SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoLastRemoval()
            }
            viewModel.clearNotice()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(10.dp))
                                .padding(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Medication,
                                contentDescription = null,
                                tint = MedTealPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "FEFO Med Tracker",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "First Expired, First Out Inventory",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                actions = {
                    // Undo top bar action with badge
                    IconButton(
                        onClick = { viewModel.undoLastRemoval() },
                        enabled = uiState.undoStack.isNotEmpty(),
                        modifier = Modifier.testTag("top_bar_undo_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (uiState.undoStack.isNotEmpty()) {
                                    Badge(containerColor = MedAmberWarning) {
                                        Text("${uiState.undoStack.size}")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Undo,
                                contentDescription = "Undo last removal",
                                tint = if (uiState.undoStack.isNotEmpty()) MedTealPrimary else Color.Gray
                            )
                        }
                    }

                    // Barcode scanner trigger
                    IconButton(
                        onClick = { viewModel.openScanner(ScannerTarget.SEARCH) },
                        modifier = Modifier.testTag("top_bar_scan_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Scan barcode",
                            tint = MedTealPrimary
                        )
                    }

                    // More Menu (Reset data, Clear stack)
                    Box {
                        IconButton(
                            onClick = { showTopMenu = true },
                            modifier = Modifier.testTag("top_bar_more_menu_button")
                        ) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More options")
                        }

                        DropdownMenu(
                            expanded = showTopMenu,
                            onDismissRequest = { showTopMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Reset to 4 Demo Batches") },
                                leadingIcon = {
                                    Icon(Icons.Default.RestartAlt, contentDescription = null, tint = MedTealPrimary)
                                },
                                onClick = {
                                    viewModel.resetToSampleData()
                                    showTopMenu = false
                                }
                            )
                            if (uiState.undoStack.isNotEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Clear Undo Stack (${uiState.undoStack.size})") },
                                    onClick = {
                                        viewModel.clearUndoStack()
                                        showTopMenu = false
                                    }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.openAddDialog() },
                containerColor = MedTealPrimary,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Batch", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("add_batch_fab")
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. KPI Summary Cards
            item {
                KpiSummarySection(
                    uiState = uiState,
                    onFilterSelect = { viewModel.onStatusFilterChange(it) },
                    onUndoClick = { viewModel.undoLastRemoval() }
                )
            }

            // 2. Underlying Data Structures Live Monitor (FEFO Linked List + LIFO Undo Stack)
            item {
                DataStructureVisualizer(
                    uiState = uiState,
                    isExpanded = uiState.showVisualizer,
                    onToggleExpand = { viewModel.toggleVisualizer() },
                    onRestoreTop = { viewModel.undoLastRemoval() },
                    onRestoreSpecific = { viewModel.restoreSpecificDeleted(it) },
                    onClearStack = { viewModel.clearUndoStack() }
                )
            }

            // 3. Search, Filter Chips & FEFO Sort Bar
            item {
                FilterAndSortBar(
                    uiState = uiState,
                    onSearchChange = { viewModel.onSearchQueryChange(it) },
                    onFilterChange = { viewModel.onStatusFilterChange(it) },
                    onSortChange = { viewModel.onSortOrderChange(it) },
                    onCutoffDaysChange = { viewModel.onCutoffDaysChange(it) },
                    onReferenceDateChange = { viewModel.onReferenceDateChange(it) },
                    onScanSearchClick = { viewModel.openScanner(ScannerTarget.SEARCH) }
                )
            }

            // 4. Batches List Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Medicine Inventory (${uiState.batches.size} batches)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (uiState.sortOrder == SortOrder.FEFO_NEAREST) {
                        Text(
                            text = "FEFO Priority Active",
                            style = MaterialTheme.typography.labelSmall,
                            color = MedTealPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // 5. Batches List or Empty State
            if (uiState.batches.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.SearchOff,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (uiState.searchQuery.isNotBlank() || uiState.statusFilter != null)
                                    "No matching batches found"
                                else
                                    "No medicine batches in inventory",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (uiState.searchQuery.isNotBlank() || uiState.statusFilter != null)
                                    "Try adjusting your search query or status filter."
                                else
                                    "Add a new batch or restore demo batches to get started.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            if (uiState.searchQuery.isNotBlank() || uiState.statusFilter != null) {
                                TextButton(
                                    onClick = {
                                        viewModel.onSearchQueryChange("")
                                        viewModel.onStatusFilterChange(null)
                                    }
                                ) {
                                    Text("Reset Filters")
                                }
                            } else {
                                TextButton(
                                    onClick = { viewModel.resetToSampleData() }
                                ) {
                                    Text("Load 4 Sample Batches")
                                }
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = uiState.batches,
                    key = { _, batch -> batch.batchId }
                ) { index, batch ->
                    // Calculate FEFO rank if ordered by FEFO
                    val fefoRank = if (uiState.sortOrder == SortOrder.FEFO_NEAREST) {
                        index + 1
                    } else null

                    BatchItemCard(
                        batch = batch,
                        fefoRank = fefoRank,
                        referenceDate = uiState.referenceDate,
                        cutoffDays = uiState.cutoffDays,
                        onDispenseOne = { viewModel.dispenseBatch(batch.batchId, 1) },
                        onEdit = { viewModel.openEditDialog(batch) },
                        onDelete = { viewModel.deleteBatch(batch.batchId) }
                    )
                }
            }
        }
    }

    // Add or Edit Batch Dialog
    if (uiState.isAddDialogOpen) {
        val existingIds = remember(uiState.rawBatches) {
            uiState.rawBatches.map { it.batchId }.toSet()
        }
        AddEditBatchDialog(
            batchToEdit = uiState.batchToEdit,
            prefilledBatchId = uiState.prefilledBatchId,
            prefilledBarcode = uiState.prefilledBarcode,
            existingBatchIds = existingIds,
            onScanBarcodeClick = {
                viewModel.openScanner(ScannerTarget.PREFILL_ADD)
            },
            onSave = { batchId, name, quantity, expiryDate, barcode, isEditing ->
                viewModel.addOrUpdateBatch(
                    batchId = batchId,
                    name = name,
                    quantity = quantity,
                    expiryDate = expiryDate,
                    barcode = barcode,
                    isEditing = isEditing
                )
            },
            onDismiss = { viewModel.closeAddDialog() }
        )
    }

    // Camera Barcode Scanner Dialog
    if (uiState.isScannerOpen) {
        BarcodeScannerDialog(
            target = uiState.scannerTarget,
            onBarcodeScanned = { code ->
                viewModel.handleScannedBarcode(code)
            },
            onDismiss = { viewModel.closeScanner() }
        )
    }
}
