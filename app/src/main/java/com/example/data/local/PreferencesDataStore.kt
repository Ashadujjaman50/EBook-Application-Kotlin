package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.repository.SettingsRepository
import com.example.domain.model.AppPreferences
import com.example.domain.model.AppThemeMode
import com.example.domain.model.LibrarySortOption
import com.example.domain.model.LibraryViewMode
import com.example.domain.model.LineHeightOption
import com.example.domain.model.ReadingFontOption
import com.example.domain.model.ReadingPreferences
import com.example.domain.model.ReadingTheme
import com.example.domain.model.ReadingWidthOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.folioDataStore: DataStore<Preferences> by preferencesDataStore(name = "folio_preferences")

class DataStoreSettingsRepository(private val context: Context) : SettingsRepository {

    private object Keys {
        val APP_THEME_MODE = stringPreferencesKey("app_theme_mode")
        val READING_THEME = stringPreferencesKey("reading_theme")
        val READING_FONT = stringPreferencesKey("reading_font")
        val READING_FONT_SIZE = floatPreferencesKey("reading_font_size")
        val READING_LINE_HEIGHT = stringPreferencesKey("reading_line_height")
        val READING_WIDTH = stringPreferencesKey("reading_width")
        val LIBRARY_SORT = stringPreferencesKey("library_sort")
        val LIBRARY_VIEW_MODE = stringPreferencesKey("library_view_mode")
        val LAST_READ_BOOK_ID = stringPreferencesKey("last_read_book_id")
        val LAST_READ_CHAPTER_ID = stringPreferencesKey("last_read_chapter_id")
        val LAST_EDITED_BOOK_ID = stringPreferencesKey("last_edited_book_id")
        val LAST_EDITED_CHAPTER_ID = stringPreferencesKey("last_edited_chapter_id")
        val AUTHOR_DISPLAY_NAME = stringPreferencesKey("author_display_name")
        val SAMPLE_SEEDED = booleanPreferencesKey("sample_seeded_v1")
    }

    override val preferencesFlow: Flow<AppPreferences> = context.folioDataStore.data.map { prefs ->
        AppPreferences(
            appThemeMode = prefs[Keys.APP_THEME_MODE]?.let {
                runCatching { AppThemeMode.valueOf(it) }.getOrNull()
            } ?: AppThemeMode.SYSTEM,
            readingPreferences = ReadingPreferences(
                readingTheme = prefs[Keys.READING_THEME]?.let {
                    runCatching { ReadingTheme.valueOf(it) }.getOrNull()
                } ?: ReadingTheme.LIGHT,
                fontFamily = prefs[Keys.READING_FONT]?.let {
                    runCatching { ReadingFontOption.valueOf(it) }.getOrNull()
                } ?: ReadingFontOption.NOTO_SERIF_BENGALI,
                fontSizeSp = (prefs[Keys.READING_FONT_SIZE] ?: 18f).coerceIn(13f, 28f),
                lineHeight = prefs[Keys.READING_LINE_HEIGHT]?.let {
                    runCatching { LineHeightOption.valueOf(it) }.getOrNull()
                } ?: LineHeightOption.NORMAL,
                readingWidth = prefs[Keys.READING_WIDTH]?.let {
                    runCatching { ReadingWidthOption.valueOf(it) }.getOrNull()
                } ?: ReadingWidthOption.COMFORTABLE,
            ),
            defaultLibrarySort = prefs[Keys.LIBRARY_SORT]?.let {
                runCatching { LibrarySortOption.valueOf(it) }.getOrNull()
            } ?: LibrarySortOption.RECENTLY_UPDATED,
            libraryViewMode = prefs[Keys.LIBRARY_VIEW_MODE]?.let {
                runCatching { LibraryViewMode.valueOf(it) }.getOrNull()
            } ?: LibraryViewMode.GRID,
            lastReadBookId = prefs[Keys.LAST_READ_BOOK_ID],
            lastReadChapterId = prefs[Keys.LAST_READ_CHAPTER_ID],
            lastEditedBookId = prefs[Keys.LAST_EDITED_BOOK_ID],
            lastEditedChapterId = prefs[Keys.LAST_EDITED_CHAPTER_ID],
            authorDisplayName = prefs[Keys.AUTHOR_DISPLAY_NAME] ?: "Me",
        )
    }

    override suspend fun setAppThemeMode(mode: AppThemeMode) {
        context.folioDataStore.edit { it[Keys.APP_THEME_MODE] = mode.name }
    }

    override suspend fun updateReadingPreferences(prefs: ReadingPreferences) {
        context.folioDataStore.edit { store ->
            store[Keys.READING_THEME] = prefs.readingTheme.name
            store[Keys.READING_FONT] = prefs.fontFamily.name
            store[Keys.READING_FONT_SIZE] = prefs.fontSizeSp.coerceIn(13f, 28f)
            store[Keys.READING_LINE_HEIGHT] = prefs.lineHeight.name
            store[Keys.READING_WIDTH] = prefs.readingWidth.name
        }
    }

    override suspend fun setDefaultLibrarySort(sort: LibrarySortOption) {
        context.folioDataStore.edit { it[Keys.LIBRARY_SORT] = sort.name }
    }

    override suspend fun setLibraryViewMode(mode: LibraryViewMode) {
        context.folioDataStore.edit { it[Keys.LIBRARY_VIEW_MODE] = mode.name }
    }

    override suspend fun setLastRead(bookId: String, chapterId: String) {
        context.folioDataStore.edit {
            it[Keys.LAST_READ_BOOK_ID] = bookId
            it[Keys.LAST_READ_CHAPTER_ID] = chapterId
        }
    }

    override suspend fun setLastEdited(bookId: String, chapterId: String) {
        context.folioDataStore.edit {
            it[Keys.LAST_EDITED_BOOK_ID] = bookId
            it[Keys.LAST_EDITED_CHAPTER_ID] = chapterId
        }
    }

    override suspend fun setAuthorDisplayName(name: String) {
        context.folioDataStore.edit { it[Keys.AUTHOR_DISPLAY_NAME] = name.ifBlank { "Me" } }
    }

    override suspend fun isSampleSeeded(): Boolean {
        return context.folioDataStore.data.first()[Keys.SAMPLE_SEEDED] ?: false
    }

    override suspend fun setSampleSeeded(seeded: Boolean) {
        context.folioDataStore.edit { it[Keys.SAMPLE_SEEDED] = seeded }
    }
}
