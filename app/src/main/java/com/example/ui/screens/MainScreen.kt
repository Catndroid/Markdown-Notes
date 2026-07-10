package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Note
import com.example.data.SettingsManager
import com.example.ui.theme.CustomThemes
import com.example.ui.viewmodel.NoteViewModel
import com.example.ui.viewmodel.Screen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: NoteViewModel) {
    val coroutineScope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val activeNotes by viewModel.allActiveNotes.collectAsState()
    val archivedNotes by viewModel.archivedNotes.collectAsState()
    val customCategories by viewModel.customCategories.collectAsState()

    val isDark = isSystemInDarkTheme()
    val themeMode = viewModel.currentThemeMode
    val accentColor = CustomThemes.getAccentColor(themeMode)

    // Tracking active view mode within Main Screen
    var isArchivedView by remember { mutableStateOf(false) }
    var currentSubScreen by remember { mutableStateOf("notes") } // "notes", "sync", "settings"

    val noteListToDisplay = if (isArchivedView) archivedNotes else activeNotes

    // Apply client-side filtering (category and search query)
    val filteredNotes = noteListToDisplay.filter { note ->
        val matchesCategory = viewModel.selectedCategory == "All" || note.category.equals(viewModel.selectedCategory, ignoreCase = true)
        val matchesSearch = viewModel.searchQuery.isEmpty() ||
                note.title.contains(viewModel.searchQuery, ignoreCase = true) ||
                note.content.contains(viewModel.searchQuery, ignoreCase = true)
        matchesCategory && matchesSearch
    }

    // Modal Drawer wrapper
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = if (isDark) Color(0xFF1E1E24) else Color(0xFFFAFAFA),
                modifier = Modifier.width(280.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                // Logo or Header
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.EditNote,
                        contentDescription = "Logo",
                        tint = accentColor,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Drawer Navigation Rows
                DrawerItem(
                    icon = Icons.Default.Note,
                    label = stringResource(R.string.sidebar_notes),
                    isSelected = currentSubScreen == "notes" && !isArchivedView,
                    badgeCount = activeNotes.size,
                    accentColor = accentColor,
                    onClick = {
                        currentSubScreen = "notes"
                        isArchivedView = false
                        coroutineScope.launch { drawerState.close() }
                    }
                )

                DrawerItem(
                    icon = Icons.Default.Archive,
                    label = stringResource(R.string.sidebar_archived),
                    isSelected = currentSubScreen == "notes" && isArchivedView,
                    badgeCount = archivedNotes.size,
                    accentColor = accentColor,
                    onClick = {
                        currentSubScreen = "notes"
                        isArchivedView = true
                        coroutineScope.launch { drawerState.close() }
                    }
                )

                DrawerItem(
                    icon = Icons.Default.CloudSync,
                    label = stringResource(R.string.sidebar_sync),
                    isSelected = currentSubScreen == "sync",
                    badgeCount = 0,
                    accentColor = accentColor,
                    onClick = {
                        currentSubScreen = "sync"
                        coroutineScope.launch { drawerState.close() }
                    }
                )

                DrawerItem(
                    icon = Icons.Default.Settings,
                    label = stringResource(R.string.sidebar_settings),
                    isSelected = currentSubScreen == "settings",
                    badgeCount = 0,
                    accentColor = accentColor,
                    onClick = {
                        currentSubScreen = "settings"
                        coroutineScope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = when (currentSubScreen) {
                                "sync" -> stringResource(R.string.sidebar_sync)
                                "settings" -> stringResource(R.string.sidebar_settings)
                                else -> if (isArchivedView) stringResource(R.string.sidebar_archived) else stringResource(R.string.all_notes)
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { coroutineScope.launch { drawerState.open() } },
                            modifier = Modifier.testTag("menu_button")
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "Open Drawer")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            floatingActionButton = {
                // FAB is only visible on the standard note listing subscreen
                if (currentSubScreen == "notes") {
                    FloatingActionButton(
                        onClick = { viewModel.navigateTo(Screen.EditNote(null)) },
                        containerColor = accentColor,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("add_note_fab")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Note")
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(
                        if (themeMode == SettingsManager.THEME_IOS_LIQUID) {
                            if (isDark) CustomThemes.IosLiquidGradientDark else CustomThemes.IosLiquidGradientLight
                        } else {
                            MaterialTheme.colorScheme.background.let { Brush.verticalGradient(listOf(it, it)) }
                        }
                    )
            ) {
                when (currentSubScreen) {
                    "sync" -> SyncScreen(viewModel)
                    "settings" -> SettingsScreen(viewModel)
                    else -> {
                        // Standard Notes Screen Content (Search + Category Pills + Notes List)
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Search Bar Card
                            OutlinedTextField(
                                value = viewModel.searchQuery,
                                onValueChange = { viewModel.searchQuery = it },
                                placeholder = { Text(stringResource(R.string.search_placeholder)) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                                trailingIcon = {
                                    if (viewModel.searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { viewModel.searchQuery = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = accentColor,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .testTag("search_bar")
                            )

                            // Category Horizontal Row Pills
                            val baseCategories = listOf("All", "Personal", "Work", "Ideas")
                            val allCats = (baseCategories + customCategories).distinct()

                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(allCats) { cat ->
                                    val isSelected = viewModel.selectedCategory.equals(cat, ignoreCase = true)
                                    val localizedName = when (cat) {
                                        "All" -> stringResource(R.string.category_all)
                                        "Personal" -> stringResource(R.string.category_personal)
                                        "Work" -> stringResource(R.string.category_work)
                                        "Ideas" -> stringResource(R.string.category_ideas)
                                        else -> cat
                                    }

                                    InputChip(
                                        selected = isSelected,
                                        onClick = { viewModel.selectedCategory = cat },
                                        label = { Text(localizedName) },
                                        colors = InputChipDefaults.inputChipColors(
                                            selectedContainerColor = accentColor.copy(alpha = 0.2f),
                                            selectedLabelColor = accentColor
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.testTag("category_pill_$cat")
                                    )
                                }
                            }

                            // Notes List or Empty State Placeholder
                            if (filteredNotes.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.MenuBook,
                                            contentDescription = "Empty",
                                            tint = MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(64.dp)
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            text = stringResource(R.string.no_notes_title),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = stringResource(R.string.no_notes_desc),
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.outline,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .testTag("notes_list"),
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Pinned section
                                    val pinnedNotes = filteredNotes.filter { it.isPinned }
                                    val otherNotes = filteredNotes.filter { !it.isPinned }

                                    if (pinnedNotes.isNotEmpty()) {
                                        item {
                                            Text(
                                                text = stringResource(R.string.pinned_notes),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = accentColor,
                                                modifier = Modifier.padding(bottom = 6.dp)
                                            )
                                        }

                                        items(pinnedNotes, key = { it.id }) { note ->
                                            NoteItemCard(
                                                note = note,
                                                themeMode = themeMode,
                                                isDark = isDark,
                                                accentColor = accentColor,
                                                onClick = { viewModel.navigateTo(Screen.EditNote(note.id)) },
                                                onTogglePin = { viewModel.togglePin(note) },
                                                onToggleArchive = { viewModel.toggleArchive(note) },
                                                onDelete = { viewModel.deleteNote(note) }
                                            )
                                        }

                                        if (otherNotes.isNotEmpty()) {
                                            item {
                                                Text(
                                                    text = stringResource(R.string.unpinned_notes),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = MaterialTheme.colorScheme.outline,
                                                    modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
                                                )
                                            }
                                        }
                                    }

                                    items(otherNotes, key = { it.id }) { note ->
                                        NoteItemCard(
                                            note = note,
                                            themeMode = themeMode,
                                            isDark = isDark,
                                            accentColor = accentColor,
                                            onClick = { viewModel.navigateTo(Screen.EditNote(note.id)) },
                                            onTogglePin = { viewModel.togglePin(note) },
                                            onToggleArchive = { viewModel.toggleArchive(note) },
                                            onDelete = { viewModel.deleteNote(note) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DrawerItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    badgeCount: Int,
    accentColor: Color,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        icon = { Icon(icon, contentDescription = label) },
        label = { Text(label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
        selected = isSelected,
        onClick = onClick,
        badge = {
            if (badgeCount > 0) {
                Badge(containerColor = accentColor) {
                    Text(badgeCount.toString(), color = Color.White)
                }
            }
        },
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = accentColor.copy(alpha = 0.15f),
            selectedIconColor = accentColor,
            selectedTextColor = accentColor
        ),
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NoteItemCard(
    note: Note,
    themeMode: String,
    isDark: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleArchive: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = CustomThemes.getNoteCardModifier(themeMode, isDark)
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = { menuExpanded = true }
            )
            .testTag("note_card_${note.id}")
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = note.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row {
                    if (note.isPinned) {
                        Icon(
                            Icons.Default.PushPin,
                            contentDescription = "Pinned",
                            tint = accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    
                    if (note.isSynced) {
                        Icon(
                            Icons.Default.CloudDone,
                            contentDescription = "Synced",
                            tint = Color.Green,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            Icons.Default.CloudOff,
                            contentDescription = "Unsynced",
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.size(24.dp).testTag("note_card_menu_${note.id}")
                        ) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menu", modifier = Modifier.size(16.dp))
                        }

                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(if (note.isPinned) stringResource(R.string.unpin_note) else stringResource(R.string.pin_note)) },
                                leadingIcon = { Icon(Icons.Default.PushPin, contentDescription = "Pin") },
                                onClick = {
                                    onTogglePin()
                                    menuExpanded = false
                                }
                            )

                            DropdownMenuItem(
                                text = { Text(if (note.isArchived) stringResource(R.string.unarchive_note) else stringResource(R.string.archive_note)) },
                                leadingIcon = { Icon(Icons.Default.Archive, contentDescription = "Archive") },
                                onClick = {
                                    onToggleArchive()
                                    menuExpanded = false
                                }
                            )

                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.delete_button)) },
                                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red) },
                                onClick = {
                                    onDelete()
                                    menuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Body Snippet
            Text(
                text = note.content,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Footer with Category chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(accentColor.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    val localizedCat = when (note.category) {
                        "All" -> stringResource(R.string.category_all)
                        "Personal" -> stringResource(R.string.category_personal)
                        "Work" -> stringResource(R.string.category_work)
                        "Ideas" -> stringResource(R.string.category_ideas)
                        else -> note.category
                    }
                    Text(
                        text = localizedCat,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }

                // Friendly date formatter snippet
                val date = java.text.SimpleDateFormat("yyyy/MM/dd HH:mm", java.util.Locale.getDefault())
                    .format(java.util.Date(note.updatedAt))
                Text(
                    text = date,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}
