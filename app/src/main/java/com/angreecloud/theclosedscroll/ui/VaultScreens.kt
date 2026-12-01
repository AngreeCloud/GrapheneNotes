package com.angreecloud.theclosedscroll.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.angreecloud.theclosedscroll.data.PinPolicy
import com.angreecloud.theclosedscroll.model.Note
import kotlinx.coroutines.launch

@Composable
fun VaultLoadingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun VaultSetupScreen(
    onCreate: suspend (CharArray) -> Result<Unit>,
    onCreated: () -> Unit,
) {
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun submit() {
        error = null
        if (!PinPolicy.isValid(password)) {
            error = "Use 4–16 digits."
            return
        }
        if (password != confirm) {
            error = "The PINs don't match."
            return
        }
        if (busy) return
        busy = true
        scope.launch {
            val result = onCreate(password.toCharArray())
            busy = false
            if (result.isSuccess) {
                onCreated()
            } else {
                error = result.exceptionOrNull()?.message ?: "Couldn't create the vault."
            }
        }
    }

    VaultAuthLayout(
        title = "Set your PIN",
        subtitle = "Choose a 4–16 digit PIN you can remember. Set it up here, in the app — don't store it in a password manager.",
    ) {
        PinField(value = password, onValueChange = { password = it }, label = "PIN")
        Spacer(Modifier.height(12.dp))
        PinField(value = confirm, onValueChange = { confirm = it }, label = "Confirm PIN")
        ErrorText(error)
        Spacer(Modifier.height(20.dp))
        AuthButton(text = "Set PIN", busy = busy, onClick = ::submit)
    }
}

@Composable
fun VaultUnlockScreen(
    onUnlock: suspend (CharArray) -> Result<List<Note>>,
    onUnlocked: (List<Note>) -> Unit,
    biometricAvailable: Boolean = false,
    biometricMessage: String? = null,
    onBiometricUnlock: (() -> Unit)? = null,
) {
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var textMode by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun submit() {
        if (busy) return
        error = null
        if (!textMode && !PinPolicy.isValid(password)) {
            error = "Use 4–16 digits."
            return
        }
        if (textMode && password.isEmpty()) {
            error = "Enter your password."
            return
        }
        busy = true
        scope.launch {
            val result = onUnlock(password.toCharArray())
            busy = false
            val notes = result.getOrNull()
            if (notes != null) {
                onUnlocked(notes)
            } else {
                error = "Wrong PIN."
                failed = true
            }
        }
    }

    VaultAuthLayout(
        title = "Vault locked",
        subtitle = if (textMode) {
            "Enter the password you set in an earlier version."
        } else {
            "Enter your 4–16 digit PIN to open it."
        },
    ) {
        PinField(
            value = password,
            onValueChange = { password = it },
            label = if (textMode) "Password" else "PIN",
            digitsOnly = !textMode,
        )
        ErrorText(error)
        if (failed && !textMode) {
            TextButton(onClick = {
                textMode = true
                password = ""
                error = null
                failed = false
            }) {
                Text(
                    text = "Use a text password",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else if (textMode) {
            TextButton(onClick = {
                textMode = false
                password = ""
                error = null
            }) {
                Text(
                    text = "Use the number pad",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        AuthButton(text = "Unlock", busy = busy, onClick = ::submit)

        if (biometricAvailable && onBiometricUnlock != null) {
            Spacer(Modifier.height(10.dp))
            TextButton(
                onClick = onBiometricUnlock,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Unlock with biometrics",
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        if (biometricMessage != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = biometricMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun VaultAuthLayout(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = 28.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "GrapheneNotes",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(28.dp))
        content()
    }
}

@Composable
internal fun PinField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    digitsOnly: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            onValueChange(if (digitsOnly) PinPolicy.sanitize(raw) else raw.take(64))
        },
        label = { Text(label) },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (digitsOnly) KeyboardType.NumberPassword else KeyboardType.Password,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ErrorText(error: String?) {
    if (error == null) return
    Spacer(Modifier.height(10.dp))
    Text(
        text = error,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
    )
}

@Composable
private fun AuthButton(text: String, busy: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !busy,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
    ) {
        if (busy) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp),
            )
        } else {
            Text(text)
        }
    }
}
