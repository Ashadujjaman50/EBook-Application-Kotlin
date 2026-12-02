package com.ashadujjaman.akhor.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RichContentTest {

    @Test
    fun `countWords counts English, Bengali, and image captions accurately`() {
        val blocks = listOf(
            RichBlock(type = BlockType.HEADING_1, text = "প্রথম অধ্যায়"),
            RichBlock(type = BlockType.PARAGRAPH, text = "বৃষ্টির শব্দে তার ঘুম ভেঙে গেল।"),
            RichBlock.imageBlock(uri = "file:///test.jpg", caption = "Rainy window view"),
            RichBlock.dividerBlock(),
        )
        // 2 + 6 + 3 = 11 words
        assertEquals(11, RichContentUtils.countWords(blocks))
        assertEquals("প্রথম অধ্যায়".length + "বৃষ্টির শব্দে তার ঘুম ভেঙে গেল।".length, RichContentUtils.countCharacters(blocks))
    }

    @Test
    fun `adjustSpansForTextEdit shifts span inserted right before styled range without bleeding`() {
        val oldText = "Hello bold"
        val oldSpans = listOf(TextSpanStyle(start = 6, end = 10, bold = true))
        val newText = "Hello xbold"

        val updated = RichContentUtils.adjustSpansForTextEdit(
            oldText = oldText,
            newText = newText,
            oldSpans = oldSpans,
            activeStyle = ActiveInlineStyle(bold = false),
        )

        assertEquals(1, updated.size)
        assertEquals(7, updated[0].start)
        assertEquals(11, updated[0].end)
        assertTrue(updated[0].bold)
    }

    @Test
    fun `adjustSpansForTextEdit applies activeStyle to newly typed text`() {
        val updated = RichContentUtils.adjustSpansForTextEdit(
            oldText = "Hello ",
            newText = "Hello world",
            oldSpans = emptyList(),
            activeStyle = ActiveInlineStyle(italic = true, textColorHex = "#596B58"),
        )

        assertEquals(1, updated.size)
        assertEquals(6, updated[0].start)
        assertEquals(11, updated[0].end)
        assertTrue(updated[0].italic)
        assertEquals("#596B58", updated[0].textColorHex)
    }

    @Test
    fun `applyStyleToRange merges adjacent spans and toggles cleanly`() {
        val text = "Hello world"
        val bolded = RichContentUtils.applyStyleToRange(
            textLength = text.length,
            existingSpans = emptyList(),
            rangeStart = 0,
            rangeEnd = 5,
        ) { it.copy(bold = true) }

        val extended = RichContentUtils.applyStyleToRange(
            textLength = text.length,
            existingSpans = bolded,
            rangeStart = 5,
            rangeEnd = 11,
        ) { it.copy(bold = true) }

        assertEquals(1, extended.size)
        assertEquals(0, extended[0].start)
        assertEquals(11, extended[0].end)

        val unbolded = RichContentUtils.applyStyleToRange(
            textLength = text.length,
            existingSpans = extended,
            rangeStart = 0,
            rangeEnd = 11,
        ) { it.copy(bold = false) }
        assertTrue(unbolded.isEmpty())
    }

    @Test
    fun `splitBlockAtCursor preserves spans across both blocks`() {
        val block = RichBlock(
            type = BlockType.BULLET_LIST,
            text = "First Second",
            spans = listOf(
                TextSpanStyle(start = 0, end = 5, bold = true),
                TextSpanStyle(start = 6, end = 12, italic = true),
            ),
        )

        val (first, second) = RichContentUtils.splitBlockAtCursor(block, 6)
        assertEquals("First ", first.text)
        assertEquals(1, first.spans.size)
        assertTrue(first.spans[0].bold)
        assertEquals(0, first.spans[0].start)
        assertEquals(5, first.spans[0].end)

        assertEquals("Second", second.text)
        assertEquals(BlockType.BULLET_LIST, second.type)
        assertEquals(1, second.spans.size)
        assertTrue(second.spans[0].italic)
        assertEquals(0, second.spans[0].start)
        assertEquals(6, second.spans[0].end)
    }

    @Test
    fun `RichContentSerializer handles round-trip and malformed JSON fallback`() {
        val original = listOf(
            RichBlock(
                type = BlockType.PARAGRAPH,
                text = "বাংলা গল্প",
                spans = listOf(TextSpanStyle(start = 0, end = 5, bold = true)),
            )
        )
        val json = RichContentSerializer.toJson(original)
        val decoded = RichContentSerializer.fromJson(json)
        assertEquals(1, decoded.size)
        assertEquals("বাংলা গল্প", decoded[0].text)
        assertFalse(decoded[0].spans.isEmpty())

        val fallback = RichContentSerializer.fromJson("not valid json")
        assertEquals(1, fallback.size)
        assertEquals("not valid json", fallback[0].text)
    }

    @Test
    fun `findWordRangeAt selects full English and Bengali words with matras`() {
        val bengaliSentence = "সে দূরের আকাশের দিকে তাকাল"
        val durerRange = RichContentUtils.findWordRangeAt(bengaliSentence, 4) // inside "দূরের"
        assertEquals("দূরের", bengaliSentence.substring(durerRange.start, durerRange.end))

        val akashRange = RichContentUtils.findWordRangeAt(bengaliSentence, 12) // combining mark inside "আকাশের"
        assertEquals("আকাশের", bengaliSentence.substring(akashRange.start, akashRange.end))

        val eng = "Seamless notebook editor"
        val wordRange = RichContentUtils.findWordRangeAt(eng, 11) // inside "notebook"
        assertEquals("notebook", eng.substring(wordRange.start, wordRange.end))
    }

    @Test
    fun `buildEditorCanvasItems groups contiguous text blocks between media items`() {
        val blocks = listOf(
            RichBlock(id = "h1", type = BlockType.HEADING_2, text = "Title"),
            RichBlock(id = "p1", type = BlockType.PARAGRAPH, text = "Para one"),
            RichBlock(id = "q1", type = BlockType.BLOCKQUOTE, text = "Quote"),
            RichBlock.imageBlock("drawable://img_rainy_window", "Rain"),
            RichBlock(id = "p2", type = BlockType.PARAGRAPH, text = "After image"),
        )
        val items = RichContentUtils.buildEditorCanvasItems(blocks)
        assertEquals(3, items.size)
        val sec1 = items[0] as EditorCanvasItem.TextSection
        assertEquals("h1", sec1.anchorBlockId)
        assertEquals(3, sec1.ranges.size)
        assertEquals("Title\nPara one\nQuote", sec1.joinedText)
        assertTrue(items[1] is EditorCanvasItem.MediaBlock)
        val sec2 = items[2] as EditorCanvasItem.TextSection
        assertEquals("p2", sec2.anchorBlockId)
    }

    @Test
    fun `RichEditorHtmlBridge round-trips blocks through RichTextState cleanly`() {
        val inputBlocks = listOf(
            RichBlock(
                id = "h1",
                type = BlockType.HEADING_1,
                text = "Chapter Heading",
            ),
            RichBlock(
                id = "p1",
                type = BlockType.PARAGRAPH,
                text = "Bold and italic বাংলা",
                spans = listOf(
                    TextSpanStyle(start = 0, end = 4, bold = true),
                    TextSpanStyle(start = 9, end = 15, italic = true),
                ),
            ),
            RichBlock(
                id = "l1",
                type = BlockType.BULLET_LIST,
                text = "List item one",
            ),
        )
        val html = RichEditorHtmlBridge.blocksToHtml(inputBlocks)
        val state = com.mohamedrejeb.richeditor.model.RichTextState().apply {
            setHtml(html)
        }
        val exportedHtml = state.toHtml()
        val roundTripped = RichEditorHtmlBridge.htmlToBlocks(exportedHtml, inputBlocks)
        assertTrue(roundTripped.any { it.text.contains("Chapter Heading") })
        val pBlock = roundTripped.firstOrNull { it.text.contains("Bold and italic") }
        assertTrue(pBlock != null)
        assertTrue(pBlock!!.spans.any { it.bold })
        assertTrue(pBlock.spans.any { it.italic })
        assertTrue(roundTripped.any { it.type == BlockType.BULLET_LIST && it.text == "List item one" })
    }

    @Test
    fun `RichEditorHtmlBridge preserves BLOCKQUOTE, ids, and fontFamilyKey across middle insertion`() {
        val original = listOf(
            RichBlock(
                id = "id_quote",
                type = BlockType.BLOCKQUOTE,
                text = "Inner reflection",
                fontFamilyKey = "NOTO_SERIF_BENGALI",
            ),
            RichBlock(
                id = "id_tail",
                type = BlockType.PARAGRAPH,
                text = "Closing paragraph",
                fontFamilyKey = "HIND_SILIGURI",
            ),
        )
        val editedHtml = "<p>Inner reflection</p><p>Inserted line</p><p>Closing paragraph</p>"
        val parsed = RichEditorHtmlBridge.htmlToBlocks(editedHtml, original)

        assertEquals(3, parsed.size)
        assertEquals("id_quote", parsed[0].id)
        assertEquals(BlockType.BLOCKQUOTE, parsed[0].type)
        assertEquals("NOTO_SERIF_BENGALI", parsed[0].fontFamilyKey)

        assertTrue(parsed[1].id != "id_quote" && parsed[1].id != "id_tail")
        assertEquals(BlockType.PARAGRAPH, parsed[1].type)

        assertEquals("id_tail", parsed[2].id)
        assertEquals("HIND_SILIGURI", parsed[2].fontFamilyKey)
    }
}
