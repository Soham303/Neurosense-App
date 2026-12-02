package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GradientButton
import com.example.ui.components.MedicalDisclaimerCard
import com.example.ui.components.StatusBannerAlert
import com.example.ui.theme.AuthIndigoGradient
import com.example.ui.theme.AuthIndigoStart
import com.example.ui.theme.BrandPurpleEnd
import com.example.ui.theme.BrandPurpleStart
import com.example.ui.theme.CardWhite
import com.example.ui.theme.ClinicalBlue
import com.example.ui.theme.ClinicalCyan
import com.example.ui.theme.ClinicalPurple
import com.example.ui.theme.MedicalBg
import com.example.ui.theme.PrimaryBrandGradient
import com.example.ui.theme.QuizAmberGradient
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.SubmitGreenTealGradient
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.NeuroSenseUiState

@Composable
fun WelcomeOverviewScreen(
    uiState: NeuroSenseUiState,
    onNavigateLogin: () -> Unit,
    onNavigateRegister: () -> Unit,
    onNavigateDisclaimer: () -> Unit,
    onQuickDemoSignIn: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedicalBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 600.dp)) {
            // Hero Banner Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("welcome_hero_card"),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PrimaryBrandGradient)
                        .padding(24.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Psychology,
                                        contentDescription = "NeuroSense Logo",
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "NeuroSense",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Neurological Screening & Biomarker AI",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = "Early Parkinson's Disease Detection System",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Perform non-invasive preliminary screening across clinical symptom staging, spiral drawing tremor analysis, vocal MFCC biomarkers, and structural Brain MRI scans.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.92f)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Quick Stats Pill Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.16f))
                                .padding(vertical = 10.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatPillItem(value = "94%", label = "Accuracy Rate")
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(26.dp)
                                    .background(Color.White.copy(alpha = 0.3f))
                            )
                            StatPillItem(value = "5 min", label = "Assessment Time")
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(26.dp)
                                    .background(Color.White.copy(alpha = 0.3f))
                            )
                            StatPillItem(value = "4-in-1", label = "Multi-Modal AI")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Primary Auth Actions
            GradientButton(
                text = "Sign In to Your Account",
                gradient = AuthIndigoGradient,
                onClick = onNavigateLogin,
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Default.Lock,
                testTag = "welcome_sign_in_btn"
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onNavigateRegister,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("welcome_register_btn"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, BrandPurpleStart)
                ) {
                    Text(
                        text = "Create Account",
                        color = BrandPurpleStart,
                        fontWeight = FontWeight.Bold
                    )
                }

                GradientButton(
                    text = "Instant Demo Preview",
                    gradient = QuizAmberGradient,
                    onClick = onQuickDemoSignIn,
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Bolt,
                    testTag = "welcome_instant_demo_btn"
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 4 Diagnostic Modalities Preview
            Text(
                text = "Four Clinical Screening Modalities",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))

            val modalities = listOf(
                Triple("20-Question Clinical Quiz", "Random Forest staging model evaluating motor & non-motor symptoms (No PD through Stage 5).", Icons.Default.Quiz),
                Triple("Spiral Drawing Tremor Analysis", "VGG16 CNN + OpenCV contour & radial variance evaluation for kinetic hand tremor.", Icons.Default.Draw),
                Triple("Voice / Speech Biomarkers", "22-MFCC acoustic feature extraction (F0, Jitter, Shimmer, HNR/NHR) via Random Forest.", Icons.Default.GraphicEq),
                Triple("Brain MRI Scan Analysis", "Custom structural CNN evaluating substantia nigra & basal ganglia density.", Icons.Default.Memory)
            )

            modalities.forEach { (title, desc, icon) ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF3E8FF),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = BrandPurpleStart,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Slate500,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Medical Disclaimer & Privacy Link
            MedicalDisclaimerCard()

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onNavigateDisclaimer,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .testTag("welcome_privacy_link")
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = BrandPurpleStart,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Privacy Policy & Clinical Compliance Details",
                    color = BrandPurpleStart,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun StatPillItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 11.sp
        )
    }
}

@Composable
fun LoginScreen(
    uiState: NeuroSenseUiState,
    onLogin: (String, String) -> Unit,
    onNavigateRegister: () -> Unit,
    onNavigateForgotPassword: () -> Unit,
    onNavigateBack: () -> Unit,
    onUpdateBaseUrl: (String) -> Unit,
    onToggleDemoMode: (Boolean) -> Unit,
    onClearMessages: () -> Unit
) {
    BackHandler { onNavigateBack() }

    var username by remember { mutableStateOf("alex_mercer") }
    var password by remember { mutableStateOf("NeuroSense2026!") }
    var showPassword by remember { mutableStateOf(false) }
    var showServerSettings by remember { mutableStateOf(false) }
    var serverUrlInput by remember(uiState.apiBaseUrl) { mutableStateOf(uiState.apiBaseUrl) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedicalBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 520.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.testTag("login_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Slate900
                    )
                }

                TextButton(
                    onClick = { showServerSettings = !showServerSettings },
                    modifier = Modifier.testTag("server_settings_toggle_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Server Settings",
                        tint = AuthIndigoStart,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Server Settings",
                        color = AuthIndigoStart,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            AnimatedVisibility(visible = showServerSettings) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                        .testTag("server_settings_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEEF2FF)),
                    border = BorderStroke(1.dp, Color(0xFFC7D2FE))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Django REST API Configuration (/api/v1/)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AuthIndigoStart
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Default Android emulator URL: http://10.0.2.2:8000/api/v1/",
                            style = MaterialTheme.typography.labelMedium,
                            color = Slate700
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = serverUrlInput,
                            onValueChange = { serverUrlInput = it },
                            label = { Text("API Base URL") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("api_base_url_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Use Demo Mode if backend is unreachable",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Slate900
                                )
                                Text(
                                    text = "Allows full clinical screening preview offline",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Slate500
                                )
                            }
                            Switch(
                                checked = uiState.useDemoFallback,
                                onCheckedChange = onToggleDemoMode,
                                modifier = Modifier.testTag("demo_fallback_switch")
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        GradientButton(
                            text = "Save API Server URL",
                            gradient = AuthIndigoGradient,
                            onClick = {
                                onUpdateBaseUrl(serverUrlInput)
                                showServerSettings = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "save_api_url_btn"
                        )
                    }
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFF3E8FF),
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = "NeuroSense",
                                tint = BrandPurpleStart,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Welcome Back",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Sign in to continue your health assessment",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate500,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    StatusBannerAlert(
                        errorMessage = uiState.errorMessage,
                        successMessage = uiState.successBannerMessage,
                        onDismiss = onClearMessages
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Person, contentDescription = null)
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_username_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Lock, contentDescription = null)
                        },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showPassword) "Hide password" else "Show password"
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_password_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = onNavigateForgotPassword,
                            modifier = Modifier.testTag("forgot_password_link")
                        ) {
                            Text(
                                text = "Forgot Password?",
                                color = AuthIndigoStart,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    GradientButton(
                        text = if (uiState.isLoading) uiState.loadingStatusMessage else "Sign In",
                        gradient = AuthIndigoGradient,
                        onClick = { onLogin(username, password) },
                        isLoading = uiState.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "login_submit_btn"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Don't have an account?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate500
                        )
                        TextButton(
                            onClick = onNavigateRegister,
                            modifier = Modifier.testTag("navigate_register_link")
                        ) {
                            Text(
                                text = "Create Account",
                                color = BrandPurpleStart,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            MedicalDisclaimerCard()
        }
    }
}

@Composable
fun RegisterScreen(
    uiState: NeuroSenseUiState,
    onRegister: (String, String, String, String) -> Unit,
    onNavigateLogin: () -> Unit,
    onNavigateBack: () -> Unit,
    onClearMessages: () -> Unit
) {
    BackHandler { onNavigateBack() }

    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedicalBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 520.dp)) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.testTag("register_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Slate900
                )
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Create Account",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Join us to start your health assessment journey",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate500,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    StatusBannerAlert(
                        errorMessage = uiState.errorMessage,
                        successMessage = uiState.successBannerMessage,
                        onDismiss = onClearMessages
                    )

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_username_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_email_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password"
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_password_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Confirm Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_confirm_password_input")
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    GradientButton(
                        text = if (uiState.isLoading) uiState.loadingStatusMessage else "Create Account",
                        gradient = PrimaryBrandGradient,
                        onClick = { onRegister(username, email, password, confirmPassword) },
                        isLoading = uiState.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "register_submit_btn"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Already have an account?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate500
                        )
                        TextButton(
                            onClick = onNavigateLogin,
                            modifier = Modifier.testTag("register_to_login_link")
                        ) {
                            Text(
                                text = "Sign In",
                                color = AuthIndigoStart,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            MedicalDisclaimerCard()
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    uiState: NeuroSenseUiState,
    onRequestReset: (String) -> Unit,
    onConfirmReset: (String, String, String) -> Unit,
    onNavigateBack: () -> Unit,
    onClearMessages: () -> Unit
) {
    BackHandler { onNavigateBack() }

    var email by remember { mutableStateOf("alex.mercer@neurosense.ai") }
    var uid by remember(uiState.prefilledResetUid) { mutableStateOf(uiState.prefilledResetUid) }
    var token by remember(uiState.prefilledResetToken) { mutableStateOf(uiState.prefilledResetToken) }
    var newPassword by remember { mutableStateOf("") }

    LaunchedEffect(uiState.prefilledResetUid, uiState.prefilledResetToken) {
        if (uiState.prefilledResetUid.isNotBlank()) uid = uiState.prefilledResetUid
        if (uiState.prefilledResetToken.isNotBlank()) token = uiState.prefilledResetToken
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedicalBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 520.dp)) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.testTag("forgot_password_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Slate900
                )
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("forgot_password_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "Reset Your Password",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Step 1: Request a reset token via email. Step 2: Confirm your UID, token, and new password.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate500
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    StatusBannerAlert(
                        errorMessage = uiState.errorMessage,
                        successMessage = uiState.successBannerMessage,
                        onDismiss = onClearMessages
                    )

                    // Step 1: Request Reset
                    Text(
                        text = "Step 1: Request Reset Token",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Registered Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_email_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    GradientButton(
                        text = "Send Password Reset Token",
                        gradient = AuthIndigoGradient,
                        onClick = { onRequestReset(email) },
                        isLoading = uiState.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "request_reset_btn"
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider(color = Slate200)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Step 2: Confirm Reset
                    Text(
                        text = "Step 2: Confirm Password Reset",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = uid,
                            onValueChange = { uid = it },
                            label = { Text("UID") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(0.38f)
                                .testTag("reset_uid_input")
                        )
                        OutlinedTextField(
                            value = token,
                            onValueChange = { token = it },
                            label = { Text("Reset Token") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(0.62f)
                                .testTag("reset_token_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text("New Password") },
                        leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_new_password_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    GradientButton(
                        text = "Confirm New Password",
                        gradient = SubmitGreenTealGradient,
                        onClick = { onConfirmReset(uid, token, newPassword) },
                        isLoading = uiState.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "confirm_reset_btn"
                    )
                }
            }
        }
    }
}

@Composable
fun PrivacyDisclaimerScreen(
    onNavigateBack: () -> Unit
) {
    BackHandler { onNavigateBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedicalBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 600.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.testTag("privacy_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Slate900
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Privacy Policy & Medical Disclaimer",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            MedicalDisclaimerCard()
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "1. Clinical Screening Purpose & Limitations",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "NeuroSense provides preliminary, non-invasive screening across a 20-question clinical symptom staging quiz, spiral drawing tremor analysis (VGG16 CNN), voice biomarker analysis (22-MFCC Random Forest), and Brain MRI structural scan analysis. Results do not constitute a formal medical diagnosis. Always consult a board-certified neurologist or movement disorder specialist.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate700
                    )

                    Text(
                        text = "2. Data Privacy & Biometric Processing",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Spiral drawings, 5–10 second sustained vowel PCM WAV voice recordings, and Brain MRI scans are transmitted solely to your configured NeuroSense backend (/api/v1/) using JWT Bearer authentication. GPS coordinates are used strictly on-demand to locate nearby neurologists within a 30 km radius when a positive indication is detected.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate700
                    )

                    Text(
                        text = "3. Security & Token Management",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Access and refresh JWT tokens are persisted in encrypted preferences and invalidated server-side upon logout (/api/v1/logout/).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate700
                    )
                }
            }
        }
    }
}
