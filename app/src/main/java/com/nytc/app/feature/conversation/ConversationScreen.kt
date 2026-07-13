package com.nytc.app.feature.conversation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nytc.app.R
import com.nytc.app.domain.session.ConversationMessage
import com.nytc.app.domain.session.MessageAuthor

@Composable
fun ConversationScreen(
    messages: List<ConversationMessage>,
    isWorking: Boolean,
    canSend: Boolean,
    canFinish: Boolean,
    onSend: (String) -> Unit,
    onFinish: () -> Unit,
) {
    var input by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages, key = { it.id }) { message ->
                val user = message.author == MessageAuthor.USER
                Box(Modifier.fillMaxWidth(), contentAlignment = if (user) Alignment.CenterEnd else Alignment.CenterStart) {
                    Text(
                        text = message.text,
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .background(if (user) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                            .padding(12.dp),
                    )
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f).testTag("messageField"),
                label = { Text(stringResource(R.string.message_label)) },
                enabled = canSend && !isWorking,
            )
            IconButton(
                enabled = input.isNotBlank() && canSend && !isWorking,
                onClick = { onSend(input); input = "" },
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = stringResource(R.string.send))
            }
        }
        if (canFinish) {
            TextButton(onClick = onFinish, enabled = !isWorking, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(R.string.prepare_diary))
            }
        }
    }
}
