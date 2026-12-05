package com.thinkdifferent.converse.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.thinkdifferent.converse.ui.components.MessageCard
import com.thinkdifferent.converse.ui.viewmodel.ConversationViewModel

@Composable
fun HomeScreen(
    conversationViewModel: ConversationViewModel,
    selectionResetKey: Int,
    onClearSelection: () -> Unit
) {
    val conversationId by conversationViewModel.activeConversationId.collectAsState()
    val messages by produceState(
        initialValue = emptyList(),
        key1 = conversationId
    ) {
        value = emptyList()
        conversationViewModel.messages(conversationId).collect { value = it }
    }
    val listState = rememberLazyListState()
    val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    LaunchedEffect(messages.size, keyboardVisible) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
            val layoutInfo = listState.layoutInfo
            val lastItem = listState.layoutInfo.visibleItemsInfo
                .firstOrNull { it.index == messages.lastIndex }
            val viewportHeight = layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset
            lastItem?.let {
                listState.animateScrollToItem(
                    index = messages.lastIndex,
                    scrollOffset = it.size - viewportHeight
                )
            }
        }
    }

    if (messages.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Your conversation will appear here",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { message ->
                MessageCard(
                    message = message,
                    onAudioClick = {},
                    selectionResetKey = selectionResetKey,
                    onClearSelection = onClearSelection
                )
            }
        }
    }
}
