package com.angreecloud.theclosedscroll.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.angreecloud.theclosedscroll.data.PinPolicy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ChangePinDialog(
    onDismiss: () -> Unit,
    onChange: (current: CharArray, new: CharArray) -> Result<Unit>,
) {
    var current by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("Change PIN") },
        text = {
            Column {
                Text(
                    text = "Enter your current PIN, then choose a new 4–16 digit PIN. Your notes stay encrypted; only the PIN is changed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                PinField(
                    value = current,
                    onValueChange = { current = it },
                    label = "Current PIN",
                    // Older vaults could use letters, so this field stays flexible.
                    digitsOnly = false,
                )
                Spacer(Modifier.height(8.dp))
                PinField(
                    value = newPin,
                    onValueChange = { newPin = it },
                    label = "New PIN",
                )
                Spacer(Modifier.height(8.dp))
                PinField(
                    value = confirm,
                    onValueChange = { confirm = it },
                    label = "Confirm new PIN",
                )
                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !busy,
                onClick = {
                    error = null
                    if (current.isEmpty()) {
                        error = "Enter your current PIN."
                        return@TextButton
                    }
                    if (!PinPolicy.isValid(newPin)) {
                        error = "Use 4–16 digits for the new PIN."
                        return@TextButton
                    }
                    if (newPin != confirm) {
                        error = "The new PINs don't match."
                        return@TextButton
                    }
                    if (newPin == current) {
                        error = "Choose a new PIN."
                        return@TextButton
                    }
                    busy = true
                    scope.launch {
                        val result = withContext(Dispatchers.Default) {
                            onChange(current.toCharArray(), newPin.toCharArray())
                        }
                        busy = false
                        if (result.isSuccess) {
                            onDismiss()
                        } else {
                            error = result.exceptionOrNull()?.message
                                ?: "Couldn't change the PIN."
                        }
                    }
                },
            ) {
                Text(if (busy) "Changing…" else "Change")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !busy) {
                Text("Cancel")
            }
        },
    )
}
