package com.nytc.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nytc.app.R
import com.nytc.app.feature.archive.ArchiveScreen
import com.nytc.app.feature.conversation.ConversationScreen
import com.nytc.app.feature.diary.DiaryScreen
import com.nytc.app.feature.settings.SettingsScreen
import com.nytc.app.domain.session.MessageAuthor
import com.nytc.app.domain.session.SessionPhase
import com.nytc.app.feature.today.TodayScreen

private enum class Destination(@param:StringRes val label: Int, val icon: ImageVector) {
    TODAY(R.string.today_title, Icons.Default.Home),
    CONVERSATION(R.string.conversation_title, Icons.AutoMirrored.Filled.Chat),
    DIARY(R.string.diary_title, Icons.Default.Edit),
    ARCHIVE(R.string.archive_title, Icons.Default.Book),
    SETTINGS(R.string.settings_title, Icons.Default.Settings),
}

@Composable
fun NytcApp(viewModel: NytcViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var destination by rememberSaveable { mutableStateOf(Destination.TODAY) }
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.error) {
        state.error?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.dismissError()
        }
    }
    val currentLocaleTag = LocalLocale.current.toLanguageTag()
    val activeSession = state.session
    val sessionOpen = activeSession != null && activeSession.phase != SessionPhase.COMPLETE
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                Destination.entries.forEach { item ->
                    val label = stringResource(item.label)
                    NavigationBarItem(
                        selected = destination == item,
                        modifier = Modifier.testTag("nav_" + item.name),
                        onClick = { destination = item },
                        icon = { Icon(item.icon, contentDescription = label) },
                        label = { Text(label) },
                    )
                }
            }
        },
    ) { padding ->
        Surface(modifier = Modifier.padding(padding)) {
            when (destination) {
                Destination.TODAY -> TodayScreen(
                    hasDraft = state.activeEntry != null,
                    onStart = {
                        viewModel.startSession(currentLocaleTag)
                        destination = Destination.CONVERSATION
                    },
                    onOpenDiary = { destination = Destination.DIARY },
                )
                Destination.CONVERSATION -> ConversationScreen(
                    messages = activeSession?.messages.orEmpty(),
                    isWorking = state.isWorking,
                    canSend = sessionOpen,
                    canFinish = activeSession?.messages.orEmpty().any { it.author == MessageAuthor.USER } && sessionOpen,
                    onSend = viewModel::sendMessage,
                    onFinish = {
                        viewModel.finishSession()
                        destination = Destination.DIARY
                    },
                )
                Destination.DIARY -> DiaryScreen(
                    body = state.activeEntry?.body,
                    onBodyChange = viewModel::updateDiary,
                )
                Destination.ARCHIVE -> ArchiveScreen(state.entries) { id ->
                    viewModel.openEntry(id)
                    destination = Destination.DIARY
                }
                Destination.SETTINGS -> SettingsScreen(
                    contextSummary = if (state.context.hasClues) {
                        state.context.settingsSummary(currentLocaleTag)
                    } else {
                        stringResource(R.string.context_not_imported)
                    },
                    onImportSampleContext = viewModel::importSampleContext,
                )
            }
        }
    }
}
