package com.example.ui.markdown

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

object MarkdownParser {

    /**
     * Parse raw markdown string into AnnotatedString for rendering in standard Text component.
     */
    fun parse(markdown: String, isDarkTheme: Boolean): AnnotatedString {
        return buildAnnotatedString {
            val lines = markdown.split("\n")
            val codeBgColor = if (isDarkTheme) Color(0xFF2D3748) else Color(0xFFEDF2F7)
            val codeTextColor = if (isDarkTheme) Color(0xFFF6AD55) else Color(0xFFDD6B20)
            val headerColor = if (isDarkTheme) Color(0xFF63B3ED) else Color(0xFF3182CE)

            var inCodeBlock = false

            for (i in lines.indices) {
                val line = lines[i]

                // Handle multi-line code block start/end
                if (line.trim().startsWith("```")) {
                    inCodeBlock = !inCodeBlock
                    continue
                }

                if (inCodeBlock) {
                    val start = this.length
                    append(line)
                    addStyle(
                        style = SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            background = codeBgColor,
                            color = if (isDarkTheme) Color(0xFFE2E8F0) else Color(0xFF4A5568)
                        ),
                        start = start,
                        end = this.length
                    )
                    if (i < lines.size - 1) append("\n")
                    continue
                }

                // Header 1: # Title
                if (line.startsWith("# ")) {
                    val headingText = line.substring(2)
                    val start = this.length
                    append(headingText)
                    addStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = headerColor
                        ),
                        start = start,
                        end = this.length
                    )
                }
                // Header 2: ## Header
                else if (line.startsWith("## ")) {
                    val headingText = line.substring(3)
                    val start = this.length
                    append(headingText)
                    addStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = headerColor
                        ),
                        start = start,
                        end = this.length
                    )
                }
                // Header 3: ### Sub-header
                else if (line.startsWith("### ")) {
                    val headingText = line.substring(4)
                    val start = this.length
                    append(headingText)
                    addStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = headerColor.copy(alpha = 0.9f)
                        ),
                        start = start,
                        end = this.length
                    )
                }
                // Checkbox List: - [ ] Task or - [x] Done
                else if (line.trim().startsWith("- [ ] ")) {
                    val content = line.trim().substring(6)
                    append("⬜  ")
                    appendStyleString(content, isDarkTheme, codeBgColor, codeTextColor)
                }
                else if (line.trim().startsWith("- [x] ") || line.trim().startsWith("- [X] ")) {
                    val content = line.trim().substring(6)
                    append("✅  ")
                    val start = this.length
                    appendStyleString(content, isDarkTheme, codeBgColor, codeTextColor)
                    addStyle(
                        style = SpanStyle(
                            textDecoration = TextDecoration.LineThrough,
                            color = if (isDarkTheme) Color.Gray else Color.LightGray
                        ),
                        start = start,
                        end = this.length
                    )
                }
                // Bullet List: - List item
                else if (line.trim().startsWith("- ") || line.trim().startsWith("* ")) {
                    append("•  ")
                    val content = line.trim().substring(2)
                    appendStyleString(content, isDarkTheme, codeBgColor, codeTextColor)
                }
                // Regular Line
                else {
                    appendStyleString(line, isDarkTheme, codeBgColor, codeTextColor)
                }

                if (i < lines.size - 1) {
                    append("\n")
                }
            }
        }
    }

    private fun AnnotatedString.Builder.appendStyleString(
        text: String,
        isDarkTheme: Boolean,
        codeBg: Color,
        codeText: Color
    ) {
        var cursor = 0
        while (cursor < text.length) {
            val nextBold = text.indexOf("**", cursor)
            val nextItalic = text.indexOf("*", cursor)
            val nextCode = text.indexOf("`", cursor)

            // Find nearest token
            val nextToken = listOf(
                if (nextBold != -1) nextBold else Int.MAX_VALUE,
                if (nextItalic != -1) nextItalic else Int.MAX_VALUE,
                if (nextCode != -1) nextCode else Int.MAX_VALUE
            ).minOrNull() ?: Int.MAX_VALUE

            if (nextToken == Int.MAX_VALUE) {
                // No more markers
                append(text.substring(cursor))
                break
            }

            // Append leading normal text
            if (nextToken > cursor) {
                append(text.substring(cursor, nextToken))
            }

            cursor = nextToken

            // Parse matching token
            if (cursor == nextBold) {
                val endBold = text.indexOf("**", cursor + 2)
                if (endBold != -1) {
                    val boldContent = text.substring(cursor + 2, endBold)
                    val start = this.length
                    append(boldContent)
                    addStyle(
                        style = SpanStyle(fontWeight = FontWeight.Bold),
                        start = start,
                        end = this.length
                    )
                    cursor = endBold + 2
                } else {
                    append("**")
                    cursor += 2
                }
            } else if (cursor == nextItalic) {
                val endItalic = text.indexOf("*", cursor + 1)
                if (endItalic != -1) {
                    val italicContent = text.substring(cursor + 1, endItalic)
                    val start = this.length
                    append(italicContent)
                    addStyle(
                        style = SpanStyle(fontStyle = FontStyle.Italic),
                        start = start,
                        end = this.length
                    )
                    cursor = endItalic + 1
                } else {
                    append("*")
                    cursor += 1
                }
            } else if (cursor == nextCode) {
                val endCode = text.indexOf("`", cursor + 1)
                if (endCode != -1) {
                    val codeContent = text.substring(cursor + 1, endCode)
                    val start = this.length
                    append(codeContent)
                    addStyle(
                        style = SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            background = codeBg,
                            color = codeText
                        ),
                        start = start,
                        end = this.length
                    )
                    cursor = endCode + 1
                } else {
                    append("`")
                    cursor += 1
                }
            }
        }
    }
}
