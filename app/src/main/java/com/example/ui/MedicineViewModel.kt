package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DeletedBatch
import com.example.data.MedicineBatch
import com.example.data.MedicineRepository
import com.example.util.ExpiryStatus
import com.example.util.MedDateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class SortOrder(val label: String) {
    FEFO_NEAREST("Nearest Expiry (FEFO)"),
    FEFO_FURTHEST("Furthest Expiry"),
    BATCH_ID_ASC("Batch ID (Low to High)"),
    NAME_ASC("Name (A to Z)"),
    QUANTITY_LOW("Quantity (Low to High)"),
    QUANTITY_HIGH("Quantity (High to Low)")
}

enum class ScannerTarget {
    SEARCH,
    PREFILL_ADD
}

data class InventoryUiState(
    val batches: List<MedicineBatch> = emptyList(),
    val rawBatches: List<MedicineBatch> = emptyList(),
    val fefoOrderedList: List<MedicineBatch> = emptyList(),
    val undoStack: List<DeletedBatch> = emptyList(),
    val totalBatchesCount: Int = 0,
    val expiredCount: Int = 0,
    val expiringSoonCount: Int = 0,
    val safeCount: Int = 0,
    val totalUnitsCount: Int = 0,
    val searchQuery: String = "",
    val statusFilter: ExpiryStatus? = null,
    val sortOrder: SortOrder = SortOrder.FEFO_NEAREST,
    val referenceDate: LocalDate = LocalDate.now(),
    val cutoffDays: Long = 45L,
    val showVisualizer: Boolean = true,
    val isScannerOpen: Boolean = false,
    val scannerTarget: ScannerTarget = ScannerTarget.SEARCH,
    val isAddDialogOpen: Boolean = false,
    val batchToEdit: MedicineBatch? = null,
    val prefilledBatchId: String = "",
    val prefilledBarcode: String = "",
    val userNotice: String? = null,
    val lastDeletedForUndo: DeletedBatch? = null
)

class MedicineViewModel(
    private val repository: MedicineRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _statusFilter = MutableStateFlow<ExpiryStatus?>(null)
    private val _sortOrder = MutableStateFlow(SortOrder.FEFO_NEAREST)
    private val _referenceDate = MutableStateFlow(LocalDate.now())
    private val _cutoffDays = MutableStateFlow(45L)
    private val _showVisualizer = MutableStateFlow(true)
    private val _isScannerOpen = MutableStateFlow(false)
    private val _scannerTarget = MutableStateFlow(ScannerTarget.SEARCH)
    private val _isAddDialogOpen = MutableStateFlow(false)
    private val _batchToEdit = MutableStateFlow<MedicineBatch?>(null)
    private val _prefilledBatchId = MutableStateFlow("")
    private val _prefilledBarcode = MutableStateFlow("")
    private val _userNotice = MutableStateFlow<String?>(null)
    private val _lastDeletedForUndo = MutableStateFlow<DeletedBatch?>(null)

    val uiState: StateFlow<InventoryUiState> = combine(
        repository.allBatches,
        repository.undoStack,
        _searchQuery,
        _statusFilter,
        _sortOrder,
        _referenceDate,
        _cutoffDays,
        _showVisualizer,
        _isScannerOpen,
        _scannerTarget,
        _isAddDialogOpen,
        _batchToEdit,
        _prefilledBatchId,
        _prefilledBarcode,
        _userNotice,
        _lastDeletedForUndo
    ) { args: Array<Any?> ->
        @Suppress("UNCHECKED_CAST")
        val rawBatches = args[0] as List<MedicineBatch>
        @Suppress("UNCHECKED_CAST")
        val undoStack = args[1] as List<DeletedBatch>
        val query = args[2] as String
        val filter = args[3] as ExpiryStatus?
        val sort = args[4] as SortOrder
        val refDate = args[5] as LocalDate
        val cutoff = args[6] as Long
        val showVis = args[7] as Boolean
        val scannerOpen = args[8] as Boolean
        val scTarget = args[9] as ScannerTarget
        val addOpen = args[10] as Boolean
        val editBatch = args[11] as MedicineBatch?
        val preId = args[12] as String
        val preBarcode = args[13] as String
        val notice = args[14] as String?
        val lastDel = args[15] as DeletedBatch?

        // Compute counts
        var expired = 0
        var expiringSoon = 0
        var safe = 0
        var units = 0

        rawBatches.forEach { batch ->
            units += batch.quantity
            when (MedDateUtils.calculateStatus(batch.expiryDate, refDate, cutoff)) {
                ExpiryStatus.EXPIRED -> expired++
                ExpiryStatus.EXPIRING_SOON -> expiringSoon++
                ExpiryStatus.SAFE -> safe++
            }
        }

        // Full FEFO list for data structure visualization
        val fefoList = rawBatches.sortedWith(
            compareBy<MedicineBatch> { it.expiryDate }
                .thenBy { it.batchId }
        )

        // Filter by query and status
        val filtered = rawBatches.filter { batch ->
            val matchesQuery = if (query.isBlank()) {
                true
            } else {
                val q = query.trim().lowercase()
                batch.batchId.toString().contains(q) ||
                        batch.name.lowercase().contains(q) ||
                        batch.barcode.lowercase().contains(q)
            }

            val matchesStatus = if (filter == null) {
                true
            } else {
                MedDateUtils.calculateStatus(batch.expiryDate, refDate, cutoff) == filter
            }

            matchesQuery && matchesStatus
        }

        // Sort filtered batches
        val sorted = when (sort) {
            SortOrder.FEFO_NEAREST -> filtered.sortedWith(
                compareBy<MedicineBatch> { it.expiryDate }.thenBy { it.batchId }
            )
            SortOrder.FEFO_FURTHEST -> filtered.sortedWith(
                compareByDescending<MedicineBatch> { it.expiryDate }.thenBy { it.batchId }
            )
            SortOrder.BATCH_ID_ASC -> filtered.sortedBy { it.batchId }
            SortOrder.NAME_ASC -> filtered.sortedBy { it.name.lowercase() }
            SortOrder.QUANTITY_LOW -> filtered.sortedBy { it.quantity }
            SortOrder.QUANTITY_HIGH -> filtered.sortedByDescending { it.quantity }
        }

        InventoryUiState(
            batches = sorted,
            rawBatches = rawBatches,
            fefoOrderedList = fefoList,
            undoStack = undoStack,
            totalBatchesCount = rawBatches.size,
            expiredCount = expired,
            expiringSoonCount = expiringSoon,
            safeCount = safe,
            totalUnitsCount = units,
            searchQuery = query,
            statusFilter = filter,
            sortOrder = sort,
            referenceDate = refDate,
            cutoffDays = cutoff,
            showVisualizer = showVis,
            isScannerOpen = scannerOpen,
            scannerTarget = scTarget,
            isAddDialogOpen = addOpen,
            batchToEdit = editBatch,
            prefilledBatchId = preId,
            prefilledBarcode = preBarcode,
            userNotice = notice,
            lastDeletedForUndo = lastDel
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = InventoryUiState()
    )

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun onStatusFilterChange(newFilter: ExpiryStatus?) {
        _statusFilter.value = newFilter
    }

    fun onSortOrderChange(newOrder: SortOrder) {
        _sortOrder.value = newOrder
    }

    fun onReferenceDateChange(newDate: LocalDate) {
        _referenceDate.value = newDate
    }

    fun onCutoffDaysChange(newCutoff: Long) {
        _cutoffDays.value = newCutoff
    }

    fun toggleVisualizer() {
        _showVisualizer.value = !_showVisualizer.value
    }

    fun openAddDialog(prefilledId: String = "", prefilledBarcode: String = "") {
        _prefilledBatchId.value = prefilledId
        _prefilledBarcode.value = prefilledBarcode
        _batchToEdit.value = null
        _isAddDialogOpen.value = true
    }

    fun openEditDialog(batch: MedicineBatch) {
        _batchToEdit.value = batch
        _prefilledBatchId.value = batch.batchId.toString()
        _prefilledBarcode.value = batch.barcode
        _isAddDialogOpen.value = true
    }

    fun closeAddDialog() {
        _isAddDialogOpen.value = false
        _batchToEdit.value = null
        _prefilledBatchId.value = ""
        _prefilledBarcode.value = ""
    }

    fun openScanner(target: ScannerTarget) {
        _scannerTarget.value = target
        _isScannerOpen.value = true
    }

    fun closeScanner() {
        _isScannerOpen.value = false
    }

    fun handleScannedBarcode(code: String) {
        _isScannerOpen.value = false
        val cleanCode = code.trim()

        when (_scannerTarget.value) {
            ScannerTarget.SEARCH -> {
                _searchQuery.value = cleanCode
                _userNotice.value = "Scanned: '$cleanCode' applied to search"
            }
            ScannerTarget.PREFILL_ADD -> {
                // Determine if code is integer or string
                val numeric = cleanCode.toIntOrNull()
                if (numeric != null) {
                    openAddDialog(prefilledId = numeric.toString(), prefilledBarcode = cleanCode)
                } else {
                    // Extract numbers if any or generate new
                    openAddDialog(prefilledId = "", prefilledBarcode = cleanCode)
                }
                _userNotice.value = "Barcode '$cleanCode' pre-filled in batch form"
            }
        }
    }

    fun addOrUpdateBatch(
        batchId: Int,
        name: String,
        quantity: Int,
        expiryDate: String,
        barcode: String,
        isEditing: Boolean
    ): String? {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return "Medicine name cannot be empty."
        if (trimmedName.length > 40) return "Medicine name cannot exceed 40 characters."
        if (quantity < 0) return "Quantity must be a non-negative integer."
        if (!MedDateUtils.isValidIsoDate(expiryDate)) return "Expiry date must be in YYYY-MM-DD format."

        val cleanBarcode = if (barcode.isBlank()) batchId.toString() else barcode.trim()
        val newBatch = MedicineBatch(
            batchId = batchId,
            name = trimmedName,
            quantity = quantity,
            expiryDate = expiryDate,
            barcode = cleanBarcode
        )

        viewModelScope.launch {
            if (isEditing) {
                repository.updateBatch(newBatch)
                _userNotice.value = "Batch #$batchId (${trimmedName}) updated."
                closeAddDialog()
            } else {
                val result = repository.addBatch(newBatch)
                if (result.isSuccess) {
                    _userNotice.value = "Batch #$batchId (${trimmedName}) added to inventory."
                    closeAddDialog()
                } else {
                    _userNotice.value = result.exceptionOrNull()?.message ?: "Failed to add batch."
                }
            }
        }
        return null
    }

    fun deleteBatch(batchId: Int) {
        viewModelScope.launch {
            val deleted = repository.deleteBatch(batchId)
            if (deleted != null) {
                _lastDeletedForUndo.value = deleted
                _userNotice.value = "Removed Batch #${deleted.batchId} (${deleted.name}) — pushed to Undo Stack."
            }
        }
    }

    fun dispenseBatch(batchId: Int, amount: Int = 1) {
        viewModelScope.launch {
            val (updated, deleted) = repository.dispenseQuantity(batchId, amount)
            if (deleted != null) {
                _lastDeletedForUndo.value = deleted
                _userNotice.value = "Dispensed final units of Batch #${deleted.batchId} — moved to Undo Stack."
            } else if (updated != null) {
                _userNotice.value = "Dispensed $amount from Batch #${batchId}. Remaining: ${updated.quantity}."
            }
        }
    }

    fun undoLastRemoval() {
        viewModelScope.launch {
            val restored = repository.undoLastRemoval()
            if (restored != null) {
                _lastDeletedForUndo.value = null
                _userNotice.value = "Restored Batch #${restored.batchId} (${restored.name}, Qty: ${restored.quantity}) from Undo Stack."
            } else {
                _userNotice.value = "Undo Stack is empty. No recent removals to restore."
            }
        }
    }

    fun restoreSpecificDeleted(deleted: DeletedBatch) {
        viewModelScope.launch {
            val restored = repository.restoreSpecificDeleted(deleted)
            _userNotice.value = "Restored Batch #${restored.batchId} (${restored.name}) to inventory."
        }
    }

    fun clearUndoStack() {
        viewModelScope.launch {
            repository.clearUndoStack()
            _userNotice.value = "Undo stack cleared."
        }
    }

    fun resetToSampleData() {
        viewModelScope.launch {
            repository.resetToSampleData()
            _userNotice.value = "Inventory reset to the 4 initial demo batches."
        }
    }

    fun clearNotice() {
        _userNotice.value = null
    }
}
