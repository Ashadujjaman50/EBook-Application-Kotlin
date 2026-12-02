package com.ashadujjaman.akhor.domain.model

import java.util.Locale

/**
 * Lossless HTML <-> [RichBlock] converter tailored for `richeditor-compose` (`RichTextState.setHtml`
 * / `RichTextState.toHtml`) while preserving AKHOR's block storage, Reader formatting, Search,
 * word counts, and PDF/HTML/TXT exporters.
 */
object RichEditorHtmlBridge {

    fun blocksToHtml(blocks: List<RichBlock>): String {
        val textBlocks = blocks.filter { it.type.isTextBlock }
        if (textBlocks.isEmpty()) return "<p></p>"

        val sb = StringBuilder()
        var idx = 0
        while (idx < textBlocks.size) {
            val b = textBlocks[idx]
            when (b.type) {
                BlockType.BULLET_LIST -> {
                    sb.append("<ul>")
                    while (idx < textBlocks.size && textBlocks[idx].type == BlockType.BULLET_LIST) {
                        sb.append("<li")
                        appendAlignStyleAttr(sb, textBlocks[idx].alignment)
                        sb.append('>')
                        sb.append(renderInlineHtml(textBlocks[idx].text, textBlocks[idx].spans))
                        sb.append("</li>")
                        idx++
                    }
                    sb.append("</ul>")
                }

                BlockType.ORDERED_LIST -> {
                    sb.append("<ol>")
                    while (idx < textBlocks.size && textBlocks[idx].type == BlockType.ORDERED_LIST) {
                        sb.append("<li")
                        appendAlignStyleAttr(sb, textBlocks[idx].alignment)
                        sb.append('>')
                        sb.append(renderInlineHtml(textBlocks[idx].text, textBlocks[idx].spans))
                        sb.append("</li>")
                        idx++
                    }
                    sb.append("</ol>")
                }

                BlockType.HEADING_1 -> {
                    sb.append("<h1")
                    appendAlignStyleAttr(sb, b.alignment)
                    sb.append('>')
                    sb.append(renderInlineHtml(b.text, b.spans).ifEmpty { "<br>" })
                    sb.append("</h1>")
                    idx++
                }

                BlockType.HEADING_2 -> {
                    sb.append("<h2")
                    appendAlignStyleAttr(sb, b.alignment)
                    sb.append('>')
                    sb.append(renderInlineHtml(b.text, b.spans).ifEmpty { "<br>" })
                    sb.append("</h2>")
                    idx++
                }

                BlockType.HEADING_3 -> {
                    sb.append("<h3")
                    appendAlignStyleAttr(sb, b.alignment)
                    sb.append('>')
                    sb.append(renderInlineHtml(b.text, b.spans).ifEmpty { "<br>" })
                    sb.append("</h3>")
                    idx++
                }

                BlockType.BLOCKQUOTE -> {
                    sb.append("<blockquote")
                    appendAlignStyleAttr(sb, b.alignment)
                    sb.append('>')
                    val inner = renderInlineHtml(b.text, b.spans)
                    if (inner.isEmpty()) sb.append("<br>") else sb.append(inner)
                    sb.append("</blockquote>")
                    idx++
                }

                else -> {
                    sb.append("<p")
                    appendAlignStyleAttr(sb, b.alignment)
                    sb.append('>')
                    sb.append(renderInlineHtml(b.text, b.spans).ifEmpty { "<br>" })
                    sb.append("</p>")
                    idx++
                }
            }
        }
        return sb.toString()
    }

    fun htmlToBlocks(
        html: String,
        previousBlocks: List<RichBlock> = emptyList(),
    ): List<RichBlock> {
        if (html.isBlank()) {
            return listOf(
                previousBlocks.firstOrNull()?.copy(text = "", spans = emptyList())
                    ?: RichBlock.emptyParagraph()
            )
        }

        data class RawParsedBlock(
            val type: BlockType,
            val text: String,
            val spans: List<TextSpanStyle>,
            val alignment: BlockAlignment,
        )

        val rawParsed = mutableListOf<RawParsedBlock>()
        var listStackType: BlockType? = null

        var activeBlockType: BlockType? = null
        var activeAlign = BlockAlignment.LEFT
        var activeFontSizeSp: Float? = null
        val textBuf = StringBuilder()
        val rawSpans = mutableListOf<TextSpanStyle>()

        data class InlineFrame(
            val tag: String,
            val bold: Boolean = false,
            val italic: Boolean = false,
            val underline: Boolean = false,
            val strikethrough: Boolean = false,
            val textColorHex: String? = null,
            val highlightColorHex: String? = null,
        )

        val inlineStack = ArrayDeque<InlineFrame>()

        fun currentInlineStyle(): InlineFrame {
            var b = false
            var it = false
            var u = false
            var s = false
            var col: String? = null
            var bg: String? = null
            for (f in inlineStack) {
                if (f.bold) b = true
                if (f.italic) it = true
                if (f.underline) u = true
                if (f.strikethrough) s = true
                if (f.textColorHex != null) col = f.textColorHex
                if (f.highlightColorHex != null) bg = f.highlightColorHex
            }
            return InlineFrame("cur", b, it, u, s, col, bg)
        }

        fun appendPlainSegment(segment: String) {
            if (segment.isEmpty()) return
            if (activeBlockType == null) {
                activeBlockType = listStackType ?: BlockType.PARAGRAPH
                activeAlign = BlockAlignment.LEFT
            }
            val start = textBuf.length
            textBuf.append(segment)
            val end = textBuf.length
            val st = currentInlineStyle()
            if (st.bold || st.italic || st.underline || st.strikethrough ||
                st.textColorHex != null || st.highlightColorHex != null
            ) {
                rawSpans.add(
                    TextSpanStyle(
                        start = start,
                        end = end,
                        bold = st.bold,
                        italic = st.italic,
                        underline = st.underline,
                        strikethrough = st.strikethrough,
                        textColorHex = st.textColorHex,
                        highlightColorHex = st.highlightColorHex,
                    )
                )
            }
        }

        fun flushActiveBlock() {
            val type = activeBlockType ?: return
            val txt = textBuf.toString()
            val resolvedType = if (type == BlockType.PARAGRAPH && activeFontSizeSp != null) {
                when {
                    activeFontSizeSp!! >= 24f -> BlockType.HEADING_1
                    activeFontSizeSp!! >= 20f -> BlockType.HEADING_2
                    activeFontSizeSp!! >= 18f -> BlockType.HEADING_3
                    else -> BlockType.PARAGRAPH
                }
            } else {
                type
            }
            val mergedSpans = RichContentUtils.adjustSpansForTextEdit(
                oldText = txt,
                newText = txt,
                oldSpans = rawSpans.toList(),
                activeStyle = ActiveInlineStyle(),
            )
            rawParsed.add(
                RawParsedBlock(
                    type = resolvedType,
                    text = txt,
                    spans = mergedSpans,
                    alignment = activeAlign,
                )
            )
            textBuf.clear()
            rawSpans.clear()
            activeBlockType = null
            activeAlign = BlockAlignment.LEFT
            activeFontSizeSp = null
        }

        var i = 0
        while (i < html.length) {
            val ch = html[i]
            if (ch == '<') {
                val closeIdx = html.indexOf('>', i + 1)
                if (closeIdx < 0) {
                    appendPlainSegment(unescapeHtml(html.substring(i)))
                    break
                }
                val rawTag = html.substring(i + 1, closeIdx).trim()
                i = closeIdx + 1
                if (rawTag.isEmpty() || rawTag.startsWith("!") || rawTag.startsWith("?")) continue

                val isClosing = rawTag.startsWith("/")
                val selfClosing = rawTag.endsWith("/")
                val tagBody = rawTag.removePrefix("/").removeSuffix("/").trim()
                val spaceIdx = tagBody.indexOfFirst { it.isWhitespace() }
                val tagName = (if (spaceIdx >= 0) tagBody.substring(0, spaceIdx) else tagBody)
                    .lowercase(Locale.ROOT)
                val attrs = if (spaceIdx >= 0) tagBody.substring(spaceIdx + 1) else ""

                when (tagName) {
                    "ul" -> {
                        if (isClosing) {
                            flushActiveBlock()
                            listStackType = null
                        } else {
                            flushActiveBlock()
                            listStackType = BlockType.BULLET_LIST
                        }
                    }

                    "ol" -> {
                        if (isClosing) {
                            flushActiveBlock()
                            listStackType = null
                        } else {
                            flushActiveBlock()
                            listStackType = BlockType.ORDERED_LIST
                        }
                    }

                    "p", "div", "h1", "h2", "h3", "h4", "h5", "h6", "blockquote", "li" -> {
                        if (isClosing) {
                            flushActiveBlock()
                        } else {
                            flushActiveBlock()
                            activeBlockType = when (tagName) {
                                "h1" -> BlockType.HEADING_1
                                "h2" -> BlockType.HEADING_2
                                "h3", "h4", "h5", "h6" -> BlockType.HEADING_3
                                "blockquote" -> BlockType.BLOCKQUOTE
                                "li" -> listStackType ?: BlockType.BULLET_LIST
                                else -> BlockType.PARAGRAPH
                            }
                            activeAlign = parseAlignFromAttrs(attrs)
                            parseFontSizeSp(attrs)?.let { activeFontSizeSp = it }
                        }
                    }

                    "br" -> {
                        // Empty paragraphs frequently hold a sentinel <br>; avoid double newline inside block
                        if (textBuf.isNotEmpty() && !selfClosing && activeBlockType == null) {
                            activeBlockType = BlockType.PARAGRAPH
                        }
                    }

                    "b", "strong", "i", "em", "u", "s", "del", "strike", "mark", "span" -> {
                        if (isClosing) {
                            val matchIdx = inlineStack.indexOfLast { it.tag == tagName }
                            if (matchIdx >= 0) {
                                // Remove matched inline frame
                                val keep = inlineStack.filterIndexed { idx, _ -> idx != matchIdx }
                                inlineStack.clear()
                                inlineStack.addAll(keep)
                            }
                        } else if (!selfClosing) {
                            val styleAttr = extractAttr(attrs, "style").orEmpty()
                            val fontSizeInSpan = parseFontSizeSp(attrs)
                            if (fontSizeInSpan != null && textBuf.isEmpty()) {
                                activeFontSizeSp = fontSizeInSpan
                            }
                            val fontWeight = extractCssProp(styleAttr, "font-weight")
                            val fontStyle = extractCssProp(styleAttr, "font-style")
                            val textDeco = extractCssProp(styleAttr, "text-decoration").orEmpty()
                            val colorHex = parseCssColorToHex(extractCssProp(styleAttr, "color"))
                            val bgHex = parseCssColorToHex(
                                extractCssProp(styleAttr, "background-color")
                                    ?: extractCssProp(styleAttr, "background")
                            ) ?: if (tagName == "mark") "#FCE8B2" else null

                            inlineStack.addLast(
                                InlineFrame(
                                    tag = tagName,
                                    bold = tagName == "b" || tagName == "strong" ||
                                        fontWeight?.equals("bold", true) == true ||
                                        (fontWeight?.toIntOrNull() ?: 0) >= 600,
                                    italic = tagName == "i" || tagName == "em" ||
                                        fontStyle?.equals("italic", true) == true,
                                    underline = tagName == "u" || textDeco.contains("underline", true),
                                    strikethrough = tagName == "s" || tagName == "del" || tagName == "strike" ||
                                        textDeco.contains("line-through", true),
                                    textColorHex = colorHex,
                                    highlightColorHex = bgHex,
                                )
                            )
                        }
                    }
                }
            } else {
                val nextTag = html.indexOf('<', i)
                val rawChunk = if (nextTag < 0) {
                    val s = html.substring(i)
                    i = html.length
                    s
                } else {
                    val s = html.substring(i, nextTag)
                    i = nextTag
                    s
                }
                appendPlainSegment(unescapeHtml(rawChunk))
            }
        }
        flushActiveBlock()

        if (rawParsed.isEmpty()) {
            return listOf(previousBlocks.firstOrNull()?.copy(text = "", spans = emptyList()) ?: RichBlock.emptyParagraph())
        }

        val prevTextBlocks = previousBlocks.filter { it.type.isTextBlock }
        val matchedPrev = alignWithPreviousBlocks(
            rawTexts = rawParsed.map { it.text },
            previousBlocks = prevTextBlocks,
        )

        return rawParsed.mapIndexed { idx, raw ->
            val prev = matchedPrev[idx]
            // RichTextState does not retain <blockquote> wrappers across toHtml(); preserve BLOCKQUOTE
            // metadata when an existing quote block comes back as a plain <p>.
            val finalType = if (raw.type == BlockType.PARAGRAPH && prev?.type == BlockType.BLOCKQUOTE) {
                BlockType.BLOCKQUOTE
            } else {
                raw.type
            }
            RichBlock(
                id = prev?.id ?: java.util.UUID.randomUUID().toString(),
                type = finalType,
                text = raw.text,
                spans = raw.spans,
                alignment = raw.alignment,
                fontFamilyKey = prev?.fontFamilyKey,
            )
        }
    }

    private fun alignWithPreviousBlocks(
        rawTexts: List<String>,
        previousBlocks: List<RichBlock>,
    ): List<RichBlock?> {
        val m = rawTexts.size
        val n = previousBlocks.size
        if (n == 0) return List(m) { null }
        if (m == n) return previousBlocks.toList()

        val result = MutableList<RichBlock?>(m) { null }
        var prefix = 0
        while (prefix < m && prefix < n && rawTexts[prefix] == previousBlocks[prefix].text) {
            result[prefix] = previousBlocks[prefix]
            prefix++
        }

        var suffix = 0
        while (
            suffix < (m - prefix) &&
            suffix < (n - prefix) &&
            rawTexts[m - 1 - suffix] == previousBlocks[n - 1 - suffix].text
        ) {
            result[m - 1 - suffix] = previousBlocks[n - 1 - suffix]
            suffix++
        }

        val midRawIndices = (prefix until (m - suffix)).toList()
        val midPrevIndices = (prefix until (n - suffix)).toMutableList()
        if (midRawIndices.isNotEmpty() && midPrevIndices.isNotEmpty()) {
            if (midRawIndices.size == 1 && midPrevIndices.size == 1) {
                result[midRawIndices.first()] = previousBlocks[midPrevIndices.first()]
            } else {
                for (rIdx in midRawIndices) {
                    val rTxt = rawTexts[rIdx]
                    val exactPos = midPrevIndices.indexOfFirst { previousBlocks[it].text == rTxt }
                    if (exactPos >= 0) {
                        val pIdx = midPrevIndices.removeAt(exactPos)
                        result[rIdx] = previousBlocks[pIdx]
                        continue
                    }
                    // Pick best prefix/similarity match (e.g. a split line retaining its first half)
                    var bestPos = -1
                    var bestScore = 0.0
                    for ((pos, pIdx) in midPrevIndices.withIndex()) {
                        val score = sharedEdgeRatio(rTxt, previousBlocks[pIdx].text)
                        if (score >= 0.35 && score > bestScore) {
                            bestScore = score
                            bestPos = pos
                        }
                    }
                    if (bestPos >= 0) {
                        val pIdx = midPrevIndices.removeAt(bestPos)
                        result[rIdx] = previousBlocks[pIdx]
                    }
                }
            }
        }
        return result
    }

    private fun sharedEdgeRatio(a: String, b: String): Double {
        if (a.isEmpty() || b.isEmpty()) return 0.0
        val minLen = minOf(a.length, b.length)
        var pref = 0
        while (pref < minLen && a[pref] == b[pref]) pref++
        var suf = 0
        while (suf < (minLen - pref) && a[a.length - 1 - suf] == b[b.length - 1 - suf]) suf++
        val maxLen = maxOf(a.length, b.length)
        return (pref + suf).toDouble() / maxLen.toDouble()
    }

    private fun appendAlignStyleAttr(sb: StringBuilder, alignment: BlockAlignment) {
        val css = when (alignment) {
            BlockAlignment.CENTER -> "center"
            BlockAlignment.RIGHT -> "right"
            BlockAlignment.JUSTIFY -> "justify"
            BlockAlignment.LEFT -> null
        } ?: return
        sb.append(" style=\"text-align:").append(css).append(";\"")
    }

    private fun renderInlineHtml(text: String, spans: List<TextSpanStyle>): String {
        if (text.isEmpty()) return ""
        if (spans.isEmpty()) return escapeHtml(text)

        val boundaries = sortedSetOf(0, text.length)
        spans.forEach { sp ->
            boundaries.add(sp.start.coerceIn(0, text.length))
            boundaries.add(sp.end.coerceIn(0, text.length))
        }
        val pts = boundaries.toList()
        return buildString {
            for (i in 0 until pts.size - 1) {
                val start = pts[i]
                val end = pts[i + 1]
                if (end <= start) continue
                val active = spans.filter { it.start < end && it.end > start }
                var chunk = escapeHtml(text.substring(start, end))
                val bold = active.any { it.bold }
                val italic = active.any { it.italic }
                val underline = active.any { it.underline }
                val strike = active.any { it.strikethrough }
                val color = active.lastOrNull { it.textColorHex != null }?.textColorHex
                val bg = active.lastOrNull { it.highlightColorHex != null }?.highlightColorHex
                if (color != null || bg != null) {
                    val css = buildList {
                        color?.let { add("color:$it") }
                        bg?.let { add("background-color:$it") }
                    }.joinToString(";")
                    chunk = "<span style=\"$css\">$chunk</span>"
                }
                if (strike) chunk = "<s>$chunk</s>"
                if (underline) chunk = "<u>$chunk</u>"
                if (italic) chunk = "<i>$chunk</i>"
                if (bold) chunk = "<b>$chunk</b>"
                append(chunk)
            }
        }
    }

    private fun extractAttr(attrs: String, name: String): String? {
        val regex = Regex("""\b$name\s*=\s*(?:"([^"]*)"|'([^']*)')""", RegexOption.IGNORE_CASE)
        val match = regex.find(attrs) ?: return null
        return match.groupValues[1].ifEmpty { match.groupValues[2] }
    }

    private fun extractCssProp(style: String, prop: String): String? {
        val regex = Regex("""(?:^|;)\s*$prop\s*:\s*([^;]+)""", RegexOption.IGNORE_CASE)
        return regex.find(style)?.groupValues?.get(1)?.trim()
    }

    private fun parseAlignFromAttrs(attrs: String): BlockAlignment {
        val style = extractAttr(attrs, "style").orEmpty()
        return when (extractCssProp(style, "text-align")?.lowercase(Locale.ROOT)) {
            "center" -> BlockAlignment.CENTER
            "right", "end" -> BlockAlignment.RIGHT
            "justify" -> BlockAlignment.JUSTIFY
            else -> BlockAlignment.LEFT
        }
    }

    private fun parseFontSizeSp(attrs: String): Float? {
        val style = extractAttr(attrs, "style").orEmpty()
        val fs = extractCssProp(style, "font-size") ?: return null
        return Regex("""([0-9]+(?:\.[0-9]+)?)""").find(fs)?.groupValues?.get(1)?.toFloatOrNull()
    }

    internal fun parseCssColorToHex(rawColor: String?): String? {
        val c = rawColor?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        if (c.startsWith("#")) {
            return c.uppercase(Locale.ROOT)
        }
        val rgbMatch = Regex("""rgba?\(\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)(?:\s*,\s*([0-9.]+))?\s*\)""", RegexOption.IGNORE_CASE)
            .find(c)
        if (rgbMatch != null) {
            val r = rgbMatch.groupValues[1].toIntOrNull()?.coerceIn(0, 255) ?: return null
            val g = rgbMatch.groupValues[2].toIntOrNull()?.coerceIn(0, 255) ?: return null
            val b = rgbMatch.groupValues[3].toIntOrNull()?.coerceIn(0, 255) ?: return null
            val a = rgbMatch.groupValues[4].toFloatOrNull()
            if (a != null && a <= 0.01f) return null
            return String.format(Locale.ROOT, "#%02X%02X%02X", r, g, b)
        }
        return null
    }

    private fun escapeHtml(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

    private fun unescapeHtml(text: String): String = text
        .replace("&nbsp;", " ")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&gt;", ">")
        .replace("&lt;", "<")
        .replace("&amp;", "&")
}
