package com.nytc.app.feature.diary

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nytc.app.R

@Composable
fun DiaryScreen(body: String?, onBodyChange: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(stringResource(R.string.diary_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        if (body == null) {
            Text(stringResource(R.string.empty_diary))
        } else {
            OutlinedTextField(
                value = body,
                onValueChange = onBodyChange,
                modifier = Modifier.fillMaxSize(),
                label = { Text(stringResource(R.string.diary_text)) },
                minLines = 12,
            )
        }
    }
}
