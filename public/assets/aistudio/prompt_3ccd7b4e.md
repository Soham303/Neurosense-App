# Prompt for Google AI Studio: Build the NeuroSense Mobile App

> **How to use this prompt:** Copy and paste the entire prompt below into **Google AI Studio** (Build / App Architect mode or Gemini chat). If you are targeting a specific mobile framework (e.g., **React Native with Expo**, **Flutter**, or **Ionic/Capacitor**), select or specify your preferred framework in the **Target Tech Stack** section before running.

---

## Copy-Paste Prompt Starts Here

You are a Principal Mobile App Architect, Healthcare UX Designer, and Full-Stack Mobile Engineer. Build a complete, production-ready mobile application for **NeuroSense** — an AI-powered **Early Parkinson’s Disease Detection & Neurological Screening Platform** — with **100% functional, clinical, and data parity** with the existing NeuroSense Django web application and REST API.

---

### 1. Application Overview & Core Purpose

**NeuroSense** helps patients and caregivers perform preliminary, non-invasive Parkinson's disease screening across **four diagnostic modalities**:
1. **20-Question Clinical Screening Quiz** (Random Forest staging model: `No Parkinson` through `Stage 5`)
2. **Spiral Drawing Tremor Analysis** (VGG16 CNN image classification + contour/variance pre-validation)
3. **Voice / Speech Biomarker Analysis** (22-MFCC acoustic feature extraction + Random Forest classification)
4. **Brain MRI Scan Analysis** (Custom CNN structural scan classification + grayscale aspect/contrast pre-validation)

In addition to the four diagnostic tests, the mobile app must provide:
- **Unified Multi-Modal Risk Score** (weighted composite percentage across completed tests)
- **Assessment History** (unified chronological log across all modalities with media preview & audio playback)
- **Stage Progress Tracker** (interactive timeline chart of Quiz stage progression over time)
- **Automatic Nearby Neurologists & Specialists Locator** (triggered automatically whenever any test returns a positive Parkinson's / Stage 1–5 indication, showing specialists within 30 km on an interactive map with directions)
- **Full JWT Authentication & Security Management** (Register, Login, Auto Token Refresh, Logout with server-side token blacklisting, Profile, Change Password, Forgot/Reset Password)
- **Medical Disclaimer, Onboarding / How It Works, and Completion Flows**

> **Critical Medical Compliance Rule:** Every diagnostic screen and result report must clearly display the disclaimer: *"This assessment is for informational and preliminary screening purposes only and is not a substitute for professional medical advice or diagnosis."*

---

### 2. Target Tech Stack & Architecture

Build the mobile app using **React Native (with Expo, TypeScript)** *(or **Flutter** if generating Dart)* with clean modular architecture:
- **State & Auth Persistence:** Secure token storage (`expo-secure-store` / `flutter_secure_storage`) for `access` and `refresh` JWT tokens, plus user profile cache and configurable API Base URL setting (defaulting to `http://10.0.2.2:8000/api/v1` on Android emulator / `http://127.0.0.1:8000/api/v1` on iOS simulator, editable in Settings for testing against a local or deployed Django server).
- **Networking:** Centralized HTTP client (`axios` or `fetch` wrapper) with automatic `Authorization: Bearer <access>` injection and **401 interceptor** that automatically calls `POST /api/v1/token/refresh/` with the stored `refresh` token, retries the failed request, or redirects to Login if refresh fails.
- **Native Device Capabilities:**
  - **Touch Drawing Canvas** (for on-screen finger/stylus spiral drawing exported as high-contrast `.png` on white background) **PLUS** Camera & Photo Gallery picker for paper drawings.
  - **In-App Audio Recorder** (records 5–10 seconds of sustained `"ahhhhh"` phonation directly to **PCM `.wav`** format so `librosa` on the backend can process it cleanly, with live timer and animated waveform) **PLUS** Audio File Picker (`.wav`, `.mp3`, `.m4a`).
  - **Image Picker / Camera** (for Brain MRI axial/coronal/sagittal scans).
  - **GPS Geolocation + Interactive Map** (`react-native-maps` or embedded Leaflet WebView / native map markers) + deep-linking to Google Maps / Apple Maps for turn-by-turn navigation.
  - **Interactive Charts** (smooth line chart with color-coded stage markers for Progress Tracking and circular/radial gauge for Unified Risk Score).
  - **Share / Export PDF Report** (mobile equivalent of the web app's "Save / Print Report" button).

---

### 3. Visual Design System & Brand Identity

Match the modern medical-tech visual aesthetic of the NeuroSense web application:
- **Color Palette:**
  - **Primary Brand Gradient:** `#6A0DAD` → `#8A2BE2` (Deep Purple to Violet)
  - **Secondary Action / Clinical Tech Gradient:** `#9333EA` → `#3B82F6` → `#06B6D4` (Purple → Blue → Cyan, used in Spiral, Voice, and Brain Scan cards)
  - **Auth Accent:** `#4F46E5` → `#6366F1` (Indigo)
  - **Quiz CTA Accent:** `#F59E0B` → `#FBBF24` (Warm Amber/Gold)
  - **Success / Submit CTA:** `#22C55E` → `#17A2B8` (Green to Teal)
  - **Background Surfaces:** `#F0F4F8` / `#F0F7FF` (soft medical blue-gray) with pure white `#FFFFFF` rounded cards (`borderRadius: 20–24`, soft elevation shadows) and subtle neural-network node background accents.
  - **Status Semantics:**
    - **Healthy / Normal / Low Risk:** `#22C55E` bg / `#15803D` text / `#86EFAC` border
    - **Stage 1 / Moderate / Validation Warning:** `#FEF08A` bg / `#A16207` text / `#FDE047` border
    - **Parkinson's Detected / Stage 2–5 / High Risk:** `#FEE2E2` bg / `#B91C1C` text / `#FCA5A5` border
- **Typography:** Clean geometric sans-serif (`Inter` / `Outfit`), bold section headings, high-contrast readable body text (`#0F172A`, `#334155`, `#64748B`).
- **Navigation Structure:**
  - **Auth Stack (unauthenticated or guest preview):** Welcome/Home Overview, Login, Register, Forgot Password (Request & Confirm), Privacy & Medical Disclaimer.
  - **Authenticated Main Tab Bar (5 tabs or 4 tabs + header profile):**
    1. **Home / Dashboard** (Hero banner, stats summary, Unified Risk Score card, quick cards for all 4 assessments, "How It Works" 4-step guide)
    2. **Assess** (Hub to launch Quiz, Spiral Drawing, Voice Analysis, or Brain MRI Scan)
    3. **History** (Unified assessment timeline with filters & detail modal/media player)
    4. **Progress** (Interactive Stage Progress Line Graph + Risk Breakdown)
    5. **Profile** (User details, quick actions, Change Password, API Server URL config for dev, Privacy Policy, Logout)

---

### 4. Exact Backend REST API Contract (`/api/v1/`)

All authenticated endpoints require header: `Authorization: Bearer <access_token>`.

#### A. Authentication & User Management
1. **Register**
   - `POST /api/v1/register/` (Public)
   - Body (JSON): `{ "username": string, "password": string, "email": string }`
   - Response `201 Created`:
     ```json
     {
       "user": { "id": 1, "username": "newuser", "email": "user@example.com" },
       "message": "User created successfully. Now perform Login to get token"
     }
     ```
2. **Login (Obtain JWT Pair)**
   - `POST /api/v1/token/` (Public)
   - Body (JSON): `{ "username": string, "password": string }`
   - Response `200 OK`: `{ "refresh": "<jwt>", "access": "<jwt>" }` (Access lifetime: 60 min; Refresh lifetime: 1 day)
3. **Refresh Access Token**
   - `POST /api/v1/token/refresh/` (Public)
   - Body (JSON): `{ "refresh": "<jwt>" }`
   - Response `200 OK`: `{ "access": "<new_jwt>" }`
4. **Logout (Server-Side Token Blacklist)**
   - `POST /api/v1/logout/` (Auth Required)
   - Body (JSON): `{ "refresh": "<jwt>" }`
   - Response `205 Reset Content` (clear local tokens regardless and navigate to Login)
5. **Get Profile**
   - `GET /api/v1/profile/` (Auth Required)
   - Response `200 OK`: `{ "id": 1, "username": "testuser", "email": "test@example.com" }`
6. **Change Password**
   - `PUT` or `PATCH /api/v1/profile/password/` (Auth Required)
   - Body (JSON): `{ "old_password": string, "new_password": string, "confirm_password": string }`
   - Response `200 OK`: `{ "message": "Password updated successfully." }`
   - Error `400`: `{ "old_password": ["Wrong password."] }` or `{ "new_password": ["Password fields didn't match."] }`
7. **Forgot Password — Request Reset**
   - `POST /api/v1/password-reset/` (Public)
   - Body (JSON): `{ "email": string }`
   - Response `200 OK`: `{ "message": "Password reset email sent (check console).", "uid": "...", "token": "..." }`
   - *Mobile UX Note:* Support both entering `uid` & `token` manually (or auto-prefilling in dev mode if returned in the response) and deep-linking.
8. **Forgot Password — Confirm Reset**
   - `POST /api/v1/password-reset-confirm/` (Public)
   - Body (JSON): `{ "uid": string, "token": string, "new_password": string }`
   - Response `200 OK`: `{ "message": "Password has been reset successfully." }`

---

#### B. Diagnostic Assessment Endpoints

##### 1. Screening Quiz (`POST /api/v1/assessments/quiz/`)
- **Headers:** `Authorization: Bearer <token>`, `Content-Type: application/json`
- **Body:** Integer scores `0` to `4` for all 20 questions (`q1` through `q20`):
  ```json
  { "q1": 0, "q2": 1, "q3": 2, ..., "q20": 0 }
  ```
- **Response `201 Created`:**
  ```json
  {
    "id": 12,
    "user": 1,
    "q1": 0, "...": 0, "q20": 0,
    "predicted_stage": "Stage 1",
    "main_message": "Preliminary Indication: Early Stage Symptoms for Parkinson's Detected.",
    "stage_description": "Early detection is crucial. Consulting a neurologist promptly can help in confirming diagnosis and discussing early management strategies to maintain quality of life.",
    "doctor_type": "Neurologist (Specialist)",
    "consolation_message": "Remember, you're not alone on this journey...",
    "created_at": "2026-01-17T10:00:00Z",
    "next_steps_advice": [
      "Schedule an appointment with a neurologist as soon as possible for a definitive diagnosis.",
      "Prepare a detailed list of your symptoms, their onset, and any family history for your doctor.",
      "Discuss potential early interventions, lifestyle adjustments, and therapeutic options.",
      "Do not self-diagnose or alter any medication based on this assessment."
    ]
  }
  ```

##### 2. Spiral Drawing Analysis (`POST /api/v1/assessments/spiral/`)
- **Headers:** `Authorization: Bearer <token>`, `Content-Type: multipart/form-data`
- **Body:** Form field `image` (binary `.png` or `.jpg`)
- **Validation Rules (Server-Side OpenCV):** Image is converted to grayscale, resized to `224x224`, blurred, Otsu-thresholded inverted, and checked for largest contour (`area > 500`, `circularity > 0.001`, `std >= 10`). If invalid, server returns `400 Bad Request`: `{ "error": "Invalid spiral image" }`.
- **Response `201 Created`:**
  ```json
  {
    "id": 5,
    "user": 1,
    "result": "Parkinson Detected",
    "uploaded_image": "http://.../media/spirals/test.png",
    "created_at": "2026-01-17T10:05:00Z"
  }
  ```
  *(Possible `result` values: `"Parkinson Detected"` or `"Healthy Drawing"`)*

##### 3. Voice Analysis (`POST /api/v1/assessments/voice/`)
- **Headers:** `Authorization: Bearer <token>`, `Content-Type: multipart/form-data`
- **Body:** Form field `audio` (binary `.wav` preferred; backend uses `librosa.load(path, duration=4, offset=0.5)` and extracts 22 MFCC means)
- **Response `201 Created`:**
  ```json
  {
    "id": 8,
    "user": 1,
    "result": "Healthy Voice",
    "uploaded_audio": "http://.../media/speech_uploads/test.wav",
    "created_at": "2026-01-17T10:10:00Z"
  }
  ```
  *(Possible `result` values: `"Parkinson's Detected"` or `"Healthy Voice"`)*

##### 4. Brain MRI Scan Analysis (`POST /api/v1/assessments/brain/`)
- **Headers:** `Authorization: Bearer <token>`, `Content-Type: multipart/form-data`
- **Body:** Form field `image` (binary `.jpg` or `.png`)
- **Validation Rules (Server-Side OpenCV):** Checks grayscale aspect ratio between `0.75` and `1.33`, `std >= 5`, `max >= 20`, `min <= 235`. If invalid, server returns `400 Bad Request`: `{ "error": "Invalid MRI image" }`.
- **Response `201 Created`:**
  ```json
  {
    "id": 3,
    "user": 1,
    "result": "Normal",
    "image": "http://.../media/brain_scans/scan.jpg",
    "created_at": "2026-01-17T10:15:00Z"
  }
  ```
  *(Possible `result` values: `"Parkinson Detected"` or `"Normal"`)*

---

#### C. History, Risk Score & Nearby Specialists

1. **Unified History**
   - `GET /api/v1/history/` (Auth Required)
   - Response `200 OK`: Array sorted descending by date:
     ```json
     [
       {
         "id": 1,
         "type": "Quiz",
         "date": "2026-01-17T10:00:00Z",
         "result": "Stage 1",
         "details": "Preliminary Indication: Early Stage Symptoms for Parkinson's Detected.",
         "file_url": null
       },
       {
         "id": 2,
         "type": "Spiral",
         "date": "2026-01-17T10:05:00Z",
         "result": "Parkinson Detected",
         "details": null,
         "file_url": "http://.../media/spirals/test.png"
       }
     ]
     ```
   - Possible `type` values: `"Quiz"`, `"Spiral"`, `"Voice"`, `"Brain MRI"`, or manual `test_type` string.

2. **Unified Risk Score**
   - `GET /api/v1/risk-score/` (Auth Required)
   - Response `200 OK`:
     ```json
     {
       "risk_percentage": 45.0,
       "message": "Risk score based on latest assessments.",
       "components": {
         "quiz": { "score": 20, "available": true },
         "spiral": { "score": 100, "available": true },
         "voice": { "score": 0, "available": true },
         "brain": { "score": 0, "available": false }
       }
     }
     ```
   - *Scoring logic for reference/offline fallback:* Quiz maps `No Parkinson/Normal/Healthy = 0`, `Stage 1 = 20`, `Stage 2 = 40`, `Stage 3 = 60`, `Stage 4 = 80`, `Stage 5 = 100`. Spiral, Voice, and Brain each map `"parkinson" in result.lower()` to `100`, else `0`. `risk_percentage` is the mean across all available (`available: true`) components. If none exist: `risk_percentage: 0`, `message: "No assessments found."`, `components: {}`.

3. **Nearby Neurologists & Specialists**
   - `POST /api/v1/nearby-specialists/` (Public / AllowAny)
   - Body (JSON): `{ "lat": 19.9975, "lon": 73.7898 }`
   - Response `200 OK`: Up to 15 places within 30 km sorted ascending by `distance_km`:
     ```json
     [
       {
         "name": "City Care Hospital",
         "lat": 19.9980,
         "lon": 73.7900,
         "distance_km": 0.5,
         "type": "Hospital",
         "address": "Mahatma Gandhi Road, Nashik"
       }
     ]
     ```
   - `type` values: `"Neurologist"`, `"Hospital"`, `"Clinic"`.

---

### 5. Exact 20-Question Clinical Quiz Data

Implement the exact 20 questions grouped into **5 sections of 4 questions each**:

**Ordinal Answer Choices (for every question):**
- `"Never"` → `0`
- `"Rarely"` → `1`
- `"Sometimes"` → `2`
- `"Often"` → `3`
- `"Always"` → `4`

**Section 1 (Questions 1–4):**
- `q1`: "Do you experience tremors in hands, arms, legs, jaw, or head?"
- `q2`: "Have you noticed slowness in daily movements like walking or eating?"
- `q3`: "Do you experience stiffness or rigidity in limbs or trunk?"
- `q4`: "Do you have trouble with balance or tend to fall?"

**Section 2 (Questions 5–8):**
- `q5`: "Has your walking changed (e.g., shuffling, slow start)?"
- `q6`: "Do you lean forward or stoop while walking?"
- `q7`: "Has your face become less expressive or more blank?"
- `q8`: "Do your arms swing less while walking?"

**Section 3 (Questions 9–12):**
- `q9`: "Has your handwriting become smaller or harder to read?"
- `q10`: "Do you struggle with fine finger tasks like buttoning clothes?"
- `q11`: "Do you have trouble smelling things (loss of smell)?"
- `q12`: "Do you act out dreams (e.g., punch, kick, talk)?"

**Section 4 (Questions 13–16):**
- `q13`: "Do you feel sleepy during the day despite full sleep?"
- `q14`: "Do you feel anxious, depressed, or disinterested?"
- `q15`: "Do you forget things or struggle to make decisions?"
- `q16`: "Do you feel dizzy or faint when you stand up?"

**Section 5 (Questions 17–20):**
- `q17`: "Do you feel constipated frequently?"
- `q18`: "Have others noticed changes in behavior or thinking?"
- `q19`: "Are there any symptoms that bother you which haven’t been asked?"
- `q20`: "Have you been diagnosed with Parkinson's disease by a medical professional?"

**Quiz Wizard Behavior:**
- Show progress bar (`Section 1 of 5`, `4/20` etc.).
- Users cannot tap **Next** until all 4 questions on the current section are answered (show a clear validation toast/inline error if incomplete).
- Allow **Previous** navigation preserving selected answers.
- On Section 5, replace **Next** with **Submit Assessment** (green-cyan gradient button) showing a loading indicator while calling `POST /api/v1/assessments/quiz/`.

---

### 6. Detailed Screen-by-Screen Specifications

#### 1. Welcome & Authentication Screens
- **Login Screen:** Clean card with NeuroSense logo, "Welcome Back — Sign in to continue your health assessment", Username & Password inputs (with show/hide password toggle), "Forgot Password?" link, "Sign In" button, link to Register, and a "Server Settings" gear icon to configure the Django API Base URL if needed.
- **Register Screen:** "Create Account — Join us to start your health assessment journey", Username, Email, Password, Confirm Password (client-side match validation before calling `POST /api/v1/register/`, then auto-login or redirect to Login with success banner).
- **Forgot Password Flow:**
  - Step 1: Enter email → `POST /api/v1/password-reset/`.
  - Step 2: Enter `uid`, `token`, and `new_password` (auto-fill `uid`/`token` if returned by dev server) → `POST /api/v1/password-reset-confirm/`.

#### 2. Home / Dashboard Screen
- **Hero Header:** Deep purple gradient card: *"Early Parkinson's Disease Detection System"* + concise description + Quick Stats Pill Bar (`94% Accuracy Rate` | `5min Assessment Time` | `Multi-Modal AI`).
- **Unified Risk Score Widget** (fetched from `GET /api/v1/risk-score/`):
  - Radial/circular percentage gauge (`0–100%`) color-coded (`< 25%` Green, `25–59%` Amber, `>= 60%` Red).
  - 4 mini-chips showing individual modality availability & score (`Quiz`, `Spiral`, `Voice`, `Brain MRI`).
  - Prompt to complete missing modalities if any are `available: false`.
- **Primary CTAs:**
  - Amber gradient button: **Take Screening Quiz**
  - Purple gradient button: **Start Spiral Test**
- **Assessment Modalities Grid (4 Cards):**
  1. **Screening Quiz** — 20-question clinical symptom & stage evaluation
  2. **Spiral Drawing** — Evaluates hand tremors, line smoothness, and deviation
  3. **Voice Analysis** — Analyzes vocal tremor, articulation, and phonation
  4. **Brain MRI Scan** — Analyzes tissue density, structural anomalies, and volumetric changes
- **How It Works (4 Steps):** `1. Record` → `2. Analyze` → `3. Evaluate` → `4. Report`.

#### 3. Spiral Drawing Screen & Result Screen
- **Instructions & Metrics Panel:**
  - *"Use a clear white paper and a dark pen/pencil. Draw a spiral from the center outwards (at least 5 complete loops) at a steady pace without lifting."*
  - Metrics evaluated: `Tremor`, `Smoothness`, `Deviation`.
  - Visual reference illustration of a 5-loop Archimedean spiral.
- **Dual Input Modes (Mobile-First):**
  - **Tab 1: Draw on Screen (Interactive Canvas):** Full-width white square canvas with subtle center starting dot, dark ink stroke (`#0F172A`, 3–4px), Clear/Undo button, and export as high-contrast `.png` on pure white background.
  - **Tab 2: Upload / Camera:** Pick from Gallery or Take Photo of a paper spiral (`.png`/`.jpg`, max 10MB) with image preview.
- **Analyze Button:** Calls `POST /api/v1/assessments/spiral/`. Handle `400` `"Invalid spiral image"` gracefully with tips to draw larger/clearer on a plain white background.
- **Spiral Result Screen:**
  - Dynamic status banner (`Healthy Drawing` in green vs `Parkinson Detected` in red) + Tremor Level badge (`Low` / `High`).
  - Clinical Interpretation text (consultation recommended vs normal motor function).
  - Preview of the analyzed spiral image.
  - **Automatic Specialist Locator Map** if `"Parkinson"` or `"Detected"` is in the result.
  - Actions: **Test Again** & **Share / Export PDF Report**.

#### 4. Voice Analysis Screen & Result Screen
- **Instructions & Metrics Panel:**
  - *"Find a quiet environment. Sustain a vowel sound (like 'ahhhhh') clearly for 5–10 seconds at a normal conversational volume."*
  - Metrics evaluated: `Vocal Tremor`, `Articulation`, `Phonation`.
- **Dual Input Modes (Mobile-First):**
  - **Tab 1: Record Live Audio:** Large animated microphone button, 5–10 second countdown/elapsed timer, real-time audio level bars, playback preview player after recording, and **WAV encoding** (linear PCM `.wav`) for 100% compatibility with the backend's `librosa` pipeline.
  - **Tab 2: Upload Audio File:** Pick `.wav`, `.mp3`, or `.m4a` from device storage + built-in audio player preview.
- **Analyze Button:** Calls `POST /api/v1/assessments/voice/`.
- **Voice Result Screen:**
  - Dynamic status banner (`Healthy Voice` in green vs `Parkinson's Detected` in red) + Parkinson's Risk badge (`Low` / `High`).
  - Clinical Interpretation + Analysis Metrics Validated card (`Fundamental Frequency`, `Jitter (Local/Abs)`, `Shimmer (Local/APQ)`, `HNR / NHR`).
  - **Automatic Specialist Locator Map** if `"Parkinson"` or `"Detected"` is in the result.
  - Actions: **Test Again** & **Share / Export PDF Report**.

#### 5. Brain MRI Scan Screen & Result Screen
- **Instructions & Metrics Panel:**
  - *"Upload clear, high-resolution MRI or CT scan images in standard axial, coronal, or sagittal views with no text/PII obstructing the brain area."*
  - Metrics evaluated: `Tissue Density`, `Structural Anomalies`, `Volumetric Changes`.
- **Input Mode:** Gallery Picker or Camera capture (`.jpg`/`.png`, max 10MB) with preview thumbnail.
- **Analyze Button:** Calls `POST /api/v1/assessments/brain/`. Handle `400` `"Invalid MRI image"` clearly (explain aspect ratio ~square and grayscale scan requirements).
- **Brain Result Screen:**
  - Dynamic status banner (`Normal` in green vs `Parkinson Detected` in red) + Anomaly Level badge (`Low` / `High`).
  - Clinical Interpretation + Analyzed Scan image preview.
  - **Automatic Specialist Locator Map** if `"Parkinson"` or `"Detected"` is in the result.
  - Actions: **Upload New Scan** & **Share / Export PDF Report**.

#### 6. Quiz Result & Thank You Screens
- **Quiz Result Screen:**
  - Hero banner with `main_message` and prominent **Important Medical Disclaimer** card.
  - **Preliminary Indication & Potential Stage Card:** Displays `predicted_stage` (e.g., `Stage 1`, `No Parkinson`) in bold gradient badge + `stage_description`.
  - **Next Steps Card:** Displays `doctor_type` (`Recommended Specialist`) + bulleted `next_steps_advice` + **Learn More About Parkinson's Diagnosis** button (opens `https://www.parkinson.org/understanding-parkinsons/diagnosis` in in-app browser).
  - **Automatic Specialist Locator Map:** Automatically shown whenever `predicted_stage` does NOT match Healthy/Normal/No Parkinson.
  - **A Gentle Reminder (Consolation Card):** Heart icon + `consolation_message` + supportive wellness note.
  - **All Done!** button → navigates to **Thank You / Completion Screen** (dark starry/particle celebratory theme with "Thank You! Your submission has been received successfully", About NeuroSense summary, Contact links, and "Go Back Home" button).

#### 7. Automatic Nearby Specialists Map Component (Reusable)
Trigger this component automatically on **Quiz Result**, **Spiral Result**, **Voice Result**, and **Brain Result** whenever the result is positive (`Parkinson`, `Detected`, `Stage 1`–`Stage 5`), and hide it when healthy/normal (`Healthy`, `Normal`, `No Parkinson`, `No PD`):
1. Request foreground location permission (`Geolocation`). If denied, allow manual city/coordinate fallback or show an action button to open device location settings.
2. Send `POST /api/v1/nearby-specialists/` with `{ lat, lon }`.
3. Render an interactive map centered on the user's location with:
   - User location pin (`"You are here"`).
   - Specialist pins for each returned result (`name`, `type` badge: `Neurologist` / `Hospital` / `Clinic`, `distance_km` km away, `address`).
   - Floating **Recenter** button.
   - Scrollable bottom list of cards synced with map pins.
   - **Get Directions** button on each card/callout → opens `https://www.google.com/maps/dir/?api=1&destination={lat},{lon}` (or native Maps app).
   - **View All on Google Maps** button → opens `https://www.google.com/maps/search/neurologist+movement+disorder+specialist/@{lat},{lon},13z`.

#### 8. Assessment History Screen
- Fetch `GET /api/v1/history/` with pull-to-refresh.
- Filter chips at the top: `All`, `Quiz`, `Spiral`, `Voice`, `Brain MRI`.
- Each card displays:
  - Test Type icon & label (`Quiz`, `Spiral Drawing`, `Voice Analysis`, `Brain Scan`)
  - Formatted timestamp (`date`)
  - Color-coded Result badge (Green for `Healthy`/`Normal`/`No Parkinson`, Yellow/Amber for `Stage 1`, Red for `Parkinson`/`Stage 2–5`)
  - Optional `details` snippet
  - Tap to open **Detail Modal**: displays full image (`file_url`) for Spiral/Brain MRI, inline audio player (`file_url`) for Voice, or full Quiz message for Quiz.

#### 9. Progress Tracker Screen
- Derive chart data from `GET /api/v1/history/` (filtering `type === "Quiz"`, ordered chronologically ascending) AND display the `GET /api/v1/risk-score/` breakdown card at the top.
- **Line Chart ("Parkinson's Stage Over Time"):**
  - Y-axis fixed `0` to `5` with labels:
    - `0`: `No Parkinson / Healthy` (Green `#4CAF50`)
    - `1`: `Stage 1` (Light Green `#8BC34A`)
    - `2`: `Stage 2` (Yellow `#FFEB3B`)
    - `3`: `Stage 3` (Orange `#FF9800`)
    - `4`: `Stage 4` (Deep Orange `#FF5722`)
    - `5`: `Stage 5` (Red `#F44336`)
  - X-axis: Test dates.
  - Smooth purple curve (`#8A2BE2`) with light purple area fill and color-coded data points; tapping a point shows a tooltip with the exact date and predicted stage.
  - Empty state when no quizzes exist: *"No quiz assessment data available yet. Take a quiz to see your progress here!"* with a CTA button to take the Quiz.

#### 10. Profile & Settings Screen
- Displays user avatar, `username`, and `email` (from `GET /api/v1/profile/`).
- **Quick Actions:** History, Progress, Take New Quiz.
- **Security Settings (Change Password):** Form with `Old Password`, `New Password`, `Confirm Password` → `PUT /api/v1/profile/password/`.
- **App Settings:** Editable **API Base URL** (persisted locally so testers can point to `http://10.0.2.2:8000/api/v1`, `http://localhost:8000/api/v1`, or a LAN IP like `http://192.168.1.X:8000/api/v1` without rebuilding).
- **Legal & Info:** Privacy Policy & Medical Disclaimer modal.
- **Logout Button:** Calls `POST /api/v1/logout/` with `{ refresh }`, clears secure storage, and resets navigation to Login.

---

### 7. Edge Cases, Offline Handling & UX Requirements

1. **Loading & Processing States:** ML inference (especially CNN models for Spiral and Brain MRI and `librosa` MFCC extraction for Voice) can take 2–10 seconds. Show engaging, informative progress indicators (*"Validating image..."*, *"Extracting vocal biomarkers..."*, *"Running neural network analysis..."*) and disable duplicate submissions.
2. **Error Handling:** Parse DRF error payloads cleanly (`error`, `detail`, or field-level validation arrays like `username`, `email`, `old_password`, `new_password`) into clear user-friendly alerts/toasts.
3. **Demo / Offline Preview Mode (Optional Toggle):** Include a toggle on the Login/Settings screen (*"Use Demo Mode if backend is unreachable"*) or clear connection status indicator so the UI can be previewed cleanly even before connecting a live Django server, while defaulting to real `/api/v1/` network calls.
4. **Permissions & Privacy:** Request Camera, Photo Library, Microphone, and Location permissions just-in-time with clear rationale dialogs explaining why each permission is needed.
5. **Accessibility:** Minimum 44x44pt touch targets, clear color + text/icon indicators (not color alone), and screen-reader labels for all quiz options and diagnostic buttons.

---

### 8. Deliverables Expected

Generate a complete, well-structured, runnable mobile application codebase with:
1. Full folder structure and package configuration (`package.json` / `app.json` or `pubspec.yaml`).
2. Centralized API client with JWT auth, automatic token refresh, and typed request/response models matching every `/api/v1/` endpoint above.
3. All screens, reusable components (Spiral Canvas, Audio Recorder, Specialist Map, Risk Gauge, Stage Progress Chart, Quiz Wizard, History Detail Modal), and navigation setup.
4. Clean setup & run instructions explaining how to run the mobile app alongside the NeuroSense Django backend (`python manage.py runserver 0.0.0.0:8000`).
