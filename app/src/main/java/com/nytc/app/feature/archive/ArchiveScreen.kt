package com.nytc.app.feature.archive

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nytc.app.R
import com.nytc.app.data.JournalEntry

@Composable
fun ArchiveScreen(entries: List<JournalEntry>, onEntryClick: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(stringResource(R.string.archive_heading), style = MaterialTheme.typography.headlineMedium)
        if (entries.isEmpty()) {
            Text(stringResource(R.string.empty_archive), modifier = Modifier.padding(top = 24.dp))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(entries, key = { it.id }) { entry ->
                    ListItem(
                        headlineContent = { Text(entry.body, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.clickable { onEntryClick(entry.id) },
                    )
                }
            }
        }
    }
}
