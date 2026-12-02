package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SessionManager
import com.example.data.model.BrainAssessmentResponse
import com.example.data.model.ClinicalQuizData
import com.example.data.model.HistoryItem
import com.example.data.model.QuizAssessmentResponse
import com.example.data.model.SpecialistPlace
import com.example.data.model.SpiralAssessmentResponse
import com.example.data.model.UnifiedRiskScoreResponse
import com.example.data.model.UserProfile
import com.example.data.model.VoiceAssessmentResponse
import com.example.data.remote.NeuroSenseApiClient
import com.example.data.repository.ApiResult
import com.example.data.repository.NeuroSenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

enum class AppScreen {
    WELCOME,
    LOGIN,
    REGISTER,
    FORGOT_PASSWORD,
    PRIVACY_DISCLAIMER,
    MAIN_TABS,
    QUIZ_WIZARD,
    QUIZ_RESULT,
    THANK_YOU,
    SPIRAL_TEST,
    SPIRAL_RESULT,
    VOICE_TEST,
    VOICE_RESULT,
    BRAIN_TEST,
    BRAIN_RESULT
}

enum class MainTab {
    HOME,
    ASSESS,
    HISTORY,
    PROGRESS,
    PROFILE
}

data class NeuroSenseUiState(
    val currentScreen: AppScreen = AppScreen.WELCOME,
    val selectedTab: MainTab = MainTab.HOME,
    val isAuthenticated: Boolean = false,
    val userProfile: UserProfile? = null,
    val apiBaseUrl: String = SessionManager.DEFAULT_BASE_URL,
    val useDemoFallback: Boolean = true,
    val isUsingDemoConnection: Boolean = false,
    val isLoading: Boolean = false,
    val loadingStatusMessage: String = "Processing...",
    val errorMessage: String? = null,
    val successBannerMessage: String? = null,

    // Forgot Password state
    val resetEmailSent: Boolean = false,
    val prefilledResetUid: String = "",
    val prefilledResetToken: String = "",

    // 20-Question Clinical Quiz Wizard state
    val quizSection: Int = 1, // 1..5
    val quizAnswers: Map<String, Int> = emptyMap(),
    val latestQuizResult: QuizAssessmentResponse? = null,

    // Spiral, Voice, Brain results
    val latestSpiralResult: SpiralAssessmentResponse? = null,
    val latestVoiceResult: VoiceAssessmentResponse? = null,
    val latestBrainResult: BrainAssessmentResponse? = null,

    // Unified Risk Score & History
    val riskScore: UnifiedRiskScoreResponse? = null,
    val historyItems: List<HistoryItem> = emptyList(),
    val selectedHistoryFilter: String = "All",
    val selectedHistoryDetail: HistoryItem? = null,

    // Nearby Specialists Locator Map
    val userLat: Double = 19.9975,
    val userLon: Double = 73.7898,
    val locationLabel: String = "Current GPS Coordinates",
    val nearbySpecialists: List<SpecialistPlace> = emptyList(),
    val isLoadingSpecialists: Boolean = false,
    val selectedSpecialist: SpecialistPlace? = null
)

class NeuroSenseViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application)
    private val apiClient = NeuroSenseApiClient(
        sessionManager = sessionManager,
        onAuthExpired = {
            viewModelScope.launch {
                _uiState.update {
                    it.copy(
                        isAuthenticated = false,
                        currentScreen = AppScreen.LOGIN,
                        errorMessage = "Session expired. Please sign in again."
                    )
                }
            }
        }
    )
    val repository = NeuroSenseRepository(application, sessionManager, apiClient)

    private val _uiState = MutableStateFlow(NeuroSenseUiState())
    val uiState: StateFlow<NeuroSenseUiState> = _uiState.asStateFlow()

    private val backStack = ArrayDeque<AppScreen>()

    init {
        viewModelScope.launch {
            sessionManager.initializeCache()
            val token = sessionManager.cachedAccessToken
            val baseUrl = sessionManager.cachedBaseUrl
            val demoMode = sessionManager.cachedDemoFallback
            _uiState.update {
                it.copy(
                    apiBaseUrl = baseUrl,
                    useDemoFallback = demoMode,
                    isAuthenticated = !token.isNullOrBlank(),
                    currentScreen = if (!token.isNullOrBlank()) AppScreen.MAIN_TABS else AppScreen.WELCOME
                )
            }
            if (!token.isNullOrBlank()) {
                refreshDashboardData()
            } else {
                // Pre-load risk & history for guest overview or quick preview
                refreshDashboardData()
            }
        }

        viewModelScope.launch {
            sessionManager.userProfileFlow.collect { profile ->
                if (profile != null) {
                    _uiState.update { it.copy(userProfile = profile) }
                }
            }
        }
    }

    fun navigateTo(screen: AppScreen, recordBackStack: Boolean = true) {
        _uiState.update { current ->
            if (recordBackStack && current.currentScreen != screen) {
                backStack.addLast(current.currentScreen)
            }
            current.copy(
                currentScreen = screen,
                errorMessage = null,
                successBannerMessage = null
            )
        }
    }

    fun navigateBack(): Boolean {
        val current = _uiState.value.currentScreen
        if (current == AppScreen.MAIN_TABS) {
            if (_uiState.value.selectedTab != MainTab.HOME) {
                selectTab(MainTab.HOME)
                return true
            }
            return false
        }
        val prev = if (backStack.isNotEmpty()) {
            backStack.removeLast()
        } else {
            if (_uiState.value.isAuthenticated) AppScreen.MAIN_TABS else AppScreen.WELCOME
        }
        _uiState.update {
            it.copy(currentScreen = prev, errorMessage = null, successBannerMessage = null)
        }
        return true
    }

    fun selectTab(tab: MainTab) {
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.MAIN_TABS,
                selectedTab = tab,
                errorMessage = null
            )
        }
        if (tab == MainTab.HOME || tab == MainTab.HISTORY || tab == MainTab.PROGRESS) {
            refreshDashboardData()
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successBannerMessage = null) }
    }

    fun showError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    fun updateApiBaseUrl(newUrl: String) {
        viewModelScope.launch {
            sessionManager.saveBaseUrl(newUrl)
            _uiState.update {
                it.copy(
                    apiBaseUrl = sessionManager.cachedBaseUrl,
                    successBannerMessage = "API Server URL saved: ${sessionManager.cachedBaseUrl}"
                )
            }
        }
    }

    fun toggleDemoFallback(enabled: Boolean) {
        viewModelScope.launch {
            sessionManager.setDemoFallback(enabled)
            _uiState.update { it.copy(useDemoFallback = enabled) }
        }
    }

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter both username and password.") }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, loadingStatusMessage = "Authenticating with NeuroSense...", errorMessage = null)
            }
            when (val res = repository.login(username.trim(), password)) {
                is ApiResult.Success -> {
                    backStack.clear()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            userProfile = res.data,
                            isUsingDemoConnection = res.isDemoFallback,
                            currentScreen = AppScreen.MAIN_TABS,
                            selectedTab = MainTab.HOME
                        )
                    }
                    refreshDashboardData()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun register(username: String, email: String, password: String, confirmPass: String) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "All fields are required to create an account.") }
            return
        }
        if (!email.contains("@")) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid email address.") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Password must be at least 6 characters long.") }
            return
        }
        if (password != confirmPass) {
            _uiState.update { it.copy(errorMessage = "Passwords do not match.") }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, loadingStatusMessage = "Creating your NeuroSense account...", errorMessage = null)
            }
            when (val res = repository.register(username.trim(), email.trim(), password)) {
                is ApiResult.Success -> {
                    // Auto-login right after successful registration
                    when (val loginRes = repository.login(username.trim(), password)) {
                        is ApiResult.Success -> {
                            backStack.clear()
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    isAuthenticated = true,
                                    userProfile = loginRes.data,
                                    isUsingDemoConnection = loginRes.isDemoFallback,
                                    currentScreen = AppScreen.MAIN_TABS,
                                    selectedTab = MainTab.HOME,
                                    successBannerMessage = res.data.message ?: "Account created and signed in!"
                                )
                            }
                            refreshDashboardData()
                        }
                        is ApiResult.Error -> {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    currentScreen = AppScreen.LOGIN,
                                    successBannerMessage = res.data.message ?: "Account created! Please sign in."
                                )
                            }
                        }
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun requestPasswordReset(email: String) {
        if (email.isBlank() || !email.contains("@")) {
            _uiState.update { it.copy(errorMessage = "Please enter your registered email address.") }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, loadingStatusMessage = "Sending password reset instructions...", errorMessage = null)
            }
            when (val res = repository.requestPasswordReset(email.trim())) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            resetEmailSent = true,
                            prefilledResetUid = res.data.uid ?: "",
                            prefilledResetToken = res.data.token ?: "",
                            successBannerMessage = res.data.message ?: "Reset token generated."
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun confirmPasswordReset(uid: String, token: String, newPassword: String) {
        if (uid.isBlank() || token.isBlank() || newPassword.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter UID, Reset Token, and your new password.") }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, loadingStatusMessage = "Confirming password reset...", errorMessage = null)
            }
            when (val res = repository.confirmPasswordReset(uid.trim(), token.trim(), newPassword)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            resetEmailSent = false,
                            currentScreen = AppScreen.LOGIN,
                            successBannerMessage = res.data
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun changePassword(oldPass: String, newPass: String, confirmPass: String) {
        if (oldPass.isBlank() || newPass.isBlank() || confirmPass.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please fill in all password fields.") }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, loadingStatusMessage = "Updating security credentials...", errorMessage = null)
            }
            when (val res = repository.changePassword(oldPass, newPass, confirmPass)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, successBannerMessage = res.data, errorMessage = null)
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadingStatusMessage = "Signing out & blacklisting token...") }
            repository.logout()
            backStack.clear()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isAuthenticated = false,
                    userProfile = null,
                    currentScreen = AppScreen.LOGIN,
                    selectedTab = MainTab.HOME,
                    successBannerMessage = "You have been securely logged out."
                )
            }
        }
    }

    fun refreshDashboardData() {
        viewModelScope.launch {
            val riskRes = repository.getUnifiedRiskScore()
            val historyRes = repository.getHistory()
            val profileRes = repository.getProfile()

            _uiState.update { state ->
                state.copy(
                    riskScore = (riskRes as? ApiResult.Success)?.data ?: state.riskScore,
                    historyItems = (historyRes as? ApiResult.Success)?.data ?: state.historyItems,
                    userProfile = (profileRes as? ApiResult.Success)?.data ?: state.userProfile,
                    isUsingDemoConnection = (riskRes as? ApiResult.Success)?.isDemoFallback ?: state.isUsingDemoConnection
                )
            }
        }
    }

    // Quiz Wizard Actions
    fun startNewQuiz() {
        _uiState.update {
            it.copy(
                quizSection = 1,
                quizAnswers = emptyMap(),
                errorMessage = null,
                successBannerMessage = null
            )
        }
        navigateTo(AppScreen.QUIZ_WIZARD)
    }

    fun setQuizAnswer(questionKey: String, score: Int) {
        _uiState.update { state ->
            val updated = state.quizAnswers.toMutableMap().apply { put(questionKey, score) }
            state.copy(quizAnswers = updated, errorMessage = null)
        }
    }

    fun prefillQuizPreset(healthyPreset: Boolean) {
        val map = mutableMapOf<String, Int>()
        for (i in 1..20) {
            map["q$i"] = if (healthyPreset) {
                if (i % 5 == 0) 1 else 0
            } else {
                when (i) {
                    1, 2, 3, 5, 9, 10 -> 2
                    4, 6, 7, 8, 13, 14 -> 1
                    else -> 0
                }
            }
        }
        _uiState.update { it.copy(quizAnswers = map, errorMessage = null) }
    }

    fun nextQuizSection() {
        val state = _uiState.value
        val sectionQuestions = ClinicalQuizData.questions.filter { it.section == state.quizSection }
        val unanswered = sectionQuestions.filter { !state.quizAnswers.containsKey(it.key) }
        if (unanswered.isNotEmpty()) {
            _uiState.update {
                it.copy(errorMessage = "Please answer all 4 questions in Section ${state.quizSection} before continuing.")
            }
            return
        }
        if (state.quizSection < 5) {
            _uiState.update { it.copy(quizSection = state.quizSection + 1, errorMessage = null) }
        } else {
            submitQuizAssessment()
        }
    }

    fun previousQuizSection() {
        val state = _uiState.value
        if (state.quizSection > 1) {
            _uiState.update { it.copy(quizSection = state.quizSection - 1, errorMessage = null) }
        } else {
            navigateBack()
        }
    }

    private fun submitQuizAssessment() {
        val answers = _uiState.value.quizAnswers
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    loadingStatusMessage = "Running Random Forest clinical staging model...",
                    errorMessage = null
                )
            }
            when (val res = repository.submitQuiz(answers)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            latestQuizResult = res.data,
                            currentScreen = AppScreen.QUIZ_RESULT
                        )
                    }
                    refreshDashboardData()
                    if (ClinicalQuizData.isPositiveIndication(res.data.predicted_stage)) {
                        fetchNearbySpecialists(_uiState.value.userLat, _uiState.value.userLon)
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun submitSpiralAssessment(imageFile: File, forceDemoPositive: Boolean? = null) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    loadingStatusMessage = "Validating contour & running VGG16 CNN tremor analysis...",
                    errorMessage = null
                )
            }
            when (val res = repository.submitSpiral(imageFile, forceDemoPositive)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            latestSpiralResult = res.data,
                            currentScreen = AppScreen.SPIRAL_RESULT
                        )
                    }
                    refreshDashboardData()
                    if (ClinicalQuizData.isPositiveIndication(res.data.result)) {
                        fetchNearbySpecialists(_uiState.value.userLat, _uiState.value.userLon)
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun submitVoiceAssessment(audioFile: File, forceDemoPositive: Boolean? = null) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    loadingStatusMessage = "Extracting 22-MFCC vocal biomarkers & running Random Forest...",
                    errorMessage = null
                )
            }
            when (val res = repository.submitVoice(audioFile, forceDemoPositive)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            latestVoiceResult = res.data,
                            currentScreen = AppScreen.VOICE_RESULT
                        )
                    }
                    refreshDashboardData()
                    if (ClinicalQuizData.isPositiveIndication(res.data.result)) {
                        fetchNearbySpecialists(_uiState.value.userLat, _uiState.value.userLon)
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun submitBrainAssessment(imageFile: File, forceDemoPositive: Boolean? = null) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    loadingStatusMessage = "Validating MRI contrast & running structural CNN classification...",
                    errorMessage = null
                )
            }
            when (val res = repository.submitBrain(imageFile, forceDemoPositive)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            latestBrainResult = res.data,
                            currentScreen = AppScreen.BRAIN_RESULT
                        )
                    }
                    refreshDashboardData()
                    if (ClinicalQuizData.isPositiveIndication(res.data.result)) {
                        fetchNearbySpecialists(_uiState.value.userLat, _uiState.value.userLon)
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun updateUserLocationAndFetchSpecialists(lat: Double, lon: Double, label: String = "GPS Coordinates") {
        _uiState.update { it.copy(userLat = lat, userLon = lon, locationLabel = label) }
        fetchNearbySpecialists(lat, lon)
    }

    fun fetchNearbySpecialists(lat: Double, lon: Double) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingSpecialists = true) }
            when (val res = repository.getNearbySpecialists(lat, lon)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoadingSpecialists = false,
                            nearbySpecialists = res.data,
                            selectedSpecialist = res.data.firstOrNull()
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoadingSpecialists = false) }
                }
            }
        }
    }

    fun selectSpecialist(place: SpecialistPlace) {
        _uiState.update { it.copy(selectedSpecialist = place) }
    }

    fun setHistoryFilter(filter: String) {
        _uiState.update { it.copy(selectedHistoryFilter = filter) }
    }

    fun openHistoryDetail(item: HistoryItem?) {
        _uiState.update { it.copy(selectedHistoryDetail = item) }
    }
}
