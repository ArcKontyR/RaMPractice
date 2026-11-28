package ru.arckontyr.profile.ui

import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect

@Composable
fun TimePickerDialog(
    context: Context,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
) {
    DisposableEffect(Unit) {
        val dialog = TimePickerDialog(
            context,
            { _, h, m -> onConfirm(h, m) },
            initialHour,
            initialMinute,
            true,   // is24HourView
        ).apply {
            setOnCancelListener { onDismiss() }
            show()
        }
        onDispose { dialog.dismiss() }
    }
}