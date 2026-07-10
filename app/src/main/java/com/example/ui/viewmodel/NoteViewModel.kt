package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

sealed class Screen {
    object Welcome : Screen()
    object Home : Screen()
    data class EditNote(val noteId: Int?) : Screen()
    object SyncSettings : Screen()
    object GeneralSettings : Screen()
}

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val database = NoteDatabase.getDatabase(application)
    private val noteDao = database.noteDao()
    val settingsManager = SettingsManager(application)
    val syncManager = WebDavSyncManager(application, noteDao, settingsManager)

    // Screen navigation state
    var currentScreen by mutableStateOf<Screen>(
        if (settingsManager.isFirstLaunch) Screen.Welcome else Screen.Home
    )

    // Selected category filter
    var selectedCategory by mutableStateOf("All")

    // Search query
    var searchQuery by mutableStateOf("")

    // List of active notes (filtered by search and category reactively)
    val allActiveNotes: StateFlow<List<Note>> = noteDao.getAllActiveNotes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // List of archived notes
    val archivedNotes: StateFlow<List<Note>> = noteDao.getArchivedNotes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // List of custom user categories
    val customCategories: StateFlow<List<String>> = noteDao.getAllCategories()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Selected theme, language and dynamic colors
    var currentThemeMode by mutableStateOf(settingsManager.themeMode)
        private set

    var currentLanguage by mutableStateOf(settingsManager.language)
        private set

    var isDynamicColor by mutableStateOf(settingsManager.isDynamicColor)
        private set

    init {
        // Apply language context setting on launch
        updateLocaleContext(application, settingsManager.language)
        
        // Seed default sample notes on very first launch to avoid empty slate
        if (settingsManager.isFirstLaunch) {
            seedSampleNotes()
        }
    }

    private fun seedSampleNotes() {
        viewModelScope.launch {
            noteDao.insertNote(
                Note(
                    title = "🚀 Welcome to Markdown Notes",
                    content = """
                        # Getting Started with Markdown Notes
                        This app supports full offline storage, cloud backup, and custom design layouts!
                        
                        ## Supported Formatting Styles:
                        - **Bold Typography** with double asterisks.
                        - *Italic Highlights* with single asterisks.
                        - Inline code formatting using `backticks`.
                        - Bullet point list structures.
                        
                        ## Interactive Checklists:
                        - [x] Onboarding completed
                        - [ ] Write my first custom note
                        - [ ] Setup WebDAV backup credentials
                        
                        ## Dynamic Themes:
                        Try switching to **iOS Liquid Glass** or **Xiaomi Style** in the settings menu!
                    """.trimIndent(),
                    category = "Ideas",
                    isPinned = true
                )
            )
            noteDao.insertNote(
                Note(
                    title = "📝 Personal Journal",
                    content = """
                        # Daily Reflection
                        Writing notes down helps clear the mind and organize schedules.
                        
                        - [x] Morning run completed
                        - [ ] Design custom app icon vector
                        - [ ] Read 5 pages of a book
                        
                        Stay offline-first, protect your privacy!
                    """.trimIndent(),
                    category = "Personal"
                )
            )
        }
    }

    fun navigateTo(screen: Screen) {
        currentScreen = screen
    }

    fun updateThemeMode(mode: String) {
        settingsManager.themeMode = mode
        currentThemeMode = mode
    }

    fun updateLanguage(lang: String) {
        settingsManager.language = lang
        currentLanguage = lang
        updateLocaleContext(getApplication(), lang)
    }

    fun updateDynamicColor(enabled: Boolean) {
        settingsManager.isDynamicColor = enabled
        isDynamicColor = enabled
    }

    fun completeOnboarding() {
        settingsManager.isFirstLaunch = false
        navigateTo(Screen.Home)
    }

    // CRUD Note Actions
    fun saveNote(id: Int?, title: String, content: String, category: String, isPinned: Boolean, isArchived: Boolean) {
        viewModelScope.launch {
            val note = Note(
                id = id ?: 0,
                title = if (title.isBlank()) "Untitled Note" else title,
                content = content,
                category = if (category.isBlank()) "All" else category,
                isPinned = isPinned,
                isArchived = isArchived,
                isSynced = false, // Set false to trigger sync on edit/create
                updatedAt = System.currentTimeMillis()
            )
            noteDao.insertNote(note)
            navigateTo(Screen.Home)
        }
    }

    fun togglePin(note: Note) {
        viewModelScope.launch {
            noteDao.insertNote(note.copy(isPinned = !note.isPinned, isSynced = false, updatedAt = System.currentTimeMillis()))
        }
    }

    fun toggleArchive(note: Note) {
        viewModelScope.launch {
            noteDao.insertNote(note.copy(isArchived = !note.isArchived, isSynced = false, updatedAt = System.currentTimeMillis()))
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            noteDao.deleteNote(note)
        }
    }

    suspend fun getNoteById(id: Int): Note? {
        return noteDao.getNoteById(id)
    }

    fun triggerCloudSync(isSandbox: Boolean) {
        viewModelScope.launch {
            syncManager.performSync(isSandbox)
        }
    }

    fun resetSyncStatus() {
        syncManager.resetStatus()
    }

    /**
     * Set dynamic language configuration inside the app context.
     */
    private fun updateLocaleContext(context: Context, languageCode: String) {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        val resources = context.resources
        val config = resources.configuration
        config.setLocale(locale)
        context.createConfigurationContext(config)
    }
}
