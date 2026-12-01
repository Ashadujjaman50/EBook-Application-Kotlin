package com.example.domain.model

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

enum class LineHeightOption(val label: String, val multiplier: Float) {
    COMPACT("Compact", 1.38f),
    NORMAL("Normal", 1.62f),
    RELAXED("Relaxed", 1.9f);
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
    val coverColorHex: String = "#5C4778",
    val coverImageUri: String? = null,
    val authorName: String = "Me",
    val status: BookStatus = BookStatus.DRAFT,
    val lastReadChapterId: String? = null,
    val lastReadProgress: Float = 0f,
    val lastEditedChapterId: String? = null,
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
    val createdAt: Long = System.currentTimeMillis(),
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
    val createdAt: Long = System.currentTimeMillis(),
)

data class ReadingPreferences(
    val userId: String = "local_user",
    val readingTheme: ReadingTheme = ReadingTheme.LIGHT,
    val fontFamily: ReadingFontOption = ReadingFontOption.NOTO_SERIF_BENGALI,
    val fontSizeSp: Float = 18f,
    val lineHeight: LineHeightOption = LineHeightOption.NORMAL,
    val readingWidth: ReadingWidthOption = ReadingWidthOption.COMFORTABLE,
    val updatedAt: Long = System.currentTimeMillis(),
)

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
