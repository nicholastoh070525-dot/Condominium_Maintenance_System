package com.example.condominium_maintenance_system.ui.useraccess.order

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.example.condominium_maintenance_system.data.model.VisitorDateTimeRules

internal class TimeInputVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = VisitorDateTimeRules.normalizeTimeDigits(text.text)
        if (digits.length <= 2) {
            return TransformedText(AnnotatedString(digits), OffsetMapping.Identity)
        }

        val transformed = "${digits.take(2)}:${digits.drop(2)}"
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                if (offset <= 2) offset else (offset + 1).coerceAtMost(transformed.length)

            override fun transformedToOriginal(offset: Int): Int =
                if (offset <= 2) offset else (offset - 1).coerceAtMost(digits.length)
        }
        return TransformedText(AnnotatedString(transformed), offsetMapping)
    }
}
