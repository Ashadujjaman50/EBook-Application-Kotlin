package com.ashadujjaman.akhor.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.os.Looper
import androidx.compose.ui.text.TextRange
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.ashadujjaman.akhor.data.FolioContainer
import com.ashadujjaman.akhor.data.local.FolioDatabase
import com.ashadujjaman.akhor.domain.model.BlockType
import com.ashadujjaman.akhor.domain.model.Book
import com.ashadujjaman.akhor.domain.model.Chapter
import com.ashadujjaman.akhor.domain.model.RichBlock
import com.ashadujjaman.akhor.domain.model.TextSpanStyle
import com.ashadujjaman.akhor.ui.components.ImageCropPreset
import com.ashadujjaman.akhor.ui.components.ImageCustomizationSpec
import com.ashadujjaman.akhor.ui.components.ImageCustomizerUtils
import com.ashadujjaman.akhor.ui.components.ImageToneFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class EditorViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `EditorViewModel preserves inline spans across Enter split and supports undo redo`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val container = FolioContainer(context)
        val book = Book(id = "vm_book", title = "VM Test Book")
        val chapter = Chapter(
            id = "vm_ch",
            bookId = "vm_book",
            title = "Chapter 1",
            chapterNumber = 1,
            blocks = listOf(
                RichBlock(
                    id = "blk1",
                    type = BlockType.PARAGRAPH,
                    text = "Hello BoldWorld",
                    spans = listOf(TextSpanStyle(start = 6, end = 15, bold = true)),
                )
            ),
        )
        container.bookRepository.upsertBook(book)
        container.chapterRepository.upsertChapter(chapter)

        val vm = EditorViewModel(container)
        vm.loadChapter("vm_book", "vm_ch")
        val deadline = System.currentTimeMillis() + 3000L
        while (vm.uiState.value.isLoading && System.currentTimeMillis() < deadline) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(10)
        }
        shadowOf(Looper.getMainLooper()).idle()

        val initialNonce = vm.uiState.value.focusRequestNonce
        // Split right between "Bold" and "World" -> "Hello Bold\nWorld"
        vm.onBlockTextChange("blk1", "Hello Bold\nWorld", TextRange(11))
        val afterSplit = vm.uiState.value.blocks
        assertEquals(2, afterSplit.size)
        assertEquals(afterSplit[1].id, vm.uiState.value.activeBlockId)
        assertEquals(TextRange.Zero, vm.uiState.value.activeSelection)
        assertTrue(vm.uiState.value.focusRequestNonce > initialNonce)
        assertEquals("Hello Bold", afterSplit[0].text)
        assertEquals(1, afterSplit[0].spans.size)
        assertEquals(6, afterSplit[0].spans[0].start)
        assertEquals(10, afterSplit[0].spans[0].end)
        assertTrue(afterSplit[0].spans[0].bold)

        assertEquals("World", afterSplit[1].text)
        assertEquals(1, afterSplit[1].spans.size)
        assertEquals(0, afterSplit[1].spans[0].start)
        assertEquals(5, afterSplit[1].spans[0].end)
        assertTrue(afterSplit[1].spans[0].bold)

        // Undo restores single block
        vm.undo()
        assertEquals(1, vm.uiState.value.blocks.size)
        assertEquals("Hello BoldWorld", vm.uiState.value.blocks[0].text)

        // Redo restores split
        vm.redo()
        assertEquals(2, vm.uiState.value.blocks.size)

        // Append paragraph after image block
        vm.insertInlineImageAtCursor("drawable://img_rainy_window", "Rain")
        val countBefore = vm.uiState.value.blocks.size
        vm.appendParagraphAtEnd()
        assertEquals(countBefore + 1, vm.uiState.value.blocks.size)
    }

    @Test
    fun `ImageCustomizer and Upload Gallery persist across book deletion`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val container = FolioContainer(context)

        val src = Bitmap.createBitmap(120, 60, Bitmap.Config.ARGB_8888)
        val customized = ImageCustomizerUtils.renderCustomizedBitmap(
            source = src,
            spec = ImageCustomizationSpec(
                rotationDegrees = 90,
                cropPreset = ImageCropPreset.SQUARE_1_1,
                toneFilter = ImageToneFilter.SAGE_FILM,
            ),
        )
        assertEquals(customized.width, customized.height)

        val saved = container.imageRepository.saveGalleryBitmap(customized, "Studio Scene")
        assertNotNull(saved)
        val galleryList = container.imageRepository.observeGalleryImages().first()
        assertTrue(galleryList.any { it.id == saved!!.id && it.fileName == "Studio_Scene" })

        // Deleting books must not delete preloaded Upload Gallery images
        val book = Book(id = "del_b", title = "Temp", coverImageUri = saved!!.localUri)
        container.bookRepository.upsertBook(book)
        container.bookRepository.deleteBook("del_b")

        val path = android.net.Uri.parse(saved.localUri).path!!
        assertTrue(File(path).exists())
        assertTrue(container.imageRepository.observeGalleryImages().first().any { it.id == saved.id })
    }

    @Test
    fun `Seamless section supports cross-paragraph selection formatting and backspace merge`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val container = FolioContainer(context)
        val book = Book(id = "sec_b", title = "Section Book")
        val chapter = Chapter(
            id = "sec_ch",
            bookId = "sec_b",
            title = "Chapter 1",
            chapterNumber = 1,
            blocks = listOf(
                RichBlock(id = "sb1", type = BlockType.PARAGRAPH, text = "First para"),
                RichBlock(id = "sb2", type = BlockType.PARAGRAPH, text = "Second para"),
            ),
        )
        container.bookRepository.upsertBook(book)
        container.chapterRepository.upsertChapter(chapter)

        val vm = EditorViewModel(container)
        vm.loadChapter("sec_b", "sec_ch")
        val deadline = System.currentTimeMillis() + 3000L
        while (vm.uiState.value.isLoading && System.currentTimeMillis() < deadline) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(10)
        }
        shadowOf(Looper.getMainLooper()).idle()

        // Select from "para" in first block across newline through "Second" in second block
        // Joined string: "First para\nSecond para" -> indices 6..17
        vm.onSectionSelectionChange("sb1", TextRange(6, 17))
        vm.toggleBold()

        val afterBold = vm.uiState.value.blocks
        assertEquals(2, afterBold.size)
        assertTrue(afterBold[0].spans.any { it.bold && it.start == 6 && it.end == 10 })
        assertTrue(afterBold[1].spans.any { it.bold && it.start == 0 && it.end == 6 })

        // Backspace across newline merges second paragraph cleanly back into first
        vm.onSectionTextChange("sb1", "First paraSecond para", TextRange(10))
        val afterMerge = vm.uiState.value.blocks
        assertEquals(1, afterMerge.size)
        assertEquals("First paraSecond para", afterMerge[0].text)
        assertTrue(afterMerge[0].spans.any { it.bold && it.start == 6 && it.end == 16 })
    }
}
