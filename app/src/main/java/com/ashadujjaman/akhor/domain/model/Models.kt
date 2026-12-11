package com.ashadujjaman.akhor.domain.model

import com.squareup.moshi.JsonClass

enum class BookType(val label: String, val isChapterBased: Boolean) {
    NOVEL("Novel", true),
    SHORT_STORY("Short Story", false),
    STORY_COLLECTION("Collection of Stories", true),
    POETRY("Poetry", true),
    PERSONAL_JOURNAL("Personal Journal", false),
    DIARY("Diary", false),
    CUSTOM("Custom", true);
}

enum class BookGenre(val label: String) {
    ROMANCE("Romance"),
    THRILLER("Thriller"),
    MYSTERY("Mystery"),
    FANTASY("Fantasy"),
    HORROR("Horror"),
    SCI_FI("Science Fiction"),
    DRAMA("Drama"),
    HISTORICAL_FICTION("Historical Fiction"),
    ADVENTURE("Adventure"),
    LITERARY_FICTION("Literary Fiction"),
    BIOGRAPHY("Biography"),
    PERSONAL("Personal"),
    OTHER("Other");
}

enum class BookStatus(val label: String) {
    DRAFT("Draft"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    ARCHIVED("Archived");
}

enum class CoverTemplate(val label: String) {
    CLASSIC_SPINE("Classic Spine"),
    EDITORIAL_FRAME("Editorial Frame"),
    BOTANICAL_PRINT("Botanical Art"),
    MINIMAL_TYPE("Minimal Type"),
    DUOTONE_ARCH("Duotone Arch"),
    CLASSIC_ARCH("Classic Arch"),
    CUSTOM_IMAGE("Custom Photo");
}

enum class AppThemeMode(val label: String) {
    SYSTEM("System Default"),
    LIGHT("Light Mode"),
    DARK("Dark Mode");
}

enum class ReadingTheme(val label: String) {
    LIGHT("Paper Light"),
    SEPIA("Warm Sepia"),
    DARK("Night Ink");
}

enum class ReadingFontOption(val label: String, val sampleText: String, val fontKey: String) {
    NOTO_SERIF_BENGALI("Noto Serif Bengali", "বাংলা সাহিত্য • Serif", "NOTO_SERIF_BENGALI"),
    NOTO_SANS_BENGALI("Noto Sans Bengali", "আধুনিক বাংলা • Sans", "NOTO_SANS_BENGALI"),
    HIND_SILIGURI("Hind Siliguri", "মসৃণ পাঠ্য • Siliguri", "HIND_SILIGURI"),
    LORA_SERIF("Literary Serif", "Classic Editorial Serif", "LORA_SERIF"),
    PLUS_JAKARTA_SANS("Clean Sans", "Modern Clean Sans", "PLUS_JAKARTA_SANS"),
    SYSTEM("System Font", "Device Default Font", "SYSTEM");
}

enum class LineHeightOption(val label: String, val multiplier: Float, val defaultSp: Float) {
    COMPACT("Compact (21 sp)", 1.24f, 21f),
    NORMAL("Normal (24 sp)", 1.38f, 24f),
    RELAXED("Relaxed (28 sp)", 1.60f, 28f);

    companion object {
        fun fromSpacingSp(sp: Float): LineHeightOption = when {
            sp <= 22.5f -> COMPACT
            sp <= 26.5f -> NORMAL
            else -> RELAXED
        }
    }
}

enum class ReadingWidthOption(val label: String, val horizontalPaddingDp: Int) {
    NARROW("Narrow", 34),
    COMFORTABLE("Comfortable", 22),
    WIDE("Wide", 12);
}

enum class LibrarySortOption(val label: String) {
    RECENTLY_UPDATED("Recently Updated"),
    RECENTLY_CREATED("Recently Created"),
    TITLE("Title"),
    WORD_COUNT("Word Count");
}

enum class LibraryFilterOption(val label: String) {
    ALL("All Books"),
    NOVELS("Novels"),
    SHORT_STORIES("Short Stories"),
    JOURNALS("Journals"),
    DRAFTS("Drafts"),
    COMPLETED("Completed"),
    ARCHIVED("Archived");
}

enum class LibraryViewMode(val label: String) {
    GRID("Grid View"),
    LIST("List View");
}

enum class WritingEntryType(val label: String) {
    PARAGRAPH("Paragraph"),
    JOURNAL("Journal Note"),
    POEM("Poem Snippet"),
    SCENE("Scene Idea");
}

@JsonClass(generateAdapter = true)
data class UserProfile(
    val id: String = "local_user",
    val name: String = "Me",
    val email: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

enum class SyncStatus {
    SYNCED,
    PENDING_UPSERT,
    PENDING_DELETE,
}

@JsonClass(generateAdapter = true)
data class Book(
    val id: String,
    val userId: String = "local_user",
    val title: String,
    val subtitle: String = "",
    val description: String = "",
    val genre: BookGenre = BookGenre.LITERARY_FICTION,
    val bookType: BookType = BookType.NOVEL,
    val coverTemplate: CoverTemplate = CoverTemplate.CLASSIC_SPINE,
    val coverColorHex: String = "#596B58",
    val coverImageUri: String? = null,
    val authorName: String = "Me",
    val status: BookStatus = BookStatus.DRAFT,
    val lastReadChapterId: String? = null,
    val lastReadProgress: Float = 0f,
    val lastEditedChapterId: String? = null,
    val isLocked: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus.PENDING_UPSERT,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val lastSyncedAt: Long = 0L,
    val version: Long = 1L,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@JsonClass(generateAdapter = true)
data class Chapter(
    val id: String,
    val bookId: String,
    val title: String,
    val chapterNumber: Int,
    val blocks: List<RichBlock> = listOf(RichBlock.emptyParagraph()),
    val wordCount: Int = 0,
    val characterCount: Int = 0,
    val isRead: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus.PENDING_UPSERT,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val lastSyncedAt: Long = 0L,
    val version: Long = 1L,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@JsonClass(generateAdapter = true)
data class WritingEntry(
    val id: String,
    val userId: String = "local_user",
    val title: String,
    val blocks: List<RichBlock> = listOf(RichBlock.emptyParagraph()),
    val entryType: WritingEntryType = WritingEntryType.PARAGRAPH,
    val sortOrder: Int = 0,
    val wordCount: Int = 0,
    val syncStatus: SyncStatus = SyncStatus.PENDING_UPSERT,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val lastSyncedAt: Long = 0L,
    val version: Long = 1L,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@JsonClass(generateAdapter = true)
data class ImageAsset(
    val id: String,
    val userId: String = "local_user",
    val bookId: String? = null,
    val chapterId: String? = null,
    val localUri: String,
    val fileName: String,
    val mimeType: String = "image/jpeg",
    val fileSizeBytes: Long = 0L,
    val remoteUrl: String? = null,
    val storageKey: String? = null,
    val syncStatus: SyncStatus = SyncStatus.PENDING_UPSERT,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val lastSyncedAt: Long = 0L,
    val version: Long = 1L,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
)

@JsonClass(generateAdapter = true)
data class Bookmark(
    val id: String,
    val userId: String = "local_user",
    val bookId: String,
    val chapterId: String,
    val bookTitle: String,
    val chapterTitle: String,
    val positionPercent: Float = 0f,
    val excerpt: String = "",
    val note: String = "",
    val syncStatus: SyncStatus = SyncStatus.PENDING_UPSERT,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val lastSyncedAt: Long = 0L,
    val version: Long = 1L,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
)

data class ReadingPreferences(
    val userId: String = "local_user",
    val readingTheme: ReadingTheme = ReadingTheme.LIGHT,
    val fontFamily: ReadingFontOption = ReadingFontOption.NOTO_SERIF_BENGALI,
    val fontSizeSp: Float = 18f,
    val lineHeight: LineHeightOption = LineHeightOption.NORMAL,
    val lineSpacingSp: Float = 24f,
    val readingWidth: ReadingWidthOption = ReadingWidthOption.COMFORTABLE,
    val updatedAt: Long = System.currentTimeMillis(),
)

data class AuthUser(
    val uid: String = "local_user",
    val displayName: String? = null,
    val email: String? = null,
    val photoUrl: String? = null,
    val isSignedIn: Boolean = false,
) {
    val effectiveName: String
        get() = displayName?.takeIf { it.isNotBlank() }
            ?: email?.substringBefore('@')?.takeIf { it.isNotBlank() }
            ?: "Guest Writer"
}

data class AppPreferences(
    val appThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val readingPreferences: ReadingPreferences = ReadingPreferences(),
    val defaultLibrarySort: LibrarySortOption = LibrarySortOption.RECENTLY_UPDATED,
    val libraryViewMode: LibraryViewMode = LibraryViewMode.GRID,
    val lastReadBookId: String? = null,
    val lastReadChapterId: String? = null,
    val lastEditedBookId: String? = null,
    val lastEditedChapterId: String? = null,
    val authorDisplayName: String = "Me",
    val hasCompletedAuthPrompt: Boolean = false,
    val authUser: AuthUser = AuthUser(),
    val isLockEnabled: Boolean = false,
    val hasLockPin: Boolean = false,
)

data class BookWithStats(
    val book: Book,
    val chapterCount: Int,
    val wordCount: Int,
    val chapters: List<Chapter> = emptyList(),
)

data class WritingStats(
    val totalBooks: Int = 0,
    val totalChapters: Int = 0,
    val totalWords: Int = 0,
    val totalEntries: Int = 0,
    val recentlyEditedBook: Book? = null,
)

data class StorageUsageStats(
    val databaseSizeBytes: Long = 0L,
    val imageStorageBytes: Long = 0L,
    val totalImagesCount: Int = 0,
    val totalBooksCount: Int = 0,
)

enum class SearchResultType(val label: String) {
    BOOK("Book"),
    CHAPTER("Chapter"),
    ENTRY("Writing Entry"),
    BOOKMARK("Bookmark Note");
}

data class SearchResult(
    val id: String,
    val type: SearchResultType,
    val bookId: String? = null,
    val chapterId: String? = null,
    val entryId: String? = null,
    val bookTitle: String,
    val chapterTitle: String = "",
    val snippet: String,
    val query: String,
)
