package com.angreecloud.theclosedscroll.ui

import androidx.activity.compose.BackHandler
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
import com.angreecloud.theclosedscroll.model.sampleFolders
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
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        screen = if (repository.hasVault()) VaultScreen.Locked else VaultScreen.Setup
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
) {
    var screen by remember { mutableStateOf<AppScreen>(AppScreen.Home) }
    var filter by remember { mutableStateOf("All") }
    var query by remember { mutableStateOf("") }
    var folders by remember { mutableStateOf(sampleFolders) }
    var pendingDelete by remember { mutableStateOf<Note?>(null) }

    BackHandler(enabled = screen != AppScreen.Home) {
        screen = AppScreen.Home
    }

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
            onCreate = { folders = folders + Folder(it, 0) },
        )

        AppScreen.Settings -> SettingsScreen(
            settings = settings,
            onUpdate = onUpdateSettings,
            onBack = { screen = AppScreen.Home },
            onLock = onLock,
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
