package com.ashadujjaman.akhor.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ashadujjaman.akhor.data.repository.SettingsRepository
import com.ashadujjaman.akhor.domain.model.AppPreferences
import com.ashadujjaman.akhor.domain.model.AppThemeMode
import com.ashadujjaman.akhor.domain.model.AuthUser
import com.ashadujjaman.akhor.domain.model.LibrarySortOption
import com.ashadujjaman.akhor.domain.model.LibraryViewMode
import com.ashadujjaman.akhor.domain.model.LineHeightOption
import com.ashadujjaman.akhor.domain.model.ReadingFontOption
import com.ashadujjaman.akhor.domain.model.ReadingPreferences
import com.ashadujjaman.akhor.domain.model.ReadingTheme
import com.ashadujjaman.akhor.domain.model.ReadingWidthOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom

private val Context.folioDataStore: DataStore<Preferences> by preferencesDataStore(name = "folio_preferences")

class DataStoreSettingsRepository(private val context: Context) : SettingsRepository {

    private object Keys {
        val APP_THEME_MODE = stringPreferencesKey("app_theme_mode")
        val READING_THEME = stringPreferencesKey("reading_theme")
        val READING_FONT = stringPreferencesKey("reading_font")
        val READING_FONT_SIZE = floatPreferencesKey("reading_font_size")
        val READING_LINE_HEIGHT = stringPreferencesKey("reading_line_height")
        val READING_LINE_SPACING_SP = floatPreferencesKey("reading_line_spacing_sp")
        val READING_WIDTH = stringPreferencesKey("reading_width")
        val LIBRARY_SORT = stringPreferencesKey("library_sort")
        val LIBRARY_VIEW_MODE = stringPreferencesKey("library_view_mode")
        val LAST_READ_BOOK_ID = stringPreferencesKey("last_read_book_id")
        val LAST_READ_CHAPTER_ID = stringPreferencesKey("last_read_chapter_id")
        val LAST_EDITED_BOOK_ID = stringPreferencesKey("last_edited_book_id")
        val LAST_EDITED_CHAPTER_ID = stringPreferencesKey("last_edited_chapter_id")
        val AUTHOR_DISPLAY_NAME = stringPreferencesKey("author_display_name")
        val AUTH_PROMPT_COMPLETED = booleanPreferencesKey("auth_prompt_completed")
        val AUTH_IS_SIGNED_IN = booleanPreferencesKey("auth_is_signed_in")
        val AUTH_UID = stringPreferencesKey("auth_uid")
        val AUTH_DISPLAY_NAME = stringPreferencesKey("auth_display_name")
        val AUTH_EMAIL = stringPreferencesKey("auth_email")
        val AUTH_PHOTO_URL = stringPreferencesKey("auth_photo_url")
        val LOCK_ENABLED = booleanPreferencesKey("lock_mode_enabled")
        val LOCK_PIN_HASH = stringPreferencesKey("lock_pin_hash")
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
                lineHeight = run {
                    val lh = prefs[Keys.READING_LINE_HEIGHT]?.let {
                        runCatching { LineHeightOption.valueOf(it) }.getOrNull()
                    } ?: LineHeightOption.NORMAL
                    val savedSp = prefs[Keys.READING_LINE_SPACING_SP]
                    if (savedSp != null) LineHeightOption.fromSpacingSp(savedSp) else lh
                },
                lineSpacingSp = run {
                    val lh = prefs[Keys.READING_LINE_HEIGHT]?.let {
                        runCatching { LineHeightOption.valueOf(it) }.getOrNull()
                    } ?: LineHeightOption.NORMAL
                    (prefs[Keys.READING_LINE_SPACING_SP] ?: lh.defaultSp).coerceIn(18f, 36f)
                },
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
            hasCompletedAuthPrompt = prefs[Keys.AUTH_PROMPT_COMPLETED] ?: false,
            authUser = AuthUser(
                uid = prefs[Keys.AUTH_UID] ?: "local_user",
                displayName = prefs[Keys.AUTH_DISPLAY_NAME],
                email = prefs[Keys.AUTH_EMAIL],
                photoUrl = prefs[Keys.AUTH_PHOTO_URL],
                isSignedIn = prefs[Keys.AUTH_IS_SIGNED_IN] ?: false,
            ),
            isLockEnabled = prefs[Keys.LOCK_ENABLED] ?: false,
            hasLockPin = !prefs[Keys.LOCK_PIN_HASH].isNullOrBlank(),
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
            store[Keys.READING_LINE_HEIGHT] = LineHeightOption.fromSpacingSp(prefs.lineSpacingSp).name
            store[Keys.READING_LINE_SPACING_SP] = prefs.lineSpacingSp.coerceIn(18f, 36f)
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

    override suspend fun setAuthUser(user: AuthUser) {
        context.folioDataStore.edit { store ->
            store[Keys.AUTH_IS_SIGNED_IN] = user.isSignedIn
            store[Keys.AUTH_UID] = user.uid
            if (user.displayName != null) store[Keys.AUTH_DISPLAY_NAME] = user.displayName else store.remove(Keys.AUTH_DISPLAY_NAME)
            if (user.email != null) store[Keys.AUTH_EMAIL] = user.email else store.remove(Keys.AUTH_EMAIL)
            if (user.photoUrl != null) store[Keys.AUTH_PHOTO_URL] = user.photoUrl else store.remove(Keys.AUTH_PHOTO_URL)
            if (user.isSignedIn) {
                store[Keys.AUTH_PROMPT_COMPLETED] = true
            }
        }
    }

    override suspend fun setAuthPromptCompleted(completed: Boolean) {
        context.folioDataStore.edit { it[Keys.AUTH_PROMPT_COMPLETED] = completed }
    }

    override suspend fun enableLockWithPin(pin: String) {
        val hashed = PinHashUtils.hashPin(pin)
        context.folioDataStore.edit { store ->
            store[Keys.LOCK_PIN_HASH] = hashed
            store[Keys.LOCK_ENABLED] = true
        }
    }

    override suspend fun verifyLockPin(pin: String): Boolean {
        val stored = context.folioDataStore.data.first()[Keys.LOCK_PIN_HASH] ?: return false
        return PinHashUtils.verifyPin(pin, stored)
    }

    override suspend fun disableLockWithPin(pin: String): Boolean {
        val stored = context.folioDataStore.data.first()[Keys.LOCK_PIN_HASH] ?: return false
        if (!PinHashUtils.verifyPin(pin, stored)) return false
        context.folioDataStore.edit { store ->
            store[Keys.LOCK_ENABLED] = false
            store.remove(Keys.LOCK_PIN_HASH)
        }
        return true
    }

    override suspend fun changeLockPin(currentPin: String, newPin: String): Boolean {
        val stored = context.folioDataStore.data.first()[Keys.LOCK_PIN_HASH] ?: return false
        if (!PinHashUtils.verifyPin(currentPin, stored)) return false
        val newHashed = PinHashUtils.hashPin(newPin)
        context.folioDataStore.edit { store ->
            store[Keys.LOCK_PIN_HASH] = newHashed
        }
        return true
    }

    override suspend fun isSampleSeeded(): Boolean {
        return context.folioDataStore.data.first()[Keys.SAMPLE_SEEDED] ?: false
    }

    override suspend fun setSampleSeeded(seeded: Boolean) {
        context.folioDataStore.edit { it[Keys.SAMPLE_SEEDED] = seeded }
    }
}

internal object PinHashUtils {
    private val random = SecureRandom()

    fun hashPin(pin: String): String {
        val salt = ByteArray(16).also { random.nextBytes(it) }
        val digest = sha256(salt, pin)
        return "${salt.toHex()}:${digest.toHex()}"
    }

    fun verifyPin(pin: String, stored: String): Boolean {
        val parts = stored.split(':')
        if (parts.size != 2) return false
        val salt = parts[0].hexToBytes() ?: return false
        val expected = parts[1].hexToBytes() ?: return false
        val actual = sha256(salt, pin)
        return MessageDigest.isEqual(expected, actual)
    }

    private fun sha256(salt: ByteArray, pin: String): ByteArray {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt)
        return md.digest(pin.toByteArray(Charsets.UTF_8))
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.hexToBytes(): ByteArray? {
        if (length % 2 != 0) return null
        return runCatching {
            ByteArray(length / 2) { i ->
                substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
        }.getOrNull()
    }
}
