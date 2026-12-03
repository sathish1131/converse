package com.thinkdifferent.converse.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.thinkdifferent.converse.ui.components.LanguageDropdown
import com.thinkdifferent.converse.ui.state.TranslationState
import com.thinkdifferent.converse.ui.viewmodel.LanguageViewModel
import com.thinkdifferent.converse.domain.enum.Language

@Composable
fun SettingScreen(
    languageViewModel: LanguageViewModel,
    translationState: TranslationState,
    onSave: (Language, Language) -> Unit
) {
    val savedLanguageState by languageViewModel.savedState.collectAsState()
    var source by remember(savedLanguageState.source, savedLanguageState.target) {
        mutableStateOf(savedLanguageState.source)
    }
    var target by remember(savedLanguageState.source, savedLanguageState.target) {
        mutableStateOf(savedLanguageState.target)
    }
    val hasChanges = !(
        (source == savedLanguageState.source && target == savedLanguageState.target) ||
            (source == savedLanguageState.target && target == savedLanguageState.source)
        )
    Column {
        Spacer(modifier = Modifier.height(24.dp))
        LanguageDropdown(
            label = "Source Language",
            current = source,
            modifier = Modifier.fillMaxWidth(),
            enabled = !translationState.isBusy,
            onSelected = {
                source = it
            }
        )
        Spacer(modifier = Modifier.height(16.dp))
        LanguageDropdown(
            label = "Target Language",
            current = target,
            modifier = Modifier.fillMaxWidth(),
            enabled = !translationState.isBusy,
            onSelected = {
                target = it
            }
        )
        Text(
            text = "Language models are downloaded when you save a pair. An internet connection is required.",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        translationState.errorMessage?.let { error ->
            Text(
                text = error,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        if (translationState.isPreparing) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                Text(
                    text = "Preparing offline translation...",
                    modifier = Modifier.padding(start = 12.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        Button(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            enabled = hasChanges && !translationState.isBusy && source != target,
            onClick = {
                onSave(source, target)
            }
        ) {
            Text(if (translationState.isPreparing) "Preparing..." else "Save")
        }
    }
}