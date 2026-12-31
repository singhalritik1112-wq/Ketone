package com.fastingtracker.presentation.components

import androidx.compose.runtime.Composable
import com.fastingtracker.ui.components.KetoneDateTimePickerDialog
import java.time.Instant

/**
 * iOS-style 24-hour wheel date/time picker returning an exact [Instant]
 * in the device's current time zone.
 */
@Composable
fun DateTimePickerFlow(
    initialInstant: Instant,
    onConfirm: (Instant) -> Unit,
    onDismiss: () -> Unit
) {
    KetoneDateTimePickerDialog(
        initialInstant = initialInstant,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}
