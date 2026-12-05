package com.hermes.android.app.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hermes.android.app.ui.theme.HermesColors
import kotlinx.coroutines.delay

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = FontFamily.SansSerif,
            letterSpacing = 0.8.sp,
            fontWeight = FontWeight.SemiBold,
        ),
        color = HermesColors.secondaryText,
        modifier = modifier.padding(start = 4.dp, bottom = 6.dp, top = 4.dp),
    )
}

@Composable
fun GroupedSection(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(HermesColors.cardBg)
            .border(1.dp, HermesColors.border.copy(alpha = 0.55f), RoundedCornerShape(18.dp)),
        content = content,
    )
}

@Composable
fun SectionRowDivider() {
    HorizontalDivider(
        thickness = 0.75.dp,
        color = HermesColors.border.copy(alpha = 0.5f),
        modifier = Modifier.padding(horizontal = 16.dp),
    )
}

@Composable
fun StatusDot(color: Color, sizeDp: Int = 8) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
fun StatusPill(
    label: String,
    dotColor: Color? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(100.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(shape)
            .background(HermesColors.secondaryBg)
            .border(0.75.dp, HermesColors.border.copy(alpha = 0.65f), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        if (dotColor != null) {
            StatusDot(dotColor, 7)
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = HermesColors.primaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private sealed interface MdBlock {
    data class Heading(val level: Int, val text: String) : MdBlock
    data class Paragraph(val text: String) : MdBlock
    data class Bullet(val text: String, val marker: String) : MdBlock
    data class CodeBlock(val language: String, val code: String) : MdBlock
    data class Quote(val text: String) : MdBlock
    data class Table(val header: List<String>, val rows: List<List<String>>) : MdBlock
    data object Rule : MdBlock
}

private val tableSepRegex = Regex("""^\|?\s*:?-{2,}:?\s*(\|\s*:?-{2,}:?\s*)*\|?$""")

private fun isTableSeparator(line: String): Boolean = line.contains('-') && tableSepRegex.matches(line)

private fun splitTableRow(line: String): List<String> {
    var t = line.trim()
    if (t.startsWith("|")) t = t.substring(1)
    if (t.endsWith("|")) t = t.dropLast(1)
    return t.split('|').map { it.trim() }
}

private fun parseMarkdownBlocks(raw: String): List<MdBlock> {
    val blocks = mutableListOf<MdBlock>()
    val lines = raw.replace("\r\n", "\n").lines()
    var i = 0
    val paraBuf = mutableListOf<String>()

    fun flushPara() {
        if (paraBuf.isNotEmpty()) {
            blocks += MdBlock.Paragraph(paraBuf.joinToString("\n"))
            paraBuf.clear()
        }
    }

    while (i < lines.size) {
        val line = lines[i]
        val trimmed = line.trim()
        when {
            trimmed.startsWith("```") -> {
                flushPara()
                val lang = trimmed.removePrefix("```").trim()
                val codeLines = mutableListOf<String>()
                i++
                while (i < lines.size && !lines[i].trim().startsWith("```")) {
                    codeLines += lines[i]
                    i++
                }
                blocks += MdBlock.CodeBlock(lang, codeLines.joinToString("\n"))
            }
            trimmed.startsWith("|") && i + 1 < lines.size && isTableSeparator(lines[i + 1].trim()) -> {
                flushPara()
                val header = splitTableRow(trimmed)
                val rows = mutableListOf<List<String>>()
                var j = i + 2
                while (j < lines.size && lines[j].trim().startsWith("|")) {
                    rows += splitTableRow(lines[j].trim())
                    j++
                }
                blocks += MdBlock.Table(header, rows)
                i = j
                continue
            }
            trimmed.isEmpty() -> flushPara()
            trimmed == "---" || trimmed == "***" -> {
                flushPara()
                blocks += MdBlock.Rule
            }
            trimmed.startsWith("### ") -> {
                flushPara()
                blocks += MdBlock.Heading(3, trimmed.removePrefix("### ").trim())
            }
            trimmed.startsWith("## ") -> {
                flushPara()
                blocks += MdBlock.Heading(2, trimmed.removePrefix("## ").trim())
            }
            trimmed.startsWith("# ") -> {
                flushPara()
                blocks += MdBlock.Heading(1, trimmed.removePrefix("# ").trim())
            }
            trimmed.startsWith("> ") -> {
                flushPara()
                blocks += MdBlock.Quote(trimmed.removePrefix("> ").trim())
            }
            trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                flushPara()
                blocks += MdBlock.Bullet(trimmed.substring(2).trim(), "•")
            }
            Regex("""^\d+\.\s+.*""").matches(trimmed) -> {
                flushPara()
                val dot = trimmed.indexOf('.')
                val marker = trimmed.substring(0, dot + 1)
                blocks += MdBlock.Bullet(trimmed.substring(dot + 1).trim(), marker)
            }
            else -> paraBuf += line
        }
        i++
    }
    flushPara()
    return blocks
}

@Composable
private fun buildInlineMarkdown(
    text: String,
    inlineCodeBg: Color,
    inlineCodeText: Color,
): AnnotatedString {
    val linkColor = HermesColors.accent
    return buildAnnotatedString {
    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                val end = text.indexOf("**", i + 2)
                if (end > i + 2) {
                    pushStyle(SpanStyle(fontWeight = FontWeight.SemiBold))
                    append(text.substring(i + 2, end))
                    pop()
                    i = end + 2
                } else {
                    append('*'); i++
                }
            }
            text[i] == '`' -> {
                val end = text.indexOf('`', i + 1)
                if (end > i + 1) {
                    pushStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            background = inlineCodeBg,
                            color = inlineCodeText,
                        )
                    )
                    append(" ${text.substring(i + 1, end)} ")
                    pop()
                    i = end + 1
                } else {
                    append('`'); i++
                }
            }
            text[i] == '[' -> {
                val labelEnd = text.indexOf("](", i + 1)
                val urlEnd = if (labelEnd > 0) text.indexOf(')', labelEnd + 2) else -1
                if (labelEnd > 0 && urlEnd > labelEnd + 2) {
                    val label = text.substring(i + 1, labelEnd)
                    val url = text.substring(labelEnd + 2, urlEnd)
                    withLink(
                        LinkAnnotation.Url(
                            url = url,
                            styles = TextLinkStyles(
                                style = SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline),
                            ),
                        )
                    ) { append(label) }
                    i = urlEnd + 1
                } else {
                    append(text[i]); i++
                }
            }
            text[i] == '*' && (i + 1 < text.length && text[i + 1] != ' ') -> {
                val end = text.indexOf('*', i + 1)
                if (end > i + 1) {
                    pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                    append(text.substring(i + 1, end))
                    pop()
                    i = end + 1
                } else {
                    append('*'); i++
                }
            }
            else -> {
                append(text[i])
                i++
            }
        }
    }
    }
}

/**
 * Clean editorial Markdown renderer with copyable fenced code blocks (zero AI-slop chrome).
 */
@Composable
fun EditorialMarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
) {
    val blocks = remember(markdown) { parseMarkdownBlocks(markdown) }
    val p = HermesColors
    val context = LocalContext.current

    // Long-press on a transcript row must reach the row-level action menu (copy / regenerate), so
    // message text opts out of native selection here; tool sheets keep SelectionContainer.
    androidx.compose.foundation.layout.Box(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (b in blocks) {
                when (b) {
                    is MdBlock.Heading -> {
                        val size = when (b.level) {
                            1 -> 20.sp
                            2 -> 18.sp
                            else -> 16.sp
                        }
                        Text(
                            text = buildInlineMarkdown(b.text, p.inlineCodeBg, p.inlineCodeText),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = size,
                                fontWeight = FontWeight.Bold,
                                lineHeight = (size.value * 1.35f).sp,
                            ),
                            color = p.primaryText,
                            modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
                        )
                    }
                    is MdBlock.Paragraph -> {
                        Text(
                            text = buildInlineMarkdown(b.text, p.inlineCodeBg, p.inlineCodeText),
                            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp, fontSize = 15.5.sp),
                            color = p.primaryText,
                        )
                    }
                    is MdBlock.Bullet -> {
                        Row(modifier = Modifier.fillMaxWidth().padding(start = 2.dp)) {
                            Text(
                                text = b.marker,
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                                color = p.primaryText.copy(alpha = 0.85f),
                                modifier = Modifier.width(if (b.marker == "•") 14.dp else 22.dp),
                            )
                            Text(
                                text = buildInlineMarkdown(b.text, p.inlineCodeBg, p.inlineCodeText),
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp, fontSize = 15.5.sp),
                                color = p.primaryText,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    is MdBlock.Quote -> {
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(22.dp)
                                    .background(p.accent.copy(alpha = 0.7f), RoundedCornerShape(2.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = buildInlineMarkdown(b.text, p.inlineCodeBg, p.inlineCodeText),
                                style = MaterialTheme.typography.bodyMedium,
                                color = p.secondaryText,
                            )
                        }
                    }
                    is MdBlock.Table -> {
                        val cols = maxOf(b.header.size, b.rows.maxOfOrNull { it.size } ?: 0, 1)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.codeBlockBg)
                                .border(0.75.dp, p.border.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White.copy(alpha = 0.04f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                repeat(cols) { c ->
                                    Text(
                                        text = buildInlineMarkdown(b.header.getOrElse(c) { "" }, p.inlineCodeBg, p.inlineCodeText),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = p.primaryText,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                            b.rows.forEachIndexed { idx, row ->
                                if (idx > 0) {
                                    HorizontalDivider(
                                        thickness = 0.5.dp,
                                        color = p.border.copy(alpha = 0.35f),
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    repeat(cols) { c ->
                                        Text(
                                            text = buildInlineMarkdown(row.getOrElse(c) { "" }, p.inlineCodeBg, p.inlineCodeText),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = p.primaryText,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    is MdBlock.CodeBlock -> {
                        var copied by remember(b.code) { mutableStateOf(false) }
                        LaunchedEffect(copied) {
                            if (copied) {
                                delay(1600)
                                copied = false
                            }
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.codeBlockBg)
                                .border(0.75.dp, p.border.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White.copy(alpha = 0.04f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Text(
                                    text = b.language.ifBlank { "code" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = p.secondaryText,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("code", b.code))
                                            copied = true
                                        }
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    Icon(
                                        imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                        contentDescription = "Copy code",
                                        tint = if (copied) p.success else p.secondaryText,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (copied) "Copied" else "Copy",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (copied) p.success else p.secondaryText,
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = b.code,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        lineHeight = 18.sp,
                                    ),
                                    color = p.codeBlockText,
                                )
                            }
                        }
                    }
                    MdBlock.Rule -> HorizontalDivider(
                        thickness = 0.75.dp,
                        color = p.border.copy(alpha = 0.5f),
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }
            }
        }
    }
}
