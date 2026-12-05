package com.thinkdifferent.converse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.thinkdifferent.converse.ui.components.InputSection
import com.thinkdifferent.converse.ui.components.NavDrawer
import com.thinkdifferent.converse.ui.components.TopNavBar
import com.thinkdifferent.converse.ui.navigation.NavGraph
import com.thinkdifferent.converse.ui.navigation.Screen
import com.thinkdifferent.converse.ui.theme.ConverseTheme
import com.thinkdifferent.converse.ui.viewmodel.ConversationViewModel
import com.thinkdifferent.converse.ui.viewmodel.LanguageViewModel
import com.thinkdifferent.converse.ui.viewmodel.TranslationViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ConverseTheme {
                ConverseApp()
            }
        }
    }
}

@Composable
fun ConverseApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val drawerState = rememberDrawerState(
        initialValue = DrawerValue.Closed
    )
    val scope = rememberCoroutineScope()
    val languageViewModel: LanguageViewModel = viewModel()
    val conversationViewModel: ConversationViewModel = viewModel()
    val translationViewModel: TranslationViewModel = viewModel()
    val languageState by languageViewModel.state.collectAsState()
    val conversationVersion by conversationViewModel.conversationVersion.collectAsState()
    val translationState by translationViewModel.state.collectAsState()
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var selectionResetKey by remember { mutableIntStateOf(0) }
    val home = currentRoute == Screen.Home.route
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            NavDrawer(
                currentRoute = currentRoute,
                onNavigate = {
                    route ->
                    scope.launch {
                        drawerState.close()
                    }
                    navController.navigate(route) {
                        popUpTo(
                            navController.graph.startDestinationId
                        )
                        launchSingleTop = true
                    }
                }
            )
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { selectionResetKey++ }
                )
        ) {
            Scaffold(
                topBar = {
                    TopNavBar(
                        languageViewModel = languageViewModel,
                        currentRoute = currentRoute,
                        onMenuClick = {
                            scope.launch {
                                drawerState.open()
                            }
                        },
                        onNewConversationClick = {
                            scope.launch {
                                conversationViewModel.startNewConversation()
                            }
                        },
                        onDeleteClick = {
                            showClearHistoryDialog = true
                        }
                    )
                },
                bottomBar = {
                    if (home) {
                        Column {
                            if (translationState.isBusy) {
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            }
                            translationState.errorMessage?.let { error ->
                                Text(
                                    text = error,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            InputSection(
                                resetKey = conversationVersion,
                                isBusy = translationState.isBusy,
                                onSend = { text ->
                                    scope.launch {
                                        val translated = translationViewModel.translate(
                                            text = text,
                                            source = languageState.source,
                                            target = languageState.target
                                        )
                                        if (translated != null) {
                                            conversationViewModel.send(
                                                input = text,
                                                source = languageState.source,
                                                target = languageState.target,
                                                translated = translated
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding)
                ) {
                    NavGraph(
                        navController = navController,
                        languageViewModel = languageViewModel,
                        conversationViewModel = conversationViewModel,
                        translationState = translationState,
                        selectionResetKey = selectionResetKey,
                        onClearSelection = { selectionResetKey++ },
                        onLanguageSettingsSaved = { source, target ->
                            languageViewModel.select(source, target)
                            scope.launch {
                                if (translationViewModel.prepare(source, target)) {
                                    languageViewModel.update(source, target)
                                    conversationViewModel.startNewConversation()
                                }
                            }
                        },
                        onConversationSelected = { conversationId ->
                            scope.launch {
                                val latestMessage =
                                    conversationViewModel.openConversation(conversationId)
                                latestMessage?.let { message ->
                                    languageViewModel.update(message.source, message.target)
                                }
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(navController.graph.startDestinationId)
                                    launchSingleTop = true
                                }
                            }
                        }
                    )
                }
            }

            if (showClearHistoryDialog) {
                AlertDialog(
                    onDismissRequest = { showClearHistoryDialog = false },
                    title = { Text("Clear conversation history?") },
                    text = { Text("All saved conversations and messages will be permanently deleted.") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                conversationViewModel.deleteAllConversations()
                                showClearHistoryDialog = false
                            }
                        ) {
                            Text("Delete all")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showClearHistoryDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}