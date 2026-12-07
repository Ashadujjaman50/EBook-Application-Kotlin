package com.ashadujjaman.akhor.ui.components

import android.text.Html
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.ashadujjaman.akhor.data.local.LocalMediaManager
import com.ashadujjaman.akhor.domain.model.BlockAlignment
import com.ashadujjaman.akhor.domain.model.BlockType
import com.ashadujjaman.akhor.domain.model.RichBlock
import com.ashadujjaman.akhor.domain.model.RichContentUtils
import com.ashadujjaman.akhor.ui.theme.containsBengaliScript
import com.ashadujjaman.akhor.ui.theme.resolveEditorialFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RichBlockReadOnlyView(
    block: RichBlock,
    orderedIndex: Int,
    baseFontSizeSp: Float,
    lineHeightMultiplier: Float,
    lineSpacingSp: Float? = null,
    defaultFontKey: String,
    textColor: Color,
    secondaryColor: Color,
    accentColor: Color,
    dividerColor: Color,
    onImageTap: (String, String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cleanBlock = remember(block) { block.withDecodedHtmlEntities() }

    val textAlign = when (cleanBlock.alignment) {
        BlockAlignment.LEFT -> TextAlign.Start
        BlockAlignment.CENTER -> TextAlign.Center
        BlockAlignment.RIGHT -> TextAlign.End
        BlockAlignment.JUSTIFY -> TextAlign.Justify
    }

    val hasBengali = cleanBlock.text.containsBengaliScript()
    val fontFamily = resolveEditorialFontFamily(
        fontKey = cleanBlock.fontFamilyKey ?: defaultFontKey,
        containsBengali = hasBengali,
    )
    val resolvedLineHeightSp = maxOf(
        lineSpacingSp ?: (baseFontSizeSp * lineHeightMultiplier),
        baseFontSizeSp + 2f,
    )

    when (cleanBlock.type) {
        BlockType.DIVIDER -> {
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                HorizontalDivider(modifier = Modifier.width(48.dp), color = dividerColor)
                Text(
                    text = "  ✦  ",
                    color = accentColor,
                    fontSize = 12.sp,
                )
                HorizontalDivider(modifier = Modifier.width(48.dp), color = dividerColor)
            }
        }

        BlockType.IMAGE -> {
            val alignment = when (cleanBlock.imageAlignment) {
                BlockAlignment.LEFT -> Alignment.Start
                BlockAlignment.RIGHT -> Alignment.End
                else -> Alignment.CenterHorizontally
            }
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = alignment,
            ) {
                val model = LocalMediaManager.resolveCoilModel(cleanBlock.imageUri)
                AsyncImage(
                    model = model,
                    contentDescription = cleanBlock.imageCaption ?: "Story illustration",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth(cleanBlock.imageSize.widthFraction)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            cleanBlock.imageUri?.let { uri -> onImageTap(uri, cleanBlock.imageCaption) }
                        },
                )
                if (!cleanBlock.imageCaption.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = cleanBlock.imageCaption,
                        color = secondaryColor,
                        fontFamily = resolveEditorialFontFamily(defaultFontKey, cleanBlock.imageCaption.containsBengaliScript()),
                        fontStyle = FontStyle.Italic,
                        fontSize = (baseFontSizeSp - 3f).coerceAtLeast(12f).sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(cleanBlock.imageSize.widthFraction),
                    )
                }
            }
        }

        BlockType.BLOCKQUOTE -> {
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(48.dp)
                        .background(accentColor, RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = RichContentUtils.toAnnotatedString(cleanBlock.text, cleanBlock.spans, textColor.copy(alpha = 0.9f)),
                    color = textColor.copy(alpha = 0.9f),
                    fontFamily = fontFamily,
                    fontStyle = FontStyle.Italic,
                    fontSize = (baseFontSizeSp + 0.5f).sp,
                    lineHeight = resolvedLineHeightSp.sp,
                    textAlign = textAlign,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        BlockType.BULLET_LIST, BlockType.ORDERED_LIST -> {
            val prefix = if (cleanBlock.type == BlockType.BULLET_LIST) "•" else "$orderedIndex."
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp, horizontal = 4.dp),
            ) {
                Text(
                    text = prefix,
                    color = accentColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = baseFontSizeSp.sp,
                    modifier = Modifier.width(24.dp),
                )
                Text(
                    text = RichContentUtils.toAnnotatedString(cleanBlock.text, cleanBlock.spans, textColor),
                    color = textColor,
                    fontFamily = fontFamily,
                    fontSize = baseFontSizeSp.sp,
                    lineHeight = resolvedLineHeightSp.sp,
                    textAlign = textAlign,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        BlockType.HEADING_1, BlockType.HEADING_2, BlockType.HEADING_3 -> {
            val headingSize = when (cleanBlock.type) {
                BlockType.HEADING_1 -> baseFontSizeSp + 8f
                BlockType.HEADING_2 -> baseFontSizeSp + 4.5f
                else -> baseFontSizeSp + 2f
            }
            Text(
                text = RichContentUtils.toAnnotatedString(cleanBlock.text, cleanBlock.spans, textColor),
                color = textColor,
                fontFamily = fontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = headingSize.sp,
                lineHeight = (headingSize * 1.32f).sp,
                textAlign = textAlign,
                modifier = modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp, bottom = 8.dp),
            )
        }

        BlockType.PARAGRAPH -> {
            if (cleanBlock.text.isNotBlank()) {
                Text(
                    text = RichContentUtils.toAnnotatedString(cleanBlock.text, cleanBlock.spans, textColor),
                    color = textColor,
                    fontFamily = fontFamily,
                    fontSize = baseFontSizeSp.sp,
                    lineHeight = resolvedLineHeightSp.sp,
                    textAlign = textAlign,
                    modifier = modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                )
            }
        }
    }
}

private fun RichBlock.withDecodedHtmlEntities(): RichBlock {
    val decodedCaption = imageCaption?.decodeEntityText()
    if (!text.contains('&') && decodedCaption == imageCaption) return this

    val cleanText = text.decodeEntityText()
    val maxLen = cleanText.length
    val safeSpans = if (cleanText == text) {
        spans
    } else {
        spans.mapNotNull { span ->
            val s = span.start.coerceIn(0, maxLen)
            val e = span.end.coerceIn(s, maxLen)
            if (e > s) span.copy(start = s, end = e) else null
        }
    }
    return copy(
        text = cleanText,
        spans = safeSpans,
        imageCaption = decodedCaption,
    )
}

private fun String.decodeEntityText(): String {
    if (!contains('&')) return this
    val normalized = this
        .replace("&lpar;", "(")
        .replace("&rpar;", ")")
        .replace("&colon;", ":")
        .replace("&semi;", ";")
        .replace("&comma;", ",")
        .replace("&excl;", "!")
        .replace("&quest;", "?")
        .replace("&apos;", "'")
        .replace("&quot;", "\"")
        .replace("&nbsp;", " ")
        .replace("&#40;", "(")
        .replace("&#41;", ")")
        .replace("&#58;", ":")
    return if (normalized.contains('&')) {
        Html.fromHtml(normalized.replace("\n", "<br>"), Html.FROM_HTML_MODE_LEGACY)
            .toString()
            .replace('\u00A0', ' ')
    } else {
        normalized
    }
}

@Composable
fun FullscreenImageDialog(
    imageUri: String,
    caption: String?,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .clickable { onDismiss() }
                .padding(20.dp),
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 24.dp)
                    .size(48.dp)
                    .background(Color.White.copy(alpha = 0.14f), CircleShape),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close fullscreen preview",
                    tint = Color.White,
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AsyncImage(
                    model = LocalMediaManager.resolveCoilModel(imageUri),
                    contentDescription = caption ?: "Fullscreen story image",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)),
                )
                if (!caption.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        color = Color.White.copy(alpha = 0.10f),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text(
                            text = caption,
                            color = Color(0xFFF5F5EF),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }
    }
}

fun formatRelativeDate(timestampMs: Long): String {
    val diff = System.currentTimeMillis() - timestampMs
    return when {
        diff < 60_000L -> "Just now"
        diff < 3_600_000L -> "${diff / 60_000L}m ago"
        diff < 86_400_000L -> "${diff / 3_600_000L}h ago"
        diff < 7 * 86_400_000L -> "${diff / 86_400_000L}d ago"
        else -> SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(timestampMs))
    }
}

fun formatReadableBytes(bytes: Long): String {
    return when {
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
        else -> String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
    }
}