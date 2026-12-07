package com.ashadujjaman.akhor.domain.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import com.ashadujjaman.akhor.ui.theme.parseHexColorOrNull
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import java.util.UUID

enum class BlockType(val label: String, val shortLabel: String) {
    PARAGRAPH("Normal", "P"),
    HEADING_1("Heading 1", "H1"),
    HEADING_2("Heading 2", "H2"),
    HEADING_3("Heading 3", "H3"),
    BLOCKQUOTE("Quote", "“"),
    BULLET_LIST("Bullet List", "•"),
    ORDERED_LIST("Numbered", "1."),
    IMAGE("Image", "Img"),
    DIVIDER("Divider", "—");

    val isTextBlock: Boolean
        get() = this != IMAGE && this != DIVIDER
}

enum class BlockAlignment(val label: String) {
    LEFT("Left"),
    CENTER("Center"),
    RIGHT("Right"),
    JUSTIFY("Justify");
}

enum class ImageSize(val label: String, val widthFraction: Float) {
    SMALL("Small", 0.56f),
    MEDIUM("Medium", 0.80f),
    FULL("Full", 1.0f);
}

@JsonClass(generateAdapter = true)
data class TextSpanStyle(
    val start: Int,
    val end: Int,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val strikethrough: Boolean = false,
    val textColorHex: String? = null,
    val highlightColorHex: String? = null,
) {
    fun hasAnyStyle(): Boolean =
        bold || italic || underline || strikethrough || textColorHex != null || highlightColorHex != null
}

data class ActiveInlineStyle(
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val strikethrough: Boolean = false,
    val textColorHex: String? = null,
    val highlightColorHex: String? = null,
) {
    fun hasAnyStyle(): Boolean =
        bold || italic || underline || strikethrough || textColorHex != null || highlightColorHex != null
}

@JsonClass(generateAdapter = true)
data class RichBlock(
    val id: String = UUID.randomUUID().toString(),
    val type: BlockType = BlockType.PARAGRAPH,
    val text: String = "",
    val spans: List<TextSpanStyle> = emptyList(),
    val alignment: BlockAlignment = BlockAlignment.LEFT,
    val fontFamilyKey: String? = null,
    val imageUri: String? = null,
    val imageCaption: String? = null,
    val imageSize: ImageSize = ImageSize.FULL,
    val imageAlignment: BlockAlignment = BlockAlignment.CENTER,
    val wrapMode: String? = null,
    val customWidthPx: Int? = null,
) {
    companion object {
        fun emptyParagraph(alignment: BlockAlignment = BlockAlignment.LEFT): RichBlock =
            RichBlock(type = BlockType.PARAGRAPH, text = "", alignment = alignment)

        fun imageBlock(
            uri: String,
            caption: String? = null,
            size: ImageSize = ImageSize.FULL,
            alignment: BlockAlignment = BlockAlignment.CENTER,
        ): RichBlock = RichBlock(
            type = BlockType.IMAGE,
            imageUri = uri,
            imageCaption = caption?.ifBlank { null },
            imageSize = size,
            imageAlignment = alignment,
        )

        fun dividerBlock(): RichBlock = RichBlock(type = BlockType.DIVIDER)
    }
}

object RichContentSerializer {
    private val moshi: Moshi = Moshi.Builder().build()
    private val listType = Types.newParameterizedType(List::class.java, RichBlock::class.java)
    private val adapter = moshi.adapter<List<RichBlock>>(listType)

    fun toJson(blocks: List<RichBlock>): String {
        val safeBlocks = if (blocks.isEmpty()) listOf(RichBlock.emptyParagraph()) else blocks
        return adapter.toJson(safeBlocks)
    }

    fun fromJson(json: String?): List<RichBlock> {
        if (json.isNullOrBlank()) return listOf(RichBlock.emptyParagraph())
        return try {
            val parsed = adapter.fromJson(json)
            if (parsed.isNullOrEmpty()) listOf(RichBlock.emptyParagraph()) else parsed
        } catch (_: Exception) {
            listOf(RichBlock(type = BlockType.PARAGRAPH, text = json))
        }
    }
}

object RichContentUtils {

    private val WHITESPACE_REGEX = Regex("\\s+")

    fun countWords(blocks: List<RichBlock>): Int {
        var total = 0
        for (block in blocks) {
            if (block.type.isTextBlock && block.text.isNotBlank()) {
                total += block.text.trim().split(WHITESPACE_REGEX).count { it.isNotBlank() }
            } else if (block.type == BlockType.IMAGE && !block.imageCaption.isNullOrBlank()) {
                total += block.imageCaption.trim().split(WHITESPACE_REGEX).count { it.isNotBlank() }
            }
        }
        return total
    }

    fun countCharacters(blocks: List<RichBlock>): Int {
        return blocks.sumOf { block ->
            if (block.type.isTextBlock) block.text.length else 0
        }
    }

    fun toPlainText(blocks: List<RichBlock>): String {
        return blocks.mapNotNull { block ->
            when (block.type) {
                BlockType.IMAGE -> block.imageCaption?.takeIf { it.isNotBlank() }?.let { "[Image: $it]" }
                BlockType.DIVIDER -> "---"
                else -> block.text.takeIf { it.isNotBlank() }
            }
        }.joinToString("\n\n")
    }

    fun toAnnotatedString(
        text: String,
        spans: List<TextSpanStyle>,
        defaultTextColor: Color,
    ): AnnotatedString {
        return buildAnnotatedString {
            append(text)
            for (span in spans) {
                val safeStart = span.start.coerceIn(0, text.length)
                val safeEnd = span.end.coerceIn(safeStart, text.length)
                if (safeEnd <= safeStart) continue

                val decorations = buildList {
                    if (span.underline) add(TextDecoration.Underline)
                    if (span.strikethrough) add(TextDecoration.LineThrough)
                }
                val textDecoration = when (decorations.size) {
                    0 -> null
                    1 -> decorations.first()
                    else -> TextDecoration.combine(decorations)
                }
                val customColor = parseHexColorOrNull(span.textColorHex)
                val highlightColor = parseHexColorOrNull(span.highlightColorHex)

                addStyle(
                    style = SpanStyle(
                        fontWeight = if (span.bold) FontWeight.Bold else null,
                        fontStyle = if (span.italic) FontStyle.Italic else null,
                        textDecoration = textDecoration,
                        color = customColor ?: defaultTextColor,
                        background = highlightColor ?: Color.Unspecified,
                    ),
                    start = safeStart,
                    end = safeEnd,
                )
            }
        }
    }

    /**
     * Adjusts inline spans when a user edits text (typing, pasting, backspacing) and applies
     * active typing style to newly inserted text.
     */
    fun adjustSpansForTextEdit(
        oldText: String,
        newText: String,
        oldSpans: List<TextSpanStyle>,
        activeStyle: ActiveInlineStyle,
    ): List<TextSpanStyle> {
        if (oldText == newText) return oldSpans
        if (newText.isEmpty()) return emptyList()
        if (oldSpans.isEmpty() && !activeStyle.hasAnyStyle()) return emptyList()

        // Find common prefix
        var prefixLen = 0
        val minLen = minOf(oldText.length, newText.length)
        while (prefixLen < minLen && oldText[prefixLen] == newText[prefixLen]) {
            prefixLen++
        }

        // Find common suffix
        var suffixLen = 0
        while (
            suffixLen < (minLen - prefixLen) &&
            oldText[oldText.length - 1 - suffixLen] == newText[newText.length - 1 - suffixLen]
        ) {
            suffixLen++
        }

        val oldEditEnd = oldText.length - suffixLen
        val newEditEnd = newText.length - suffixLen
        val delta = newEditEnd - oldEditEnd

        val adjusted = mutableListOf<TextSpanStyle>()
        for (span in oldSpans) {
            val s = span.start.coerceIn(0, oldText.length)
            val e = span.end.coerceIn(s, oldText.length)
            if (e <= s) continue

            val newStart = when {
                s < prefixLen -> s
                s >= oldEditEnd -> (s + delta).coerceIn(0, newText.length)
                else -> prefixLen
            }
            val newEnd = when {
                e <= prefixLen -> e
                e >= oldEditEnd -> (e + delta).coerceIn(0, newText.length)
                else -> prefixLen
            }
            if (newEnd > newStart) {
                adjusted.add(span.copy(start = newStart, end = newEnd))
            }
        }

        // If characters were inserted and activeStyle has formatting, apply it to inserted range
        if (newEditEnd > prefixLen && activeStyle.hasAnyStyle()) {
            adjusted.add(
                TextSpanStyle(
                    start = prefixLen,
                    end = newEditEnd,
                    bold = activeStyle.bold,
                    italic = activeStyle.italic,
                    underline = activeStyle.underline,
                    strikethrough = activeStyle.strikethrough,
                    textColorHex = activeStyle.textColorHex,
                    highlightColorHex = activeStyle.highlightColorHex,
                )
            )
        }

        return normalizeSpans(adjusted, newText.length)
    }

    /**
     * Toggles or updates a formatting property over [rangeStart, rangeEnd) cleanly.
     */
    fun applyStyleToRange(
        textLength: Int,
        existingSpans: List<TextSpanStyle>,
        rangeStart: Int,
        rangeEnd: Int,
        transform: (TextSpanStyle) -> TextSpanStyle,
    ): List<TextSpanStyle> {
        val start = rangeStart.coerceIn(0, textLength)
        val end = rangeEnd.coerceIn(start, textLength)
        if (end <= start) return existingSpans

        // Build per-character style array cleanly for exact segment splitting
        val charStyles = Array(textLength) { index ->
            TextSpanStyle(start = index, end = index + 1)
        }
        for (span in existingSpans) {
            val s = span.start.coerceIn(0, textLength)
            val e = span.end.coerceIn(s, textLength)
            for (i in s until e) {
                val cur = charStyles[i]
                charStyles[i] = cur.copy(
                    bold = cur.bold || span.bold,
                    italic = cur.italic || span.italic,
                    underline = cur.underline || span.underline,
                    strikethrough = cur.strikethrough || span.strikethrough,
                    textColorHex = span.textColorHex ?: cur.textColorHex,
                    highlightColorHex = span.highlightColorHex ?: cur.highlightColorHex,
                )
            }
        }

        for (i in start until end) {
            charStyles[i] = transform(charStyles[i])
        }

        return mergeCharStyles(charStyles)
    }

    fun inspectStyleAt(spans: List<TextSpanStyle>, start: Int, end: Int): ActiveInlineStyle {
        val probe = if (end > start) start else (start - 1).coerceAtLeast(0)
        var bold = false
        var italic = false
        var underline = false
        var strikethrough = false
        var textColorHex: String? = null
        var highlightColorHex: String? = null

        for (span in spans) {
            if (probe >= span.start && probe < span.end) {
                if (span.bold) bold = true
                if (span.italic) italic = true
                if (span.underline) underline = true
                if (span.strikethrough) strikethrough = true
                if (span.textColorHex != null) textColorHex = span.textColorHex
                if (span.highlightColorHex != null) highlightColorHex = span.highlightColorHex
            }
        }
        return ActiveInlineStyle(
            bold = bold,
            italic = italic,
            underline = underline,
            strikethrough = strikethrough,
            textColorHex = textColorHex,
            highlightColorHex = highlightColorHex,
        )
    }

    private fun normalizeSpans(spans: List<TextSpanStyle>, textLength: Int): List<TextSpanStyle> {
        if (textLength <= 0 || spans.isEmpty()) return emptyList()
        val charStyles = Array(textLength) { index ->
            TextSpanStyle(start = index, end = index + 1)
        }
        for (span in spans) {
            val s = span.start.coerceIn(0, textLength)
            val e = span.end.coerceIn(s, textLength)
            for (i in s until e) {
                val cur = charStyles[i]
                charStyles[i] = cur.copy(
                    bold = cur.bold || span.bold,
                    italic = cur.italic || span.italic,
                    underline = cur.underline || span.underline,
                    strikethrough = cur.strikethrough || span.strikethrough,
                    textColorHex = span.textColorHex ?: cur.textColorHex,
                    highlightColorHex = span.highlightColorHex ?: cur.highlightColorHex,
                )
            }
        }
        return mergeCharStyles(charStyles)
    }

    private fun mergeCharStyles(charStyles: Array<TextSpanStyle>): List<TextSpanStyle> {
        val result = mutableListOf<TextSpanStyle>()
        var current: TextSpanStyle? = null

        for (i in charStyles.indices) {
            val st = charStyles[i]
            if (!st.hasAnyStyle()) {
                current?.let { result.add(it) }
                current = null
            } else {
                val cur = current
                if (cur != null && sameStyleAttributes(cur, st) && cur.end == i) {
                    current = cur.copy(end = i + 1)
                } else {
                    cur?.let { result.add(it) }
                    current = st.copy(start = i, end = i + 1)
                }
            }
        }
        current?.let { result.add(it) }
        return result
    }

    private fun sameStyleAttributes(a: TextSpanStyle, b: TextSpanStyle): Boolean {
        return a.bold == b.bold &&
            a.italic == b.italic &&
            a.underline == b.underline &&
            a.strikethrough == b.strikethrough &&
            a.textColorHex == b.textColorHex &&
            a.highlightColorHex == b.highlightColorHex
    }

    fun sliceSpans(
        spans: List<TextSpanStyle>,
        rangeStart: Int,
        rangeEnd: Int,
    ): List<TextSpanStyle> {
        if (spans.isEmpty() || rangeEnd <= rangeStart) return emptyList()
        return spans.mapNotNull { span ->
            val s = (span.start - rangeStart).coerceIn(0, rangeEnd - rangeStart)
            val e = (span.end - rangeStart).coerceIn(s, rangeEnd - rangeStart)
            if (e > s) span.copy(start = s, end = e) else null
        }
    }

    fun splitBlockAtCursor(block: RichBlock, cursorPos: Int): Pair<RichBlock, RichBlock> {
        val safePos = cursorPos.coerceIn(0, block.text.length)
        val firstText = block.text.substring(0, safePos)
        val secondText = block.text.substring(safePos)

        val firstSpans = sliceSpans(block.spans, 0, safePos)
        val secondSpans = sliceSpans(block.spans, safePos, block.text.length)

        val firstBlock = block.copy(text = firstText, spans = firstSpans)
        val secondBlock = RichBlock(
            type = if (block.type == BlockType.BULLET_LIST || block.type == BlockType.ORDERED_LIST) {
                block.type
            } else {
                BlockType.PARAGRAPH
            },
            text = secondText,
            spans = secondSpans,
            alignment = block.alignment,
            fontFamilyKey = block.fontFamilyKey,
        )
        return firstBlock to secondBlock
    }

    /**
     * Groups consecutive text blocks (between IMAGE and DIVIDER blocks) into seamless multi-paragraph
     * sections so users can select, copy, delete, backspace-merge, and format smoothly across paragraphs.
     */
    fun buildEditorCanvasItems(blocks: List<RichBlock>): List<EditorCanvasItem> {
        val result = mutableListOf<EditorCanvasItem>()
        var orderedCounter = 0
        var idx = 0
        var seenTextSection = false

        while (idx < blocks.size) {
            val block = blocks[idx]
            if (!block.type.isTextBlock) {
                orderedCounter = 0
                result.add(EditorCanvasItem.MediaBlock(block))
                idx++
                continue
            }

            val ranges = mutableListOf<SectionBlockRange>()
            val joined = StringBuilder()
            var runStart = idx
            while (runStart < blocks.size && blocks[runStart].type.isTextBlock) {
                val b = blocks[runStart]
                orderedCounter = if (b.type == BlockType.ORDERED_LIST) orderedCounter + 1 else 0
                if (ranges.isNotEmpty()) {
                    joined.append('\n')
                }
                val startOffset = joined.length
                joined.append(b.text)
                val endOffset = joined.length
                ranges.add(
                    SectionBlockRange(
                        blockIndexInSection = ranges.size,
                        block = b,
                        start = startOffset,
                        end = endOffset,
                        orderedIndex = orderedCounter,
                    )
                )
                runStart++
            }
            result.add(
                EditorCanvasItem.TextSection(
                    anchorBlockId = ranges.first().block.id,
                    isFirstSection = !seenTextSection,
                    ranges = ranges,
                    joinedText = joined.toString(),
                )
            )
            seenTextSection = true
            idx = runStart
        }
        return result
    }

    fun findContiguousTextSectionRange(blocks: List<RichBlock>, blockId: String?): IntRange? {
        if (blocks.isEmpty()) return null
        val targetIdx = blocks.indexOfFirst { it.id == blockId }
            .takeIf { it >= 0 && blocks[it].type.isTextBlock }
            ?: blocks.indexOfFirst { it.type.isTextBlock }.takeIf { it >= 0 }
            ?: return null

        var start = targetIdx
        while (start > 0 && blocks[start - 1].type.isTextBlock) {
            start--
        }
        var end = targetIdx
        while (end < blocks.lastIndex && blocks[end + 1].type.isTextBlock) {
            end++
        }
        return start..end
    }

    fun isWordChar(ch: Char): Boolean {
        if (Character.isLetterOrDigit(ch)) return true
        if (ch == '_' || ch == '\'' || ch == '\u200C' || ch == '\u200D') return true
        val type = Character.getType(ch)
        return type == Character.NON_SPACING_MARK.toInt() ||
            type == Character.COMBINING_SPACING_MARK.toInt() ||
            type == Character.ENCLOSING_MARK.toInt()
    }

    /**
     * Resolves the full word boundaries around [rawOffset], supporting Latin scripts as well as
     * Bengali Unicode conjuncts and combining vowel signs (matras).
     */
    fun findWordRangeAt(text: String, rawOffset: Int): TextRange {
        if (text.isEmpty()) return TextRange.Zero
        val len = text.length
        var probe = rawOffset.coerceIn(0, len - 1)

        if (!isWordChar(text[probe])) {
            probe = when {
                probe > 0 && isWordChar(text[probe - 1]) -> probe - 1
                probe + 1 < len && isWordChar(text[probe + 1]) -> probe + 1
                else -> return TextRange(rawOffset.coerceIn(0, len))
            }
        }

        var start = probe
        while (start > 0 && isWordChar(text[start - 1])) {
            start--
        }
        var end = probe + 1
        while (end < len && isWordChar(text[end])) {
            end++
        }
        return TextRange(start, end)
    }
}

data class SectionBlockRange(
    val blockIndexInSection: Int,
    val block: RichBlock,
    val start: Int,
    val end: Int,
    val orderedIndex: Int,
)

sealed interface EditorCanvasItem {
    data class TextSection(
        val anchorBlockId: String,
        val isFirstSection: Boolean,
        val ranges: List<SectionBlockRange>,
        val joinedText: String,
    ) : EditorCanvasItem

    data class MediaBlock(
        val block: RichBlock,
    ) : EditorCanvasItem
}
