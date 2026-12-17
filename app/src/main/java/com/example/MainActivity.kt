package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.MarkChatUnread
import androidx.compose.material.icons.outlined.Sos
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.localization.SafeCheckStringsProvider
import com.example.ui.components.SafeCheckHeader
import com.example.ui.screens.CallKycTabScreen
import com.example.ui.screens.EditProfileDialog
import com.example.ui.screens.MessageTabScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ScannerTabScreen
import com.example.ui.screens.SosHistoryTabScreen
import com.example.ui.theme.DarkSlate
import com.example.ui.theme.DeepOrange
import com.example.ui.theme.GentlePeach
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SafeCheckTheme
import com.example.ui.theme.SafeOrange
import com.example.ui.theme.WarmCream
import com.example.viewmodel.SafeCheckTab
import com.example.viewmodel.SafeCheckViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        setContent {
            SafeCheckTheme {
                SafeCheckApp()
            }
        }
    }
}

private data class NavTabItem(
    val tab: SafeCheckTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun SafeCheckApp(
    viewModel: SafeCheckViewModel = viewModel()
) {
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val recentLogs by viewModel.recentLogs.collectAsStateWithLifecycle()

    val strings = SafeCheckStringsProvider.get(userProfile.language)

    if (!uiState.isProfileLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WarmCream),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = SafeOrange)
        }
        return
    }

    if (!userProfile.isOnboarded) {
        OnboardingScreen(
            currentLanguage = userProfile.language,
            strings = strings,
            onLanguageSelected = { viewModel.setLanguage(it) },
            onComplete = { name, mobile ->
                viewModel.saveUserProfile(name, mobile)
            }
        )
        return
    }

    // Return to main Scanner tab on back press when on secondary tabs
    BackHandler(enabled = uiState.activeTab != SafeCheckTab.SCANNER) {
        viewModel.selectTab(SafeCheckTab.SCANNER)
    }

    val navItems = listOf(
        NavTabItem(
            tab = SafeCheckTab.SCANNER,
            label = strings.tabScanner,
            selectedIcon = Icons.Rounded.DocumentScanner,
            unselectedIcon = Icons.Outlined.DocumentScanner,
            testTag = "nav_tab_scanner"
        ),
        NavTabItem(
            tab = SafeCheckTab.MESSAGES,
            label = strings.tabMessage,
            selectedIcon = Icons.Rounded.MarkChatUnread,
            unselectedIcon = Icons.Outlined.MarkChatUnread,
            testTag = "nav_tab_messages"
        ),
        NavTabItem(
            tab = SafeCheckTab.CALL_KYC,
            label = strings.tabCall,
            selectedIcon = Icons.Rounded.Call,
            unselectedIcon = Icons.Outlined.Call,
            testTag = "nav_tab_call"
        ),
        NavTabItem(
            tab = SafeCheckTab.SOS_HISTORY,
            label = strings.tabSosHistory,
            selectedIcon = Icons.Rounded.Sos,
            unselectedIcon = Icons.Outlined.Sos,
            testTag = "nav_tab_sos"
        )
    )

    if (uiState.showEditProfileDialog) {
        EditProfileDialog(
            initialName = userProfile.name,
            initialMobile = userProfile.mobileNumber,
            strings = strings,
            onDismiss = { viewModel.setShowEditProfileDialog(false) },
            onSave = { name, mobile -> viewModel.saveUserProfile(name, mobile) }
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            containerColor = WarmCream,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SafeCheckHeader(
                    userProfile = userProfile,
                    strings = strings,
                    onLanguageSelected = { viewModel.setLanguage(it) },
                    onEditProfileClick = { viewModel.setShowEditProfileDialog(true) }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = PureWhite,
                        tonalElevation = 4.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navItems.forEach { item ->
                            val selected = uiState.activeTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = DeepOrange,
                                    selectedTextColor = DeepOrange,
                                    indicatorColor = GentlePeach,
                                    unselectedIconColor = MutedSlate,
                                    unselectedTextColor = MutedSlate
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = PureWhite,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navItems.forEach { item ->
                            val selected = uiState.activeTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = DeepOrange,
                                    selectedTextColor = DeepOrange,
                                    indicatorColor = GentlePeach,
                                    unselectedIconColor = MutedSlate,
                                    unselectedTextColor = MutedSlate
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxSize()
                    ) {
                        when (uiState.activeTab) {
                            SafeCheckTab.SCANNER -> ScannerTabScreen(
                                uiState = uiState,
                                strings = strings,
                                onImageSelected = { uri, fromCamera ->
                                    viewModel.scanImageUri(uri, fromCamera)
                                }
                            )

                            SafeCheckTab.MESSAGES -> MessageTabScreen(
                                uiState = uiState,
                                strings = strings,
                                onMessageChange = { viewModel.updateMessageInput(it) },
                                onAnalyzeMessage = { viewModel.analyzeMessageText() },
                                onClearMessage = { viewModel.clearMessageInput() },
                                onScreenCaptureStarted = { viewModel.markScreenCaptureStarted() },
                                onScreenCaptureDenied = { viewModel.markScreenCaptureDenied() },
                                onFallbackScreenUriPicked = { viewModel.processLiveScreenUri(it) }
                            )

                            SafeCheckTab.CALL_KYC -> CallKycTabScreen(
                                uiState = uiState,
                                currentLanguage = userProfile.language,
                                strings = strings,
                                onPhoneNumberChange = { viewModel.updatePhoneNumberInput(it) },
                                onCheckPhoneNumber = { viewModel.checkPhoneNumber() },
                                onAudioPicked = { viewModel.loadCallAudioUri(it) },
                                onToggleAudioPlayback = { viewModel.toggleAudioPlayback() },
                                onTranscriptChange = { viewModel.updateVoiceTranscriptInput(it) },
                                onListeningStateChange = { listening, note ->
                                    viewModel.setListeningVoice(listening, note)
                                },
                                onLiveTranscriptReceived = { transcript, autoAnalyze ->
                                    viewModel.onLiveVoiceTranscriptReceived(transcript, autoAnalyze)
                                },
                                onAnalyzeTranscript = { viewModel.analyzeCallTranscript() }
                            )

                            SafeCheckTab.SOS_HISTORY -> SosHistoryTabScreen(
                                recentLogs = recentLogs,
                                strings = strings,
                                onDeleteLog = { viewModel.deleteLog(it) },
                                onClearAllLogs = { viewModel.clearAllLogs() }
                            )
                        }
                    }
                }
            }
        }
    }
}
