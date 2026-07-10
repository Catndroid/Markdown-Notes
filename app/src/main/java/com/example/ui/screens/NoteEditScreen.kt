package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Note
import com.example.ui.markdown.MarkdownParser
import com.example.ui.theme.CustomThemes
import com.example.ui.viewmodel.NoteViewModel
import com.example.ui.viewmodel.Screen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditScreen(viewModel: NoteViewModel, noteId: Int?) {
    val coroutineScope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var contentValue by remember { mutableStateOf(TextFieldValue("")) }
    var category by remember { mutableStateOf("All") }
    var isPinned by remember { mutableStateOf(false) }
    var isPreviewMode by remember { mutableStateOf(false) }
    var initialLoadCompleted by remember { mutableStateOf(false) }

    // Dropdown Categories
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    val categories = listOf("All", "Personal", "Work", "Ideas")

    val isDark = isSystemInDarkTheme()
    val themeMode = viewModel.currentThemeMode
    val accentColor = CustomThemes.getAccentColor(themeMode)

    // Load initial note data if editing
    LaunchedEffect(noteId) {
        if (noteId != null && !initialLoadCompleted) {
            val note = viewModel.getNoteById(noteId)
            if (note != null) {
                title = note.title
                contentValue = TextFieldValue(note.content)
                category = note.category
                isPinned = note.isPinned
            }
            initialLoadCompleted = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (noteId == null) stringResource(R.string.new_note_title) else stringResource(R.string.edit_note_title),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateTo(Screen.Home) },
                        modifier = Modifier.testTag("back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Pin/Unpin Action
                    IconButton(
                        onClick = { isPinned = !isPinned },
                        modifier = Modifier.testTag("pin_toggle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PushPin,
                            contentDescription = "Pin Note",
                            tint = if (isPinned) accentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    }

                    // Save Button
                    Button(
                        onClick = {
                            viewModel.saveNote(
                                id = noteId,
                                title = title,
                                content = contentValue.text,
                                category = category,
                                isPinned = isPinned,
                                isArchived = false
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("save_note_button")
                    ) {
                        Text(stringResource(R.string.save_button), color = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Mode Toggle Switch & Category Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Edit / Preview Segments
                Row(
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant,
                            RoundedCornerShape(8.dp)
                        )
                        .padding(2.dp)
                ) {
                    TextButton(
                        onClick = { isPreviewMode = false },
                        colors = ButtonDefaults.textButtonColors(
                            containerColor = if (!isPreviewMode) MaterialTheme.colorScheme.surface else Color.Transparent
                        ),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.markdown_edit),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!isPreviewMode) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    TextButton(
                        onClick = { isPreviewMode = true },
                        colors = ButtonDefaults.textButtonColors(
                            containerColor = if (isPreviewMode) MaterialTheme.colorScheme.surface else Color.Transparent
                        ),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.markdown_preview),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isPreviewMode) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Category Dropdown Box
                Box {
                    TextButton(
                        onClick = { categoryMenuExpanded = true },
                        modifier = Modifier.testTag("category_dropdown")
                    ) {
                        Icon(Icons.Default.Label, contentDescription = "Category", tint = accentColor)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(category, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Expand")
                    }

                    DropdownMenu(
                        expanded = categoryMenuExpanded,
                        onDismissRequest = { categoryMenuExpanded = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    categoryMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Note Title Input Row (always visible)
            BasicTextField(
                value = title,
                onValueChange = { title = it },
                textStyle = TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                ),
                singleLine = true,
                cursorBrush = SolidColor(accentColor),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        if (title.isEmpty()) {
                            Text(
                                text = stringResource(R.string.note_title_placeholder),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                        innerTextField()
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("note_title_input")
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

            // Dynamic view depending on mode
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (isPreviewMode) {
                    // MARKDOWN RENDERED PREVIEW
                    val annotatedContent = MarkdownParser.parse(contentValue.text, isDark)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        Text(
                            text = annotatedContent,
                            style = TextStyle(
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    }
                } else {
                    // MARKDOWN PLAIN TEXT EDITOR
                    BasicTextField(
                        value = contentValue,
                        onValueChange = { contentValue = it },
                        textStyle = TextStyle(
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        ),
                        cursorBrush = SolidColor(accentColor),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(16.dp)
                            ) {
                                if (contentValue.text.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.note_content_placeholder),
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                                innerTextField()
                            }
                        },
                        modifier = Modifier.fillMaxSize().testTag("note_content_input")
                    )
                }
            }

            // Formatting Shortcuts Panel (only shown in EDIT mode)
            if (!isPreviewMode) {
                Surface(
                    tonalElevation = 4.dp,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Formatting trigger buttons
                        FormattingButton(icon = Icons.Default.Title, label = "H1") {
                            contentValue = insertMarkdown(contentValue, "# ")
                        }
                        FormattingButton(icon = Icons.Default.Title, label = "H2") {
                            contentValue = insertMarkdown(contentValue, "## ")
                        }
                        FormattingButton(icon = Icons.Default.FormatBold, label = "Bold") {
                            contentValue = wrapMarkdown(contentValue, "**")
                        }
                        FormattingButton(icon = Icons.Default.FormatItalic, label = "Ital") {
                            contentValue = wrapMarkdown(contentValue, "*")
                        }
                        FormattingButton(icon = Icons.Default.Code, label = "Code") {
                            contentValue = wrapMarkdown(contentValue, "`")
                        }
                        FormattingButton(icon = Icons.Default.List, label = "List") {
                            contentValue = insertMarkdown(contentValue, "- ")
                        }
                        FormattingButton(icon = Icons.Default.CheckBox, label = "Todo") {
                            contentValue = insertMarkdown(contentValue, "- [ ] ")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FormattingButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
            .size(36.dp)
    ) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * Inserts markdown notation tag at current cursor position.
 */
fun insertMarkdown(fieldValue: TextFieldValue, prefix: String): TextFieldValue {
    val text = fieldValue.text
    val selection = fieldValue.selection
    val start = selection.start
    val end = selection.end
    
    val newText = text.substring(0, start) + prefix + text.substring(end)
    val newSelection = androidx.compose.ui.text.TextRange(start + prefix.length)
    
    return TextFieldValue(newText, newSelection)
}

/**
 * Wraps selected text with markdown tag, or inserts empty tags if selection is collapsed.
 */
fun wrapMarkdown(fieldValue: TextFieldValue, wrapTag: String): TextFieldValue {
    val text = fieldValue.text
    val selection = fieldValue.selection
    val start = selection.start
    val end = selection.end
    
    return if (start != end) {
        val selectedText = text.substring(start, end)
        val newText = text.substring(0, start) + wrapTag + selectedText + wrapTag + text.substring(end)
        val newSelection = androidx.compose.ui.text.TextRange(start + wrapTag.length, end + wrapTag.length)
        TextFieldValue(newText, newSelection)
    } else {
        val newText = text.substring(0, start) + wrapTag + wrapTag + text.substring(start)
        val newSelection = androidx.compose.ui.text.TextRange(start + wrapTag.length)
        TextFieldValue(newText, newSelection)
    }
}
