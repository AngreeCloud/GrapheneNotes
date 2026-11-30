package com.angreecloud.theclosedscroll.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.platform.LocalContext
import com.angreecloud.theclosedscroll.data.VaultRepository
import com.angreecloud.theclosedscroll.model.Folder
import com.angreecloud.theclosedscroll.model.Note
import com.angreecloud.theclosedscroll.model.sampleFolders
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
    val notes = remember { mutableStateListOf<Note>() }
    var screen by remember { mutableStateOf<VaultScreen>(VaultScreen.Loading) }

    LaunchedEffect(Unit) {
        screen = if (repository.hasVault()) VaultScreen.Locked else VaultScreen.Setup
    }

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
            onSave = { note -> repository.saveNote(note) },
            onLock = {
                repository.lock()
                notes.clear()
                screen = VaultScreen.Locked
            },
        )
    }
}

@Composable
private fun NotesApp(
    notes: SnapshotStateList<Note>,
    onSave: (Note) -> Unit,
    onLock: () -> Unit,
) {
    var screen by remember { mutableStateOf<AppScreen>(AppScreen.Home) }
    var filter by remember { mutableStateOf("All") }
    var folders by remember { mutableStateOf(sampleFolders) }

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
                    onBack = { screen = AppScreen.Home },
                    onChange = { save(it) },
                )
            }
        }
    }
}
