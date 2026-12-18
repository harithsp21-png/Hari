package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.MedicineBatch
import com.example.ui.theme.MedTealContainer
import com.example.ui.theme.MedTealPrimary
import com.example.util.MedDateUtils
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditBatchDialog(
    batchToEdit: MedicineBatch?,
    prefilledBatchId: String,
    prefilledBarcode: String,
    existingBatchIds: Set<Int>,
    onScanBarcodeClick: () -> Unit,
    onSave: (batchId: Int, name: String, quantity: Int, expiryDate: String, barcode: String, isEditing: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val isEditing = batchToEdit != null

    var batchIdStr by remember {
        mutableStateOf(
            batchToEdit?.batchId?.toString()
                ?: prefilledBatchId.ifBlank { "" }
        )
    }
    var nameStr by remember { mutableStateOf(batchToEdit?.name ?: "") }
    var quantity by remember { mutableIntStateOf(batchToEdit?.quantity ?: 10) }
    var expiryDateStr by remember {
        mutableStateOf(
            batchToEdit?.expiryDate ?: LocalDate.now().plusMonths(6).format(MedDateUtils.ISO_FORMATTER)
        )
    }
    var barcodeStr by remember {
        mutableStateOf(
            batchToEdit?.barcode ?: prefilledBarcode
        )
    }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(prefilledBatchId, prefilledBarcode) {
        if (!isEditing) {
            if (prefilledBatchId.isNotBlank()) batchIdStr = prefilledBatchId
            if (prefilledBarcode.isNotBlank()) barcodeStr = prefilledBarcode
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 24.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(MedTealContainer, RoundedCornerShape(10.dp))
                                .padding(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isEditing) Icons.Default.Edit else Icons.Default.Medication,
                                contentDescription = null,
                                tint = MedTealPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isEditing) "Edit Medicine Batch" else "Add Medicine Batch",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Enforcing FEFO chronological tracking",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close dialog")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (errorMessage != null) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage ?: "",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Batch ID
                OutlinedTextField(
                    value = batchIdStr,
                    onValueChange = {
                        batchIdStr = it.filter { char -> char.isDigit() }
                        errorMessage = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("batch_id_input"),
                    label = { Text("Batch ID (Unique Number)") },
                    placeholder = { Text("e.g. 105") },
                    leadingIcon = {
                        Icon(Icons.Default.Numbers, contentDescription = null, tint = MedTealPrimary)
                    },
                    enabled = !isEditing, // Batch ID is immutable primary key
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    supportingText = {
                        if (isEditing) {
                            Text("Batch ID cannot be modified once created")
                        } else {
                            Text("Must be a unique non-negative number")
                        }
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Medicine Name
                OutlinedTextField(
                    value = nameStr,
                    onValueChange = {
                        if (it.length <= 40) {
                            nameStr = it
                            errorMessage = null
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("medicine_name_input"),
                    label = { Text("Medicine Name") },
                    placeholder = { Text("e.g. Ibuprofen 400mg") },
                    leadingIcon = {
                        Icon(Icons.Default.Medication, contentDescription = null, tint = MedTealPrimary)
                    },
                    singleLine = true,
                    supportingText = {
                        Text("${nameStr.length} / 40 characters")
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Quantity
                Text(
                    text = "Batch Quantity (Stock Units)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (quantity > 0) quantity-- },
                        modifier = Modifier.testTag("decrement_quantity_button")
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease quantity")
                    }

                    OutlinedTextField(
                        value = quantity.toString(),
                        onValueChange = {
                            val parsed = it.filter { ch -> ch.isDigit() }.toIntOrNull()
                            if (parsed != null) quantity = parsed
                            else if (it.isEmpty()) quantity = 0
                            errorMessage = null
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quantity_input"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )

                    IconButton(
                        onClick = { quantity++ },
                        modifier = Modifier.testTag("increment_quantity_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase quantity")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Expiry Date (YYYY-MM-DD)
                OutlinedTextField(
                    value = expiryDateStr,
                    onValueChange = {
                        expiryDateStr = it.trim()
                        errorMessage = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expiry_date_input"),
                    label = { Text("Expiry Date (YYYY-MM-DD)") },
                    placeholder = { Text("2027-06-30") },
                    leadingIcon = {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MedTealPrimary)
                    },
                    singleLine = true,
                    supportingText = {
                        val parsed = MedDateUtils.parseIsoDate(expiryDateStr)
                        if (parsed != null) {
                            Text("Displays as: ${MedDateUtils.formatToDisplay(expiryDateStr)}")
                        } else {
                            Text("Format: YYYY-MM-DD (e.g. 2026-12-31)")
                        }
                    }
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Date Presets
                Text(
                    text = "Quick Presets from Today:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        "+1 Month" to 1L,
                        "+3 Months" to 3L,
                        "+6 Months" to 6L,
                        "+1 Year" to 12L,
                        "+2 Years" to 24L
                    ).forEach { (label, months) ->
                        AssistChip(
                            onClick = {
                                expiryDateStr = LocalDate.now().plusMonths(months).format(MedDateUtils.ISO_FORMATTER)
                                errorMessage = null
                            },
                            label = { Text(label, fontSize = 11.sp) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = MedTealContainer.copy(alpha = 0.4f)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Barcode / Camera Scan
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = barcodeStr,
                        onValueChange = { barcodeStr = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("barcode_input"),
                        label = { Text("Barcode / Code (Optional)") },
                        placeholder = { Text("Defaults to Batch ID") },
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = onScanBarcodeClick,
                        modifier = Modifier
                            .background(MedTealContainer, RoundedCornerShape(12.dp))
                            .testTag("scan_barcode_for_form_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Scan barcode with camera",
                            tint = MedTealPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            val id = batchIdStr.toIntOrNull()
                            if (id == null || id <= 0) {
                                errorMessage = "Please enter a valid positive numerical Batch ID."
                                return@Button
                            }
                            if (!isEditing && existingBatchIds.contains(id)) {
                                errorMessage = "Batch ID #$id is already in inventory. Please use a unique ID."
                                return@Button
                            }
                            if (nameStr.isBlank()) {
                                errorMessage = "Medicine name cannot be empty."
                                return@Button
                            }
                            if (nameStr.length > 40) {
                                errorMessage = "Medicine name must be 40 characters or less."
                                return@Button
                            }
                            if (quantity < 0) {
                                errorMessage = "Quantity must be non-negative."
                                return@Button
                            }
                            if (!MedDateUtils.isValidIsoDate(expiryDateStr)) {
                                errorMessage = "Invalid date format. Use YYYY-MM-DD (e.g. 2027-04-15)."
                                return@Button
                            }

                            onSave(
                                id,
                                nameStr.trim(),
                                quantity,
                                expiryDateStr,
                                barcodeStr.ifBlank { id.toString() },
                                isEditing
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MedTealPrimary
                        ),
                        modifier = Modifier.testTag("save_batch_button")
                    ) {
                        Text(if (isEditing) "Save Changes" else "Add to Inventory")
                    }
                }
            }
        }
    }
}
