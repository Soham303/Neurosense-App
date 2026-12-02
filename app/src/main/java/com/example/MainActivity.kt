package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AssessHubTabScreen
import com.example.ui.screens.BrainMriResultScreen
import com.example.ui.screens.BrainMriScreen
import com.example.ui.screens.ForgotPasswordScreen
import com.example.ui.screens.HistoryTabScreen
import com.example.ui.screens.HomeTabScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.PrivacyDisclaimerScreen
import com.example.ui.screens.ProfileTabScreen
import com.example.ui.screens.ProgressTabScreen
import com.example.ui.screens.QuizResultScreen
import com.example.ui.screens.QuizWizardScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.SpiralDrawingScreen
import com.example.ui.screens.SpiralResultScreen
import com.example.ui.screens.ThankYouScreen
import com.example.ui.screens.VoiceAnalysisScreen
import com.example.ui.screens.VoiceResultScreen
import com.example.ui.screens.WelcomeOverviewScreen
import com.example.ui.theme.BrandPurpleStart
import com.example.ui.theme.CardWhite
import com.example.ui.theme.MedicalBg
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.Slate500
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.NeuroSenseUiState
import com.example.ui.viewmodel.NeuroSenseViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: NeuroSenseViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                NeuroSenseRootApp(viewModel = viewModel, uiState = uiState)
            }
        }
    }
}

private data class NavTabItem(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val mainNavTabItems = listOf(
    NavTabItem(MainTab.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_tab_home"),
    NavTabItem(MainTab.ASSESS, "Assess", Icons.Filled.Analytics, Icons.Outlined.Analytics, "nav_tab_assess"),
    NavTabItem(MainTab.HISTORY, "History", Icons.Filled.History, Icons.Outlined.History, "nav_tab_history"),
    NavTabItem(MainTab.PROGRESS, "Progress", Icons.Filled.Timeline, Icons.Outlined.Timeline, "nav_tab_progress"),
    NavTabItem(MainTab.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_tab_profile")
)

@Composable
fun NeuroSenseRootApp(
    viewModel: NeuroSenseViewModel,
    uiState: NeuroSenseUiState
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp
        val showMainNav = uiState.currentScreen == AppScreen.MAIN_TABS

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MedicalBg,
            bottomBar = {
                if (showMainNav && !isWideScreen) {
                    NavigationBar(
                        containerColor = CardWhite,
                        tonalElevation = 6.dp
                    ) {
                        mainNavTabItems.forEach { item ->
                            val isSelected = uiState.selectedTab == item.tab
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BrandPurpleStart,
                                    selectedTextColor = BrandPurpleStart,
                                    indicatorColor = Color(0xFFF3E8FF),
                                    unselectedIconColor = Slate500,
                                    unselectedTextColor = Slate500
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
                if (showMainNav && isWideScreen) {
                    NavigationRail(
                        containerColor = CardWhite
                    ) {
                        mainNavTabItems.forEach { item ->
                            val isSelected = uiState.selectedTab == item.tab
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (uiState.currentScreen) {
                        AppScreen.WELCOME -> WelcomeOverviewScreen(
                            uiState = uiState,
                            onNavigateLogin = { viewModel.navigateTo(AppScreen.LOGIN) },
                            onNavigateRegister = { viewModel.navigateTo(AppScreen.REGISTER) },
                            onNavigateDisclaimer = { viewModel.navigateTo(AppScreen.PRIVACY_DISCLAIMER) },
                            onQuickDemoSignIn = {
                                viewModel.toggleDemoFallback(true)
                                viewModel.login("alex_mercer", "NeuroSense2026!")
                            }
                        )

                        AppScreen.LOGIN -> LoginScreen(
                            uiState = uiState,
                            onLogin = { user, pass -> viewModel.login(user, pass) },
                            onNavigateRegister = { viewModel.navigateTo(AppScreen.REGISTER) },
                            onNavigateForgotPassword = { viewModel.navigateTo(AppScreen.FORGOT_PASSWORD) },
                            onNavigateBack = { viewModel.navigateBack() },
                            onUpdateBaseUrl = { viewModel.updateApiBaseUrl(it) },
                            onToggleDemoMode = { viewModel.toggleDemoFallback(it) },
                            onClearMessages = { viewModel.clearMessages() }
                        )

                        AppScreen.REGISTER -> RegisterScreen(
                            uiState = uiState,
                            onRegister = { u, e, p, c -> viewModel.register(u, e, p, c) },
                            onNavigateLogin = { viewModel.navigateTo(AppScreen.LOGIN) },
                            onNavigateBack = { viewModel.navigateBack() },
                            onClearMessages = { viewModel.clearMessages() }
                        )

                        AppScreen.FORGOT_PASSWORD -> ForgotPasswordScreen(
                            uiState = uiState,
                            onRequestReset = { viewModel.requestPasswordReset(it) },
                            onConfirmReset = { uid, token, newPass ->
                                viewModel.confirmPasswordReset(uid, token, newPass)
                            },
                            onNavigateBack = { viewModel.navigateBack() },
                            onClearMessages = { viewModel.clearMessages() }
                        )

                        AppScreen.PRIVACY_DISCLAIMER -> PrivacyDisclaimerScreen(
                            onNavigateBack = { viewModel.navigateBack() }
                        )

                        AppScreen.MAIN_TABS -> {
                            when (uiState.selectedTab) {
                                MainTab.HOME -> HomeTabScreen(
                                    uiState = uiState,
                                    onStartQuiz = { viewModel.startNewQuiz() },
                                    onStartSpiral = { viewModel.navigateTo(AppScreen.SPIRAL_TEST) },
                                    onStartVoice = { viewModel.navigateTo(AppScreen.VOICE_TEST) },
                                    onStartBrain = { viewModel.navigateTo(AppScreen.BRAIN_TEST) },
                                    onRefresh = { viewModel.refreshDashboardData() }
                                )

                                MainTab.ASSESS -> AssessHubTabScreen(
                                    onStartQuiz = { viewModel.startNewQuiz() },
                                    onStartSpiral = { viewModel.navigateTo(AppScreen.SPIRAL_TEST) },
                                    onStartVoice = { viewModel.navigateTo(AppScreen.VOICE_TEST) },
                                    onStartBrain = { viewModel.navigateTo(AppScreen.BRAIN_TEST) }
                                )

                                MainTab.HISTORY -> HistoryTabScreen(
                                    uiState = uiState,
                                    onSelectFilter = { viewModel.setHistoryFilter(it) },
                                    onSelectHistoryItem = { viewModel.openHistoryDetail(it) },
                                    onRefresh = { viewModel.refreshDashboardData() }
                                )

                                MainTab.PROGRESS -> ProgressTabScreen(
                                    uiState = uiState,
                                    onStartQuiz = { viewModel.startNewQuiz() },
                                    onModalityClick = { key ->
                                        when (key) {
                                            "quiz" -> viewModel.startNewQuiz()
                                            "spiral" -> viewModel.navigateTo(AppScreen.SPIRAL_TEST)
                                            "voice" -> viewModel.navigateTo(AppScreen.VOICE_TEST)
                                            "brain" -> viewModel.navigateTo(AppScreen.BRAIN_TEST)
                                        }
                                    }
                                )

                                MainTab.PROFILE -> ProfileTabScreen(
                                    uiState = uiState,
                                    onNavigateTab = { viewModel.selectTab(it) },
                                    onStartQuiz = { viewModel.startNewQuiz() },
                                    onChangePassword = { o, n, c -> viewModel.changePassword(o, n, c) },
                                    onUpdateApiBaseUrl = { viewModel.updateApiBaseUrl(it) },
                                    onToggleDemoMode = { viewModel.toggleDemoFallback(it) },
                                    onOpenPrivacyDisclaimer = { viewModel.navigateTo(AppScreen.PRIVACY_DISCLAIMER) },
                                    onLogout = { viewModel.logout() },
                                    onClearMessages = { viewModel.clearMessages() }
                                )
                            }
                        }

                        AppScreen.QUIZ_WIZARD -> QuizWizardScreen(
                            uiState = uiState,
                            onAnswerSelected = { key, score -> viewModel.setQuizAnswer(key, score) },
                            onNextSection = { viewModel.nextQuizSection() },
                            onPreviousSection = { viewModel.previousQuizSection() },
                            onPrefillPreset = { healthy -> viewModel.prefillQuizPreset(healthy) },
                            onClearMessages = { viewModel.clearMessages() }
                        )

                        AppScreen.QUIZ_RESULT -> QuizResultScreen(
                            uiState = uiState,
                            onAllDoneClick = { viewModel.navigateTo(AppScreen.THANK_YOU) },
                            onRetakeQuiz = { viewModel.startNewQuiz() },
                            onLocationUpdated = { lat, lon, label ->
                                viewModel.updateUserLocationAndFetchSpecialists(lat, lon, label)
                            },
                            onSelectSpecialist = { viewModel.selectSpecialist(it) },
                            onNavigateBack = { viewModel.selectTab(MainTab.HOME) }
                        )

                        AppScreen.THANK_YOU -> ThankYouScreen(
                            onGoBackHome = { viewModel.selectTab(MainTab.HOME) }
                        )

                        AppScreen.SPIRAL_TEST -> SpiralDrawingScreen(
                            uiState = uiState,
                            onAnalyzeSpiral = { file, demoFlag ->
                                viewModel.submitSpiralAssessment(file, demoFlag)
                            },
                            onNavigateBack = { viewModel.navigateBack() },
                            onClearMessages = { viewModel.clearMessages() },
                            onShowError = { viewModel.showError(it) }
                        )

                        AppScreen.SPIRAL_RESULT -> SpiralResultScreen(
                            uiState = uiState,
                            onTestAgain = { viewModel.navigateTo(AppScreen.SPIRAL_TEST, recordBackStack = false) },
                            onLocationUpdated = { lat, lon, label ->
                                viewModel.updateUserLocationAndFetchSpecialists(lat, lon, label)
                            },
                            onSelectSpecialist = { viewModel.selectSpecialist(it) },
                            onNavigateBack = { viewModel.selectTab(MainTab.HOME) }
                        )

                        AppScreen.VOICE_TEST -> VoiceAnalysisScreen(
                            uiState = uiState,
                            onAnalyzeVoice = { file, demoFlag ->
                                viewModel.submitVoiceAssessment(file, demoFlag)
                            },
                            onNavigateBack = { viewModel.navigateBack() },
                            onClearMessages = { viewModel.clearMessages() },
                            onShowError = { viewModel.showError(it) }
                        )

                        AppScreen.VOICE_RESULT -> VoiceResultScreen(
                            uiState = uiState,
                            onTestAgain = { viewModel.navigateTo(AppScreen.VOICE_TEST, recordBackStack = false) },
                            onLocationUpdated = { lat, lon, label ->
                                viewModel.updateUserLocationAndFetchSpecialists(lat, lon, label)
                            },
                            onSelectSpecialist = { viewModel.selectSpecialist(it) },
                            onNavigateBack = { viewModel.selectTab(MainTab.HOME) }
                        )

                        AppScreen.BRAIN_TEST -> BrainMriScreen(
                            uiState = uiState,
                            onAnalyzeBrain = { file, demoFlag ->
                                viewModel.submitBrainAssessment(file, demoFlag)
                            },
                            onNavigateBack = { viewModel.navigateBack() },
                            onClearMessages = { viewModel.clearMessages() },
                            onShowError = { viewModel.showError(it) }
                        )

                        AppScreen.BRAIN_RESULT -> BrainMriResultScreen(
                            uiState = uiState,
                            onUploadNewScan = { viewModel.navigateTo(AppScreen.BRAIN_TEST, recordBackStack = false) },
                            onLocationUpdated = { lat, lon, label ->
                                viewModel.updateUserLocationAndFetchSpecialists(lat, lon, label)
                            },
                            onSelectSpecialist = { viewModel.selectSpecialist(it) },
                            onNavigateBack = { viewModel.selectTab(MainTab.HOME) }
                        )
                    }
                }
            }
        }
    }
}
