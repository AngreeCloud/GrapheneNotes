package com.angreecloud.theclosedscroll.ui

import androidx.activity.compose.BackHandler
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.angreecloud.theclosedscroll.data.BiometricVault
import com.angreecloud.theclosedscroll.data.ReleaseInfo
import com.angreecloud.theclosedscroll.data.UpdateCheckSchedule
import com.angreecloud.theclosedscroll.data.UpdateChecker
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.angreecloud.theclosedscroll.data.AppSettings
import com.angreecloud.theclosedscroll.data.SettingsRepository
import com.angreecloud.theclosedscroll.data.VaultRepository
import com.angreecloud.theclosedscroll.model.Folder
import com.angreecloud.theclosedscroll.model.Note
import com.angreecloud.theclosedscroll.ui.theme.TheClosedScrollTheme
import com.angreecloud.theclosedscroll.ui.theme.family
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private sealed interface VaultScreen {
    data object Loading : VaultScreen
    data object Setup : VaultScreen
    data object Locked : VaultScreen
    data object Unlocked : VaultScreen
}

private sealed interface AppScreen {
    data object Home : AppScreen
    data object Folders : AppScreen
    data object Settings : AppScreen
    data class Editor(val noteId: String) : AppScreen
}

@Composable
fun TheClosedScrollApp() {
    val context = LocalContext.current
    val repository = remember { VaultRepository(context.applicationContext) }
    val settingsRepository = remember { SettingsRepository(context.applicationContext) }
    val settings = settingsRepository.settings
    val notes = remember { mutableStateListOf<Note>() }
    var screen by remember { mutableStateOf<VaultScreen>(VaultScreen.Loading) }
    var backgroundedAt by remember { mutableStateOf(0L) }
    var biometricSupported by remember { mutableStateOf(false) }
    var biometricAvailable by remember { mutableStateOf(false) }
    var biometricMessage by remember { mutableStateOf<String?>(null) }
    var showDuressDialog by remember { mutableStateOf(false) }
    var showChangePinDialog by remember { mutableStateOf(false) }
    var update by remember { mutableStateOf<ReleaseInfo?>(null) }
    var updateRefreshToken by remember { mutableStateOf(0) }
    var lastUpdateCheckAt by remember { mutableStateOf(0L) }
    val appVersion = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "1.1.0"
    }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        screen = if (repository.hasVault()) VaultScreen.Locked else VaultScreen.Setup
        biometricSupported = BiometricManager.from(context).canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG,
        ) == BiometricManager.BIOMETRIC_SUCCESS
        biometricAvailable = biometricSupported && BiometricVault.hasEnvelope(context)
    }

    fun promptInfo(negative: String) = BiometricPrompt.PromptInfo.Builder()
        .setTitle("GrapheneNotes")
        .setSubtitle("Confirm it's you")
        .setNegativeButtonText(negative)
        .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        .build()

    fun promptBiometricUnlock() {
        val activity = context as? FragmentActivity
        if (activity == null) {
            biometricMessage = "Biometric prompt is unavailable."
            return
        }
        val envelope = BiometricVault.readEnvelope(context)
        if (envelope == null) {
            biometricAvailable = false
            biometricMessage = "Biometric unlock is not set up."
            return
        }

        try {
            val cipher = BiometricVault.decryptCipher(envelope.iv)
            val prompt = BiometricPrompt(
                activity,
                ContextCompat.getMainExecutor(activity),
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        runCatching {
                            val key = result.cryptoObject?.cipher?.doFinal(envelope.data)
                                ?: throw IllegalStateException("No cipher")
                            val loaded = repository.unlockWithMasterKey(key)
                            notes.clear()
                            notes.addAll(loaded)
                            biometricMessage = null
                            screen = VaultScreen.Unlocked
                        }.onFailure {
                            BiometricVault.clear(context)
                            biometricAvailable = false
                            biometricMessage = "Biometric unlock is no longer available. Use your PIN."
                        }
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        biometricMessage = if (
                            errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                            errorCode == BiometricPrompt.ERROR_USER_CANCELED
                        ) {
                            null
                        } else {
                            errString.toString()
                        }
                    }
                },
            )
            prompt.authenticate(promptInfo("Use password"), BiometricPrompt.CryptoObject(cipher))
        } catch (e: Exception) {
            BiometricVault.clear(context)
            biometricAvailable = false
            biometricMessage = "Biometric unlock is no longer available. Use your PIN."
        }
    }

    fun setBiometric(enabled: Boolean) {
        if (!enabled) {
            BiometricVault.clear(context)
            biometricAvailable = false
            biometricMessage = null
            settingsRepository.update { it.copy(biometricEnabled = false) }
            return
        }

        val activity = context as? FragmentActivity
        if (activity == null) {
            biometricMessage = "Biometric prompt is unavailable."
            return
        }
        val masterKey = repository.masterKeyCopy()
        if (masterKey == null) {
            biometricMessage = "Unlock the vault first."
            return
        }

        val cipher = try {
            BiometricVault.encryptCipher()
        } catch (e: Exception) {
            masterKey.fill(0)
            biometricMessage = "Biometric unlock is not available on this device."
            return
        }

        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    try {
                        val authorized = result.cryptoObject?.cipher
                            ?: throw IllegalStateException("No cipher")
                        BiometricVault.writeEnvelope(context, authorized, masterKey)
                        biometricSupported = true
                        biometricAvailable = true
                        biometricMessage = null
                        settingsRepository.update { it.copy(biometricEnabled = true) }
                    } catch (e: Exception) {
                        biometricMessage = "Couldn't enable biometric unlock."
                    } finally {
                        masterKey.fill(0)
                    }
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    masterKey.fill(0)
                    biometricMessage = if (
                        errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                        errorCode == BiometricPrompt.ERROR_USER_CANCELED
                    ) {
                        null
                    } else {
                        errString.toString()
                    }
                }
            },
        )
        prompt.authenticate(promptInfo("Cancel"), BiometricPrompt.CryptoObject(cipher))
    }

    LaunchedEffect(
        updateRefreshToken,
        screen,
        settings.checkForUpdates,
        settings.preReleaseNotifications,
    ) {
        if (!settings.checkForUpdates) {
            update = null
            return@LaunchedEffect
        }
        // Wait until the vault is open; the app should not talk to the network while locked.
        if (screen != VaultScreen.Unlocked) return@LaunchedEffect

        val now = System.currentTimeMillis()
        if (!UpdateCheckSchedule.isDue(true, lastUpdateCheckAt, now)) return@LaunchedEffect
        lastUpdateCheckAt = now

        val release = withContext(Dispatchers.IO) {
            UpdateChecker.latest(settings.preReleaseNotifications)
        }
        update = release?.takeIf { UpdateChecker.isNewer(it.version, appVersion) }
    }

    // A release can appear while the app is merely backgrounded, so retry when
    // it comes back instead of relying on a single cold-start check.
    DisposableEffect(lifecycleOwner, screen, settings.checkForUpdates) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START &&
                screen == VaultScreen.Unlocked &&
                settings.checkForUpdates
            ) {
                updateRefreshToken++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(lifecycleOwner, screen, settings.autoLockMinutes) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> backgroundedAt = System.currentTimeMillis()
                Lifecycle.Event.ON_START -> {
                    if (screen == VaultScreen.Unlocked && settings.autoLockMinutes > 0 && backgroundedAt > 0) {
                        val elapsed = System.currentTimeMillis() - backgroundedAt
                        if (elapsed >= settings.autoLockMinutes * 60_000L) {
                            repository.lock()
                            notes.clear()
                            screen = VaultScreen.Locked
                        }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    TheClosedScrollTheme(theme = settings.theme) {
        when (screen) {
            VaultScreen.Loading -> VaultLoadingScreen()

            VaultScreen.Setup -> VaultSetupScreen(
                onCreate = { password ->
                    withContext(Dispatchers.Default) { repository.createVault(password) }
                },
                onCreated = {
                    notes.clear()
                    screen = VaultScreen.Unlocked
                },
            )

            VaultScreen.Locked -> VaultUnlockScreen(
                onUnlock = { password ->
                    withContext(Dispatchers.Default) {
                        val result = repository.unlock(password)
                        if (result.isSuccess) {
                            Result.success(withContext(Dispatchers.IO) { repository.loadNotes() })
                        } else {
                            Result.failure(
                                result.exceptionOrNull() ?: IllegalStateException("Unlock failed"),
                            )
                        }
                    }
                },
                onUnlocked = { loaded ->
                    notes.clear()
                    notes.addAll(loaded)
                    screen = VaultScreen.Unlocked
                },
                biometricAvailable = biometricAvailable,
                biometricMessage = biometricMessage,
                onBiometricUnlock = { promptBiometricUnlock() },
            )

            VaultScreen.Unlocked -> NotesApp(
                notes = notes,
                settings = settings,
                onUpdateSettings = { transform -> settingsRepository.update(transform) },
                onSave = { note -> repository.saveNote(note) },
                onDelete = { note -> repository.deleteNote(note) },
                onLock = {
                    repository.lock()
                    notes.clear()
                    screen = VaultScreen.Locked
                },
                biometricAvailable = biometricSupported,
                onToggleBiometric = { enabled -> setBiometric(enabled) },
                onOpenChangePin = { showChangePinDialog = true },
                onOpenDuress = { showDuressDialog = true },
                appVersion = appVersion,
                update = update,
            )
        }

        if (showDuressDialog) {
            DuressPasswordDialog(
                onDismiss = { showDuressDialog = false },
                onSet = { password -> repository.createDuressVault(password) },
                onSuccess = {
                    // Resetting the duress PIN from the decoy vault invalidates the
                    // notes it was showing, so force a fresh unlock.
                    if (repository.isDuressMode()) {
                        repository.lock()
                        notes.clear()
                        screen = VaultScreen.Locked
                    }
                },
            )
        }

        if (showChangePinDialog) {
            ChangePinDialog(
                onDismiss = { showChangePinDialog = false },
                onChange = { current, newPin ->
                    repository.changePassword(current, newPin)
                },
            )
        }
    }
}

@Composable
private fun NotesApp(
    notes: SnapshotStateList<Note>,
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onSave: (Note) -> Unit,
    onDelete: (Note) -> Unit,
    onLock: () -> Unit,
    biometricAvailable: Boolean,
    onToggleBiometric: (Boolean) -> Unit,
    onOpenChangePin: () -> Unit,
    onOpenDuress: () -> Unit,
    appVersion: String,
    update: ReleaseInfo?,
) {
    var screen by remember { mutableStateOf<AppScreen>(AppScreen.Home) }
    var filter by remember { mutableStateOf("All") }
    var query by remember { mutableStateOf("") }
    var createdFolders by remember { mutableStateOf(setOf<String>()) }
    var pendingDelete by remember { mutableStateOf<Note?>(null) }

    BackHandler(enabled = screen != AppScreen.Home) {
        screen = AppScreen.Home
    }

    val folderCounts = notes.groupingBy { it.folder }.eachCount()
    val folders = (folderCounts.keys + createdFolders)
        .sorted()
        .map { Folder(it, folderCounts[it] ?: 0) }

    fun save(updated: Note) {
        val index = notes.indexOfFirst { it.id == updated.id }
        if (index >= 0) {
            notes[index] = updated
        } else {
            notes.add(0, updated)
        }
        onSave(updated)
    }

    when (val current = screen) {
        AppScreen.Home -> HomeScreen(
            notes = notes,
            filter = filter,
            query = query,
            layout = settings.layout,
            onQueryChange = { query = it },
            onFilterChange = { filter = it },
            onOpenFolders = { screen = AppScreen.Folders },
            onOpenSettings = { screen = AppScreen.Settings },
            onOpenNote = { screen = AppScreen.Editor(it.id) },
            onNewNote = {
                val folder = if (filter == "All") "Journal" else filter
                val note = Note(title = "", body = "", folder = folder, edited = "Just now")
                notes.add(0, note)
                onSave(note)
                screen = AppScreen.Editor(note.id)
            },
            onDeleteRequest = { pendingDelete = it },
        )

        AppScreen.Folders -> FoldersScreen(
            folders = folders,
            active = filter,
            onBack = { screen = AppScreen.Home },
            onSelect = {
                filter = it
                screen = AppScreen.Home
            },
            onCreate = { createdFolders = createdFolders + it },
        )

        AppScreen.Settings -> SettingsScreen(
            settings = settings,
            onUpdate = onUpdateSettings,
            onBack = { screen = AppScreen.Home },
            onLock = onLock,
            biometricAvailable = biometricAvailable,
            onToggleBiometric = onToggleBiometric,
            onChangePin = onOpenChangePin,
            onDuressClick = onOpenDuress,
            appVersion = appVersion,
            update = update,
        )

        is AppScreen.Editor -> {
            val note = notes.firstOrNull { it.id == current.noteId }
            if (note == null) {
                LaunchedEffect(current.noteId) { screen = AppScreen.Home }
            } else {
                NoteEditorScreen(
                    note = note,
                    fontFamily = settings.font.family,
                    onBack = { screen = AppScreen.Home },
                    onChange = { save(it) },
                    onDeleteRequest = { pendingDelete = note },
                )
            }
        }
    }

    pendingDelete?.let { note ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete note?") },
            text = {
                Text("The encrypted file will be overwritten and removed. This cannot be undone.")
            },
            confirmButton = {
                TextButton(onClick = {
                    val open = screen
                    if (open is AppScreen.Editor && open.noteId == note.id) {
                        screen = AppScreen.Home
                    }
                    notes.remove(note)
                    onDelete(note)
                    pendingDelete = null
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}
