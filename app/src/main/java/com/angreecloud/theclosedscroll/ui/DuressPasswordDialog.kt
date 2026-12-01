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
fun DuressPasswordDialog(
    onDismiss: () -> Unit,
    onSet: (CharArray) -> Result<Unit>,
    onSuccess: () -> Unit = {},
) {
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("Duress PIN") },
        text = {
            Column {
                Text(
                    text = "A second PIN that opens a decoy vault. Setting it here replaces any previous duress PIN. It must differ from your vault PIN.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                PinField(
                    value = password,
                    onValueChange = { password = it },
                    label = "PIN",
                )
                Spacer(Modifier.height(8.dp))
                PinField(
                    value = confirm,
                    onValueChange = { confirm = it },
                    label = "Confirm PIN",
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
                    if (!PinPolicy.isValid(password)) {
                        error = "Use 4–16 digits."
                        return@TextButton
                    }
                    if (password != confirm) {
                        error = "The PINs don't match."
                        return@TextButton
                    }
                    busy = true
                    scope.launch {
                        val result = withContext(Dispatchers.Default) {
                            onSet(password.toCharArray())
                        }
                        busy = false
                        if (result.isSuccess) {
                            onSuccess()
                            onDismiss()
                        } else {
                            error = result.exceptionOrNull()?.message
                                ?: "Couldn't set the duress PIN."
                        }
                    }
                },
            ) {
                Text(if (busy) "Setting…" else "Set")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !busy) {
                Text("Cancel")
            }
        },
    )
}
