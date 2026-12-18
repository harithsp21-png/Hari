package com.example.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

enum class ExpiryStatus {
    EXPIRED,
    EXPIRING_SOON,
    SAFE
}

object MedDateUtils {
    val ISO_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    val DISPLAY_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    /**
     * Formats an ISO string (yyyy-MM-dd) to DD/MM/YYYY.
     */
    fun formatToDisplay(isoDateString: String): String {
        return try {
            val parsed = LocalDate.parse(isoDateString, ISO_FORMATTER)
            parsed.format(DISPLAY_FORMATTER)
        } catch (_: Exception) {
            isoDateString
        }
    }

    /**
     * Formats a LocalDate to ISO yyyy-MM-dd.
     */
    fun formatToIso(date: LocalDate): String {
        return date.format(ISO_FORMATTER)
    }

    /**
     * Parses an ISO date string safely.
     */
    fun parseIsoDate(isoDateString: String): LocalDate? {
        return try {
            LocalDate.parse(isoDateString, ISO_FORMATTER)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Determines status given an expiry date string, reference today's date, and cutoff days.
     */
    fun calculateStatus(
        expiryDateString: String,
        referenceDate: LocalDate,
        cutoffDays: Long
    ): ExpiryStatus {
        val expiry = parseIsoDate(expiryDateString) ?: return ExpiryStatus.SAFE
        val cutoffDate = referenceDate.plusDays(cutoffDays)

        return when {
            expiry.isBefore(referenceDate) -> ExpiryStatus.EXPIRED
            !expiry.isAfter(cutoffDate) -> ExpiryStatus.EXPIRING_SOON
            else -> ExpiryStatus.SAFE
        }
    }

    /**
     * Calculates days until expiry from reference date.
     * Negative values indicate expired.
     */
    fun getDaysUntilExpiry(
        expiryDateString: String,
        referenceDate: LocalDate
    ): Long {
        val expiry = parseIsoDate(expiryDateString) ?: return 0
        return ChronoUnit.DAYS.between(referenceDate, expiry)
    }

    /**
     * Validates if a date string is a valid ISO date.
     */
    fun isValidIsoDate(dateString: String): Boolean {
        return try {
            LocalDate.parse(dateString, ISO_FORMATTER)
            true
        } catch (_: Exception) {
            false
        }
    }
}
