package com.example

import com.example.data.DeletedBatch
import com.example.data.MedicineBatch
import com.example.util.ExpiryStatus
import com.example.util.MedDateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ExampleUnitTest {

    @Test
    fun testDateDisplayFormatting() {
        val iso = "2026-12-31"
        val display = MedDateUtils.formatToDisplay(iso)
        assertEquals("31/12/2026", display)
    }

    @Test
    fun testExpiryStatusCalculation() {
        val today = LocalDate.of(2026, 12, 18)
        val cutoffDays = 45L

        // Expired batch (expiry before today)
        val expiredStatus = MedDateUtils.calculateStatus("2026-11-20", today, cutoffDays)
        assertEquals(ExpiryStatus.EXPIRED, expiredStatus)

        // Expiring soon batch (within 45 days: 2026-12-31 is 13 days away)
        val soonStatus = MedDateUtils.calculateStatus("2026-12-31", today, cutoffDays)
        assertEquals(ExpiryStatus.EXPIRING_SOON, soonStatus)

        // Safe batch (beyond 45 days: 2027-05-15)
        val safeStatus = MedDateUtils.calculateStatus("2027-05-15", today, cutoffDays)
        assertEquals(ExpiryStatus.SAFE, safeStatus)
    }

    @Test
    fun testFefoSortingOrder() {
        // Pre-seeded batches
        val batches = listOf(
            MedicineBatch(batchId = 101, name = "Paracetamol", quantity = 20, expiryDate = "2026-12-31"),
            MedicineBatch(batchId = 102, name = "Cetirizine", quantity = 15, expiryDate = "2027-05-15"),
            MedicineBatch(batchId = 103, name = "ORS Powder", quantity = 10, expiryDate = "2026-11-20"),
            MedicineBatch(batchId = 104, name = "Amoxicillin", quantity = 12, expiryDate = "2027-01-25")
        )

        // FEFO order: Oldest expiry first
        val fefoSorted = batches.sortedWith(
            compareBy<MedicineBatch> { it.expiryDate }.thenBy { it.batchId }
        )

        assertEquals(103, fefoSorted[0].batchId) // 2026-11-20 (Oldest / Earliest)
        assertEquals(101, fefoSorted[1].batchId) // 2026-12-31
        assertEquals(104, fefoSorted[2].batchId) // 2027-01-25
        assertEquals(102, fefoSorted[3].batchId) // 2027-05-15 (Furthest)
    }

    @Test
    fun testLifoUndoStackOrdering() {
        val stack = mutableListOf<DeletedBatch>()

        // Push 3 deletions
        stack.add(0, DeletedBatch(id = 1, batchId = 101, name = "Paracetamol", quantity = 20, expiryDate = "2026-12-31", barcode = "101", deletedAt = 1000L))
        stack.add(0, DeletedBatch(id = 2, batchId = 103, name = "ORS Powder", quantity = 10, expiryDate = "2026-11-20", barcode = "103", deletedAt = 2000L))
        stack.add(0, DeletedBatch(id = 3, batchId = 104, name = "Amoxicillin", quantity = 12, expiryDate = "2027-01-25", barcode = "104", deletedAt = 3000L))

        // Pop Top (Last In, First Out)
        val top = stack.removeAt(0)
        assertEquals(104, top.batchId) // Last removed is popped first

        val next = stack.removeAt(0)
        assertEquals(103, next.batchId)

        val last = stack.removeAt(0)
        assertEquals(101, last.batchId)

        assertTrue(stack.isEmpty())
    }

    @Test
    fun testIsoDateValidation() {
        assertTrue(MedDateUtils.isValidIsoDate("2026-12-31"))
        assertTrue(MedDateUtils.isValidIsoDate("2027-01-01"))
        assertFalse(MedDateUtils.isValidIsoDate("invalid-date"))
        assertFalse(MedDateUtils.isValidIsoDate("31/12/2026"))
        assertFalse(MedDateUtils.isValidIsoDate("2026-13-45"))
    }
}
