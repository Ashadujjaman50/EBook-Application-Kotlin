package com.ashadujjaman.akhor.data.local

import com.ashadujjaman.akhor.data.repository.BookRepository
import com.ashadujjaman.akhor.data.repository.BookmarkRepository
import com.ashadujjaman.akhor.data.repository.ChapterRepository
import com.ashadujjaman.akhor.data.repository.SettingsRepository
import com.ashadujjaman.akhor.data.repository.WritingEntryRepository
import com.ashadujjaman.akhor.domain.model.BlockAlignment
import com.ashadujjaman.akhor.domain.model.BlockType
import com.ashadujjaman.akhor.domain.model.Book
import com.ashadujjaman.akhor.domain.model.BookGenre
import com.ashadujjaman.akhor.domain.model.BookStatus
import com.ashadujjaman.akhor.domain.model.BookType
import com.ashadujjaman.akhor.domain.model.Bookmark
import com.ashadujjaman.akhor.domain.model.Chapter
import com.ashadujjaman.akhor.domain.model.CoverTemplate
import com.ashadujjaman.akhor.domain.model.ImageSize
import com.ashadujjaman.akhor.domain.model.RichBlock
import com.ashadujjaman.akhor.domain.model.RichContentUtils
import com.ashadujjaman.akhor.domain.model.TextSpanStyle
import com.ashadujjaman.akhor.domain.model.WritingEntry
import com.ashadujjaman.akhor.domain.model.WritingEntryType
import java.util.UUID

/**
 * Seeds realistic Bengali & English literary sample books, chapters with inline images,
 * standalone writing entries, and bookmarks on first launch. Completely removable by user.
 */
class SampleLibrarySeeder(
    private val bookRepository: BookRepository,
    private val chapterRepository: ChapterRepository,
    private val writingEntryRepository: WritingEntryRepository,
    private val bookmarkRepository: BookmarkRepository,
    private val settingsRepository: SettingsRepository,
) {

    suspend fun seedIfFirstLaunch() {
        if (!settingsRepository.isSampleSeeded()) {
            seedSampleLibrary()
            settingsRepository.setSampleSeeded(true)
        }
    }

    suspend fun seedSampleLibrary() {
        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L

        // --- Book 1: নীল আকাশের নিচে (Novel, Romance, In Progress) ---
        val book1Id = UUID.randomUUID().toString()
        val ch1Id = UUID.randomUUID().toString()
        val ch2Id = UUID.randomUUID().toString()
        val ch3Id = UUID.randomUUID().toString()

        val book1 = Book(
            id = book1Id,
            title = "নীল আকাশের নিচে",
            subtitle = "একটি বর্ষার উপন্যাস",
            description = "ঢাকার এক নির্জন বর্ষাসন্ধ্যায় শুরু হওয়া দুটি মানুষের নীরব চিঠি, পুরোনো বইয়ের দোকান আর না বলা অনুভূতির গল্প।",
            genre = BookGenre.ROMANCE,
            bookType = BookType.NOVEL,
            coverTemplate = CoverTemplate.BOTANICAL_PRINT,
            coverColorHex = "#596B58",
            coverImageUri = LocalMediaManager.DRAWABLE_COVER_BOTANICAL,
            authorName = "Me",
            status = BookStatus.IN_PROGRESS,
            lastReadChapterId = ch3Id,
            lastReadProgress = 0.64f,
            lastEditedChapterId = ch3Id,
            createdAt = now - 14 * dayMs,
            updatedAt = now - 2 * 3_600_000L,
        )

        val ch1Blocks = listOf(
            RichBlock(
                type = BlockType.HEADING_2,
                text = "বইয়ের দোকানের সেই বিকেল",
                alignment = BlockAlignment.LEFT,
            ),
            RichBlock(
                type = BlockType.PARAGRAPH,
                text = "আকাশে তখন আষাঢ়ের মেঘ জমেছে। নীলক্ষেতের পুরোনো গলিটাতে বৃষ্টির আগে একটা অদ্ভুত সোঁদা গন্ধ ভেসে আসে। অনিন্দ্য তখন একটা জীর্ণ কবিতার বইয়ের পাতা ওল্টাচ্ছিল, হঠাৎ তার চোখে পড়ল পাতার কোণে নীল কালিতে লেখা ছোট্ট একটা চিরকুট।",
                spans = listOf(
                    TextSpanStyle(start = 0, end = 29, italic = true),
                    TextSpanStyle(start = 186, end = 217, bold = true),
                ),
            ),
            RichBlock(
                type = BlockType.BLOCKQUOTE,
                text = "“কিছু মানুষ জীবনে আসে ঠিক বিকেলের আলোর মতো—খুব কম সময়ের জন্য, অথচ সারা সন্ধ্যা তার রেশ থেকে যায়।”",
            ),
            RichBlock(
                type = BlockType.PARAGRAPH,
                text = "চিরকুটটা ভাঁজ করে রাখতে গিয়েই সে দেখল দোকানের দরজায় ছাতা বন্ধ করে দাঁড়িয়ে আছে একটা মেয়ে। হাতে একগুচ্ছ কদম ফুল আর চোখে অদ্ভুত এক শান্ত বিস্ময়। সেই মুহূর্তেই যেন শহরের সমস্ত কোলাহল থেমে গেল।",
            ),
        )

        val ch2Blocks = listOf(
            RichBlock(
                type = BlockType.HEADING_2,
                text = "নীরব কথোপকথন",
                alignment = BlockAlignment.LEFT,
            ),
            RichBlock(
                type = BlockType.PARAGRAPH,
                text = "তৃতীয় বার দেখা হলো বিশ্ববিদ্যালয়ের লাইব্রেরির দক্ষিণ বারান্দায়। বাইরে তখন টিপটিপ বৃষ্টি পড়ছে। মীরা জানালার গ্রিল ধরে তাকিয়ে ছিল কৃষ্ণচূড়া গাছটার দিকে।",
            ),
            RichBlock(
                type = BlockType.PARAGRAPH,
                text = "অনিন্দ্য পাশে এসে বলল, “তোমার বইয়ের ভেতরের সেই চিরকুটটা আমি এখনো রেখে দিয়েছি।” মীরা মৃদু হেসে বলল, “জানতাম, যে মানুষ পুরোনো বইয়ের গন্ধ ভালোবাসে, সে কখনো একটা লেখা ফেলে দিতে পারে না।”",
                spans = listOf(
                    TextSpanStyle(start = 24, end = 83, italic = true),
                ),
            ),
            RichBlock.dividerBlock(),
            RichBlock(
                type = BlockType.PARAGRAPH,
                text = "সেদিন বিকেলে তারা দুজন অনেকক্ষণ কোনো কথা বলেনি। শুধু বৃষ্টির শব্দ শুনেছে, আর ভেবেছে—কিছু অনুভূতির বোধহয় সত্যিই কোনো নাম দিতে হয় না।",
            ),
        )

        val ch3Blocks = listOf(
            RichBlock(
                type = BlockType.HEADING_2,
                text = "শেষ বিকেলের বৃষ্টি",
                alignment = BlockAlignment.LEFT,
            ),
            RichBlock(
                type = BlockType.PARAGRAPH,
                text = "বৃষ্টির শব্দে তার ঘুম ভেঙে গেল। জানালার পাশে দাঁড়িয়ে সে দূরের আকাশের দিকে তাকাল।",
                spans = listOf(
                    TextSpanStyle(start = 0, end = 31, bold = true),
                ),
            ),
            RichBlock.imageBlock(
                uri = LocalMediaManager.DRAWABLE_RAINY_WINDOW,
                caption = "বৃষ্টির বিকেলে কাঠের জানালার ওপারে মেঘলা আকাশ",
                size = ImageSize.FULL,
                alignment = BlockAlignment.CENTER,
            ),
            RichBlock(
                type = BlockType.PARAGRAPH,
                text = "হঠাৎ দরজায় একটি শব্দ হলো। সে ধীরে ধীরে দরজার দিকে এগিয়ে গেল। ঘরের ভেতর তখন সন্ধ্যার মৃদু হলুদ আলো, আর বাইরে অবিশ্রান্ত বৃষ্টির সুর।",
            ),
            RichBlock(
                type = BlockType.BLOCKQUOTE,
                text = "“তুমি কি এখনো বৃষ্টি এলে জানালা খুলে বসে থাকো?” — দরজার ওপারে চেনা সেই কণ্ঠস্বর।",
            ),
            RichBlock(
                type = BlockType.PARAGRAPH,
                text = "অনিন্দ্য দরজা খুলতেই শীতল বাতাসের ঝাপটা এসে লাগল চোখেমুখে। টেবিলের ওপর খোলা ডায়েরিটার পাতা উড়তে শুরু করল, যেন নতুন একটি অধ্যায়ের সূচনা হওয়ার অপেক্ষায়।",
            ),
        )

        // --- Book 2: কিছু না বলা কথা (Collection of Stories, Literary Fiction, Draft) ---
        val book2Id = UUID.randomUUID().toString()
        val book2Ch1Id = UUID.randomUUID().toString()
        val book2Ch2Id = UUID.randomUUID().toString()

        val book2 = Book(
            id = book2Id,
            title = "কিছু না বলা কথা",
            subtitle = "ছোটগল্প সংকলন",
            description = "শহরের ব্যস্ত জীবনের আড়ালে লুকিয়ে থাকা ছোট ছোট স্মৃতি, অপেক্ষা আর ফিরে তাকানোর গল্পগুলো।",
            genre = BookGenre.LITERARY_FICTION,
            bookType = BookType.STORY_COLLECTION,
            coverTemplate = CoverTemplate.EDITORIAL_FRAME,
            coverColorHex = "#3F5443",
            authorName = "Me",
            status = BookStatus.DRAFT,
            lastEditedChapterId = book2Ch1Id,
            createdAt = now - 9 * dayMs,
            updatedAt = now - 1 * dayMs,
        )

        val book2Ch1Blocks = listOf(
            RichBlock(
                type = BlockType.HEADING_2,
                text = "বারান্দার এক কাপ চা",
            ),
            RichBlock(
                type = BlockType.PARAGRAPH,
                text = "সন্ধ্যার ঠিক আগে যখন সূর্যটা লালচে হয়ে দিগন্তে নামতে থাকে, তখন আমাদের পুরোনো বারান্দায় বসলে মনে হয় সময়টা থমকে গেছে। মাটির কাপে ধোঁয়া ওঠা চা আর সামনে খোলা একটা সাদা খাতা—এর চেয়ে শান্ত কিছু পৃথিবীতে কমই আছে।",
            ),
            RichBlock.imageBlock(
                uri = LocalMediaManager.DRAWABLE_EVENING_TEA,
                caption = "গোধূলির আলোয় বারান্দায় চা এবং লেখার খাতা",
                size = ImageSize.MEDIUM,
                alignment = BlockAlignment.CENTER,
            ),
            RichBlock(
                type = BlockType.PARAGRAPH,
                text = "আমরা প্রতিদিন কত কথাই না জমিয়ে রাখি বুকের ভেতর। কেউ শোনার থাকে না বলেই হয়তো কাগজ-কলম আমাদের সবচেয়ে বিশ্বস্ত বন্ধু হয়ে ওঠে।",
                spans = listOf(
                    TextSpanStyle(start = 76, end = 128, italic = true),
                ),
            ),
        )

        val book2Ch2Blocks = listOf(
            RichBlock(
                type = BlockType.HEADING_2,
                text = "ডাকবাক্সে না ফেলা চিঠি",
            ),
            RichBlock(
                type = BlockType.PARAGRAPH,
                text = "চিঠিটা লেখা শেষ হয়েছিল রাত দুটোয়। খামের ওপর ঠিকানাটাও বসানো হয়েছিল যত্ন করে। তবু পরদিন সকালে পোস্ট অফিসের সামনে দাঁড়িয়ে মনে হলো—কিছু চিঠি প্রাপকের কাছে না পৌঁছানোই ভালো, ওগুলো স্মৃতির আলমারিতেই বেশি নিরাপদ।",
            ),
        )

        // --- Book 3: আমার ডায়েরি (Personal Journal, Personal, In Progress) ---
        val book3Id = UUID.randomUUID().toString()
        val book3Ch1Id = UUID.randomUUID().toString()

        val book3 = Book(
            id = book3Id,
            title = "আমার ডায়েরি",
            subtitle = "ব্যক্তিগত ভাবনা ও দিনলিপি",
            description = "প্রতিদিনের ছোট ছোট উপলব্ধি, বই পড়ার নোট আর নিজের সাথে একান্ত আলাপচারিতা।",
            genre = BookGenre.PERSONAL,
            bookType = BookType.PERSONAL_JOURNAL,
            coverTemplate = CoverTemplate.CLASSIC_SPINE,
            coverColorHex = "#8B6F52",
            authorName = "Me",
            status = BookStatus.IN_PROGRESS,
            lastEditedChapterId = book3Ch1Id,
            createdAt = now - 5 * dayMs,
            updatedAt = now - 5 * 3_600_000L,
        )

        val book3Ch1Blocks = listOf(
            RichBlock(
                type = BlockType.HEADING_3,
                text = "হেমন্তের এক শান্ত রাত",
            ),
            RichBlock(
                type = BlockType.PARAGRAPH,
                text = "আজ সারাদিন কোনো তাড়াহুড়ো ছিল না। সকালে জানালার পর্দা সরাতেই মিষ্টি রোদ এসে পড়ল ডেস্কে। ভাবছিলাম, লেখালেখি মানেই বড় কোনো উপন্যাস হতে হবে এমন নয়—কখনো কখনো নিজের দিনটাকে সৎভাবে লিখে রাখাটাই সবচেয়ে বড় সাহিত্য।",
            ),
            RichBlock(
                type = BlockType.BULLET_LIST,
                text = "প্রতিদিন অন্তত ১৫ মিনিট কোনো বাধা ছাড়া লেখা",
            ),
            RichBlock(
                type = BlockType.BULLET_LIST,
                text = "সন্ধ্যায় ফোনের স্ক্রিন থেকে দূরে থেকে একটি অধ্যায় পড়া",
            ),
            RichBlock(
                type = BlockType.BULLET_LIST,
                text = "ছোট ছোট মুহূর্তের ছবি ডায়েরির পাতায় ধরে রাখা",
            ),
        )

        // Persist Books
        bookRepository.upsertBook(book1)
        bookRepository.upsertBook(book2)
        bookRepository.upsertBook(book3)

        // Persist Chapters
        listOf(
            Chapter(
                id = ch1Id,
                bookId = book1Id,
                title = "প্রথম দেখা",
                chapterNumber = 1,
                blocks = ch1Blocks,
                wordCount = RichContentUtils.countWords(ch1Blocks),
                characterCount = RichContentUtils.countCharacters(ch1Blocks),
                isRead = true,
                createdAt = now - 14 * dayMs,
                updatedAt = now - 10 * dayMs,
            ),
            Chapter(
                id = ch2Id,
                bookId = book1Id,
                title = "অচেনা অনুভূতি",
                chapterNumber = 2,
                blocks = ch2Blocks,
                wordCount = RichContentUtils.countWords(ch2Blocks),
                characterCount = RichContentUtils.countCharacters(ch2Blocks),
                isRead = true,
                createdAt = now - 11 * dayMs,
                updatedAt = now - 6 * dayMs,
            ),
            Chapter(
                id = ch3Id,
                bookId = book1Id,
                title = "শেষ বিকেলের বৃষ্টি",
                chapterNumber = 3,
                blocks = ch3Blocks,
                wordCount = RichContentUtils.countWords(ch3Blocks),
                characterCount = RichContentUtils.countCharacters(ch3Blocks),
                isRead = false,
                createdAt = now - 4 * dayMs,
                updatedAt = now - 2 * 3_600_000L,
            ),
            Chapter(
                id = book2Ch1Id,
                bookId = book2Id,
                title = "বারান্দার এক কাপ চা",
                chapterNumber = 1,
                blocks = book2Ch1Blocks,
                wordCount = RichContentUtils.countWords(book2Ch1Blocks),
                characterCount = RichContentUtils.countCharacters(book2Ch1Blocks),
                isRead = false,
                createdAt = now - 9 * dayMs,
                updatedAt = now - 1 * dayMs,
            ),
            Chapter(
                id = book2Ch2Id,
                bookId = book2Id,
                title = "ডাকবাক্সে না ফেলা চিঠি",
                chapterNumber = 2,
                blocks = book2Ch2Blocks,
                wordCount = RichContentUtils.countWords(book2Ch2Blocks),
                characterCount = RichContentUtils.countCharacters(book2Ch2Blocks),
                isRead = false,
                createdAt = now - 7 * dayMs,
                updatedAt = now - 3 * dayMs,
            ),
            Chapter(
                id = book3Ch1Id,
                bookId = book3Id,
                title = "হেমন্তের এক শান্ত রাত",
                chapterNumber = 1,
                blocks = book3Ch1Blocks,
                wordCount = RichContentUtils.countWords(book3Ch1Blocks),
                characterCount = RichContentUtils.countCharacters(book3Ch1Blocks),
                isRead = false,
                createdAt = now - 5 * dayMs,
                updatedAt = now - 5 * 3_600_000L,
            ),
        ).forEach { chapterRepository.upsertChapter(it) }

        // Seed Mode C standalone Paragraph / Writing Entries
        val entry1Blocks = listOf(
            RichBlock(
                type = BlockType.PARAGRAPH,
                text = "রেলস্টেশনের শেষ ট্রেনটা চলে যাওয়ার পর প্ল্যাটফর্মে যে নিস্তব্ধতা নেমে আসে, সেখানে প্রতিটি পায়ের শব্দ যেন একেকটি পুরোনো গল্প বলে।",
            )
        )
        val entry2Blocks = listOf(
            RichBlock(
                type = BlockType.PARAGRAPH,
                text = "A quiet room, warm lamplight, and the soft scratch of a fountain pen across cream paper — sometimes that is all a story needs to begin.",
                spans = listOf(TextSpanStyle(start = 0, end = 66, italic = true)),
            )
        )
        writingEntryRepository.upsertEntry(
            WritingEntry(
                id = UUID.randomUUID().toString(),
                title = "রেলস্টেশনের নিস্তব্ধতা",
                blocks = entry1Blocks,
                entryType = WritingEntryType.SCENE,
                sortOrder = 0,
                wordCount = RichContentUtils.countWords(entry1Blocks),
                createdAt = now - 3 * dayMs,
                updatedAt = now - 3 * dayMs,
            )
        )
        writingEntryRepository.upsertEntry(
            WritingEntry(
                id = UUID.randomUUID().toString(),
                title = "Midnight Desk Note",
                blocks = entry2Blocks,
                entryType = WritingEntryType.PARAGRAPH,
                sortOrder = 1,
                wordCount = RichContentUtils.countWords(entry2Blocks),
                createdAt = now - 2 * dayMs,
                updatedAt = now - 2 * dayMs,
            )
        )

        // Seed a private sample Bookmark
        bookmarkRepository.upsertBookmark(
            Bookmark(
                id = UUID.randomUUID().toString(),
                bookId = book1Id,
                chapterId = ch3Id,
                bookTitle = book1.title,
                chapterTitle = "শেষ বিকেলের বৃষ্টি",
                positionPercent = 0.64f,
                excerpt = "বৃষ্টির শব্দে তার ঘুম ভেঙে গেল। জানালার পাশে দাঁড়িয়ে সে দূরের আকাশের দিকে তাকাল।",
                note = "Expand the doorway dialogue in the next revision.",
                createdAt = now - 2 * 3_600_000L,
            )
        )

        // Set initial Continue Reading / Continue Writing pointers
        settingsRepository.setLastRead(book1Id, ch3Id)
        settingsRepository.setLastEdited(book1Id, ch3Id)
    }
}
