package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SyncResult
import com.example.ui.theme.CustomThemes
import com.example.ui.viewmodel.NoteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyncScreen(viewModel: NoteViewModel) {
    val settings = viewModel.settingsManager
    var url by remember { mutableStateOf(settings.webdavUrl) }
    var username by remember { mutableStateOf(settings.webdavUsername) }
    var password by remember { mutableStateOf(settings.webdavPassword) }
    var isEnabled by remember { mutableStateOf(settings.isWebDavEnabled) }

    val syncState by viewModel.syncManager.syncStatus.collectAsState()

    val isDark = isSystemInDarkTheme()
    val themeMode = viewModel.currentThemeMode
    val accentColor = CustomThemes.getAccentColor(themeMode)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Hero Header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = accentColor.copy(alpha = 0.1f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.CloudQueue,
                    contentDescription = "Cloud",
                    tint = accentColor,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = stringResource(R.string.sync_title),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.sync_desc),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Configuration Inputs
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Enable sync switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.sync_enable),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = {
                            isEnabled = it
                            settings.isWebDavEnabled = it
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = accentColor),
                        modifier = Modifier.testTag("sync_enable_switch")
                    )
                }

                if (isEnabled) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)

                    // URL Input
                    OutlinedTextField(
                        value = url,
                        onValueChange = {
                            url = it
                            settings.webdavUrl = it
                        },
                        label = { Text(stringResource(R.string.sync_url)) },
                        placeholder = { Text("https://dav.jianguoyun.com/dav/") },
                        leadingIcon = { Icon(Icons.Default.Link, contentDescription = "URL") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("sync_url_input"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accentColor)
                    )

                    // Username Input
                    OutlinedTextField(
                        value = username,
                        onValueChange = {
                            username = it
                            settings.webdavUsername = it
                        },
                        label = { Text(stringResource(R.string.sync_username)) },
                        placeholder = { Text("email@example.com") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = "User") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("sync_username_input"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accentColor)
                    )

                    // Password Input
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            settings.webdavPassword = it
                        },
                        label = { Text(stringResource(R.string.sync_password)) },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("sync_password_input"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accentColor)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Trigger Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { viewModel.triggerCloudSync(isSandbox = false) },
                enabled = isEnabled && url.isNotEmpty() && username.isNotEmpty() && password.isNotEmpty() && syncState !is SyncResult.Running,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("sync_now_button"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor)
            ) {
                Icon(Icons.Default.Sync, contentDescription = "Sync")
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.sync_now), fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { viewModel.triggerCloudSync(isSandbox = true) },
                enabled = syncState !is SyncResult.Running,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("sync_sandbox_button"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = accentColor)
            ) {
                Icon(Icons.Default.SettingsSystemDaydream, contentDescription = "Sandbox")
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.test_webdav_sandbox), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // TERMINAL / SYNC RESULTS TERMINAL
        AnimatedVisibility(
            visible = syncState !is SyncResult.Idle,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF1E293B) else Color(0xFF0F172A)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(
                                        when (syncState) {
                                            is SyncResult.Running -> Color.Yellow
                                            is SyncResult.Success -> Color.Green
                                            is SyncResult.Error -> Color.Red
                                            else -> Color.Gray
                                        },
                                        RoundedCornerShape(4.dp)
                                    )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "CloudSync Console",
                                color = Color.White,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = { viewModel.resetSyncStatus() },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color.Gray,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    when (val state = syncState) {
                        is SyncResult.Running -> {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("[INFO] Establishing secure cloud tunnel...", color = Color.Gray, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                                Text("[INFO] Initiating SSL handshake...", color = Color.Cyan, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                                Text("[INFO] Syncing SQLite records & Markdown attachments...", color = Color.Yellow, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = accentColor,
                                    trackColor = Color.DarkGray
                                )
                            }
                        }
                        is SyncResult.Success -> {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("[INFO] Secure tunnel connection verified.", color = Color.Gray, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                                Text("[SUCCESS] Backup files synchronized perfectly.", color = Color.Green, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                                Text(state.message, color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        is SyncResult.Error -> {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("[ERROR] Network sync execution failed.", color = Color.Red, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                                Text(state.error, color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                            }
                        }
                        else -> {}
                    }
                }
            }
        }
    }
}
