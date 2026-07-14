package com.nytc.app.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nytc.app.R

@Composable
fun TodayScreen(hasDraft: Boolean, onStart: () -> Unit, onOpenDiary: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.today_title),
            modifier = Modifier.testTag("todayTitle"),
            style = MaterialTheme.typography.headlineLarge,
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onStart) { Text(stringResource(R.string.start_conversation)) }
        if (hasDraft) TextButton(onClick = onOpenDiary) { Text(stringResource(R.string.open_diary)) }
    }
}
