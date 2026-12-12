package com.example.condominium_maintenance_system.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class VisitorDateTimeValidation(
    val isoValue: String? = null,
    val displayValue: String? = null,
    val dateError: String? = null,
    val timeError: String? = null
) {
    val isValid: Boolean
        get() = isoValue != null && dateError == null && timeError == null
}

object VisitorDateTimeRules {
    fun datePickerMillis(
        dateText: String?,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val localDate = dateText
            ?.takeIf { it.isNotBlank() }
            ?.let { text ->
                runCatching {
                    SimpleDateFormat("dd/MM/yyyy", Locale.US).apply {
                        isLenient = false
                        this.timeZone = timeZone
                    }.parse(text.trim())
                }.getOrNull()
            }
        val local = Calendar.getInstance(timeZone).apply {
            if (localDate == null) timeInMillis = nowMillis else time = localDate
        }
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                local.get(Calendar.YEAR),
                local.get(Calendar.MONTH),
                local.get(Calendar.DAY_OF_MONTH),
                0,
                0,
                0
            )
            set(Calendar.MILLISECOND, 0)
        }
        return utc.timeInMillis
    }

    fun dateTextFromPickerMillis(pickerMillis: Long): String =
        SimpleDateFormat("dd/MM/yyyy", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(pickerMillis))

    fun formatDateInput(input: String): String {
        val digits = input.filter(Char::isDigit).take(8)
        return buildString {
            digits.forEachIndexed { index, character ->
                if (index == 2 || index == 4) append('/')
                append(character)
            }
        }
    }

    fun formatTimeInput(input: String): String {
        val digits = normalizeTimeDigits(input)
        return if (digits.length <= 2) {
            digits
        } else {
            "${digits.take(2)}:${digits.drop(2)}"
        }
    }

    fun normalizeTimeDigits(input: String): String =
        input.filter(Char::isDigit).take(4)

    fun validate(
        dateText: String,
        timeText: String,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): VisitorDateTimeValidation {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.US).apply {
            isLenient = false
            this.timeZone = timeZone
        }
        val date = runCatching { dateFormat.parse(dateText.trim()) }.getOrNull()
            ?: return VisitorDateTimeValidation(
                dateError = "Use a valid date in DD/MM/YYYY format."
            )

        val calendar = Calendar.getInstance(timeZone).apply {
            time = date
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val today = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (calendar.before(today)) {
            return VisitorDateTimeValidation(
                dateError = "Visit date cannot be in the past."
            )
        }

        val timeDigits = normalizeTimeDigits(timeText)
        if (timeDigits.length != 4) {
            return VisitorDateTimeValidation(
                timeError = "Use 24-hour time in HH:mm format, such as 09:00."
            )
        }
        val hour = timeDigits.take(2).toIntOrNull()
        val minute = timeDigits.drop(2).toIntOrNull()
        if (hour == null || minute == null || hour !in 0..23 || minute !in 0..59) {
            return VisitorDateTimeValidation(
                timeError = "Use 24-hour time in HH:mm format, such as 09:00."
            )
        }

        calendar.set(Calendar.HOUR_OF_DAY, hour)
        calendar.set(Calendar.MINUTE, minute)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        if (calendar.timeInMillis <= nowMillis) {
            return VisitorDateTimeValidation(
                isoValue = null,
                dateError = null,
                timeError = "Visit date and time must be in the future."
            )
        }

        val selectedDate: Date = calendar.time
        val isoValue = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).apply {
            this.timeZone = timeZone
        }.format(selectedDate)
        val displayValue = SimpleDateFormat("dd MMM yyyy · HH:mm", Locale.US).apply {
            this.timeZone = timeZone
        }.format(selectedDate)
        return VisitorDateTimeValidation(
            isoValue = isoValue,
            displayValue = displayValue
        )
    }

    fun formatStoredTimestamp(
        value: String,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val trimmed = value.trim()
        if (trimmed.isBlank()) return "—"

        val parsed = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX"
        ).firstNotNullOfOrNull { pattern ->
            runCatching {
                SimpleDateFormat(pattern, Locale.US).apply {
                    isLenient = false
                }.parse(trimmed)
            }.getOrNull()
        }

        return if (parsed != null) {
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply {
                this.timeZone = timeZone
            }.format(parsed)
        } else {
            trimmed.replace("T", " ").take(16)
        }
    }
}
