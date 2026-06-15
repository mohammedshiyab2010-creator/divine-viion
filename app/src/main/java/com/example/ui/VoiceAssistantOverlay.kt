package com.example.ui

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

enum class VoiceState {
    IDLE,
    LISTENING,
    PROCESSING,
    ERROR
}

@Composable
fun VoiceAssistantOverlay(
    viewModel: BrowserViewModel,
    onShowBookmarks: () -> Unit,
    onShowHistory: () -> Unit,
    onShowTabs: () -> Unit,
    onShowTheme: () -> Unit,
    onShowAi: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    var voiceState by remember { mutableStateOf(VoiceState.IDLE) }
    var spokenText by remember { mutableStateOf("") }
    var statusText by remember { mutableStateOf("Tap the microphone to speak") }
    var rmsValue by remember { mutableStateOf(0f) }
    var isTalking by remember { mutableStateOf(false) }

    // Initialize TTS inside a disposable effect
    var ttsInstance by remember { mutableStateOf<TextToSpeech?>(null) }
    val mainHandler = remember { android.os.Handler(android.os.Looper.getMainLooper()) }

    LaunchedEffect(Unit) {
        ttsInstance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsInstance?.apply {
                    language = Locale.getDefault()
                    setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            mainHandler.post { isTalking = true }
                        }
                        override fun onDone(utteranceId: String?) {
                            mainHandler.post { isTalking = false }
                        }
                        override fun onError(utteranceId: String?) {
                            mainHandler.post { isTalking = false }
                        }
                    })
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            ttsInstance?.stop()
            ttsInstance?.shutdown()
        }
    }

    // Process spoken text commands
    fun handleFinalSpokenText(text: String) {
        if (text.isBlank()) {
            voiceState = VoiceState.IDLE
            statusText = "I didn't hear anything. Try again."
            return
        }
        spokenText = text
        voiceState = VoiceState.PROCESSING
        statusText = "Analyzing: \"$text\""

        // Execute command
        processVoiceCommand(
            text = text,
            context = context,
            viewModel = viewModel,
            tts = ttsInstance,
            onShowBookmarks = onShowBookmarks,
            onShowHistory = onShowHistory,
            onShowTabs = onShowTabs,
            onShowTheme = onShowTheme,
            onShowAi = onShowAi,
            onClose = onClose
        )
    }

    // Speech Recognizer setup
    var speechRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }
    val isSpeechAvailable = remember { SpeechRecognizer.isRecognitionAvailable(context) }

    val recognitionListener = remember {
        object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                voiceState = VoiceState.LISTENING
                statusText = "Listening closely..."
                spokenText = ""
            }

            override fun onBeginningOfSpeech() {
                statusText = "I hear you..."
            }

            override fun onRmsChanged(rmsdB: Float) {
                rmsValue = rmsdB
            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                voiceState = VoiceState.PROCESSING
                statusText = "Processing feedback..."
            }

            override fun onError(error: Int) {
                voiceState = VoiceState.ERROR
                val message = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> "Audio recording error. Try again."
                    SpeechRecognizer.ERROR_CLIENT -> "Client error. Make sure Google Voice Search is enabled."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permissions needed to record voice."
                    SpeechRecognizer.ERROR_NETWORK -> "Network issue. Connect to the internet."
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout. Try again."
                    SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized. Tap to try again."
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer is busy. Reloading..."
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech input. Tap to speak."
                    else -> "Speech recognition issue ($error). Try again."
                }
                statusText = message
                rmsValue = 0f
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull() ?: ""
                handleFinalSpokenText(text)
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                matches?.firstOrNull()?.let {
                    spokenText = it
                    statusText = "Listening..."
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        }
    }

    // Clean up SpeechRecognizer
    DisposableEffect(speechRecognizer) {
        onDispose {
            speechRecognizer?.destroy()
        }
    }

    fun startListening() {
        try {
            speechRecognizer?.destroy()
            val recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(recognitionListener)
            }
            speechRecognizer = recognizer

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toString())
            }
            recognizer.startListening(intent)
            voiceState = VoiceState.LISTENING
            statusText = "Starting listener..."
        } catch (e: Exception) {
            voiceState = VoiceState.ERROR
            statusText = "Failed to initialize mic: ${e.localizedMessage}"
        }
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
        voiceState = VoiceState.IDLE
        statusText = "Stopped listening."
    }

    // Permission launcher in Jetpack Compose
    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startListening()
        } else {
            voiceState = VoiceState.ERROR
            statusText = "Microphone access denied. You can still use the demo cards below."
        }
    }

    fun handleMicButtonClicked() {
        if (voiceState == VoiceState.LISTENING) {
            stopListening()
        } else {
            val permissionCheck = context.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)
            if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
                startListening()
            } else {
                audioPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    // Animated Scale for Pulsating Aura Ring
    val infiniteTransition = rememberInfiniteTransition(label = "aura")
    val scaleAura by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (voiceState == VoiceState.LISTENING) 1.5f + (rmsValue / 10f).coerceIn(0f, 0.5f) else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF0F111A) // High-end dark twilight layout theme
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Text(
                    text = "Divine Voice Portal",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            Spacer(modifier = Modifier.height(24.dp))

            // Main display state & Pulsating Speech Core
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.4f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Beautiful interactive Animated Anime Companion Vtuber
                AnimeGirlAvatar(
                    voiceState = voiceState,
                    isTalking = isTalking,
                    rmsValue = rmsValue,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Compact Glow Microphone activation HUD
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(90.dp)
                ) {
                    // Soft background pulse matching ambient state
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .scale(scaleAura)
                            .clip(CircleShape)
                            .background(
                                if (voiceState == VoiceState.LISTENING) {
                                    Brush.radialGradient(
                                        colors = listOf(Color(0x2500FFC2), Color.Transparent)
                                    )
                                } else {
                                    Brush.radialGradient(
                                        colors = listOf(Color(0x188B80F9), Color.Transparent)
                                    )
                                }
                            )
                    )

                    // Small interactive button with rich gradients matching systemic status
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = when (voiceState) {
                                        VoiceState.LISTENING -> listOf(Color(0xFF00FFC4), Color(0xFF009688))
                                        VoiceState.PROCESSING -> listOf(Color(0xFF9E43E5), Color(0xFF6356E5))
                                        else -> listOf(Color(0xFF6356E5), Color(0xFF9E43E5))
                                    }
                                )
                            )
                            .clickable { handleMicButtonClicked() },
                        contentAlignment = Alignment.Center
                    ) {
                        if (voiceState == VoiceState.PROCESSING) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (voiceState == VoiceState.LISTENING) Icons.Default.MicNone else Icons.Default.Mic,
                                contentDescription = "Activate Microphone Listener",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Transcribed Live Speech Content / Response Display
                AnimatedVisibility(
                    visible = spokenText.isNotBlank(),
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Surface(
                        color = Color(0xFF1B1D2C).copy(alpha = 0.8f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                        modifier = Modifier
                            .padding(horizontal = 24.dp)
                            .padding(bottom = 12.dp)
                    ) {
                        Text(
                            text = "\"$spokenText\"",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }

                // Current Operational Status String
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = when (voiceState) {
                        VoiceState.LISTENING -> Color(0xFF00FFC4)
                        VoiceState.ERROR -> Color(0xFFEF5350)
                        else -> Color.White.copy(alpha = 0.6f)
                    },
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            }

            // Interactive Presets Sandbox (guarantees features operate in absolute isolation mock-safety)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.2f)
                    .background(Color.Black.copy(alpha = 0.25f))
                    .padding(16.dp)
            ) {
                Text(
                    text = "SANDBOX COMMAND PANEL / DEMOS",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD0BCFF),
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        PresetCommandRow(
                            title = "Open Bookmarks overview",
                            description = "Command: \"Open bookmarks\"",
                            icon = Icons.Default.Star,
                            color = Color(0xFFFFD700)
                        ) {
                            handleFinalSpokenText("Open bookmarks")
                        }
                    }

                    item {
                        PresetCommandRow(
                            title = "Tell me a geek joke",
                            description = "Command: \"Tell me a joke\"",
                            icon = Icons.Default.SentimentSatisfiedAlt,
                            color = Color(0xFF00FFC4)
                        ) {
                            handleFinalSpokenText("Tell me a joke")
                        }
                    }

                    item {
                        PresetCommandRow(
                            title = "Toggle Incognito Mode",
                            description = "Command: \"Go private\"",
                            icon = Icons.Default.PrivacyTip,
                            color = Color(0xFFF2994A)
                        ) {
                            handleFinalSpokenText("go private")
                        }
                    }

                    item {
                        PresetCommandRow(
                            title = "Open Divine AI Platform",
                            description = "Command: \"Open assistant\"",
                            icon = Icons.Default.AutoAwesome,
                            color = Color(0xFFC780FF)
                        ) {
                            handleFinalSpokenText("open assistant")
                        }
                    }

                    item {
                        PresetCommandRow(
                            title = "Ask AI: What is machine learning?",
                            description = "Inquiries Gemini directly on speech failure",
                            icon = Icons.Default.Psychology,
                            color = Color(0xFF80D0FF)
                        ) {
                            handleFinalSpokenText("What is machine learning?")
                        }
                    }

                    item {
                        PresetCommandRow(
                            title = "Navigate to Google",
                            description = "Command: \"Go to google.com\"",
                            icon = Icons.Default.Language,
                            color = Color(0xFF4285F4)
                        ) {
                            handleFinalSpokenText("go to google.com")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PresetCommandRow(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1D2C).copy(alpha = 0.7f)),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.3f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

fun processVoiceCommand(
    text: String,
    context: Context,
    viewModel: BrowserViewModel,
    tts: TextToSpeech?,
    onShowBookmarks: () -> Unit,
    onShowHistory: () -> Unit,
    onShowTabs: () -> Unit,
    onShowTheme: () -> Unit,
    onShowAi: () -> Unit,
    onClose: () -> Unit
) {
    val command = text.lowercase(Locale.ROOT).trim()

    fun speakAndExecute(message: String, action: () -> Unit = {}) {
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "voice_cmd")
        action()
    }

    when {
        command.contains("open bookmarks") || command.contains("show bookmarks") || command == "bookmarks" -> {
            speakAndExecute("Opening your bookmarks") {
                onShowBookmarks()
            }
        }
        command.contains("open history") || command.contains("show history") || command == "history" -> {
            speakAndExecute("Opening browsing history") {
                onShowHistory()
            }
        }
        command.contains("open theme") || command.contains("change theme") || command.contains("theme customization") -> {
            speakAndExecute("Launching theme and customization") {
                onShowTheme()
            }
        }
        command.contains("open tabs") || command.contains("show tabs") || command == "tabs" -> {
            speakAndExecute("Opening active tabs list") {
                onShowTabs()
            }
        }
        command.contains("open assistant") || command.contains("open ai") || command.contains("show ai") || command == "ai" || command.contains("assistant") -> {
            speakAndExecute("Activating Divine AI Companion") {
                onShowAi()
            }
        }
        command.contains("new tab") || command.contains("open new tab") -> {
            speakAndExecute("Creating a new tab") {
                viewModel.createNewTab()
                onClose()
            }
        }
        command.contains("close tab") -> {
            speakAndExecute("Closing current tab") {
                viewModel.selectedTabId.value?.let { viewModel.closeTab(it) }
                onClose()
            }
        }
        command == "back" || command.contains("go back") -> {
            speakAndExecute("Navigating back") {
                viewModel.triggerWebViewAction("go_back")
                onClose()
            }
        }
        command == "forward" || command.contains("go forward") -> {
            speakAndExecute("Navigating forward") {
                viewModel.triggerWebViewAction("go_forward")
                onClose()
            }
        }
        command == "reload" || command == "refresh" || command.contains("reload page") || command.contains("refresh page") -> {
            speakAndExecute("Reloading current page") {
                viewModel.triggerWebViewAction("reload")
                onClose()
            }
        }
        command.contains("private mode") || command.contains("incognito") || command.contains("go private") -> {
            speakAndExecute("Toggling private browsing mode") {
                viewModel.togglePrivateMode()
                onClose()
            }
        }
        command.contains("clear history") -> {
            speakAndExecute("Clearing browsing history") {
                viewModel.clearHistory()
            }
        }
        command.contains("tell me a joke") || command.contains("joke") -> {
            val jokes = listOf(
                "Why do programmers wear glasses? Because they can't C sharp!",
                "There are 10 types of people in the world: those who understand binary, and those who don't.",
                "How many programmers does it take to change a light bulb? None, that's a hardware problem!",
                "Why did the database administrator leave his wife? She had too many foreign keys!",
                "What is a programmer's favorite hangout place? Foo bar!"
            )
            val randomJoke = jokes.random()
            tts?.speak(randomJoke, TextToSpeech.QUEUE_FLUSH, null, "joke")
        }
        command.contains("who is your creator") || command.contains("who made you") || command.contains("about yourself") || command.contains("who are you") -> {
            val intro = "I am the Divine Voice Assistant, a high-fidelity speech interface integrated inside the Divine Browser. I was created to assist with voice web control and fast automation."
            tts?.speak(intro, TextToSpeech.QUEUE_FLUSH, null, "creator")
        }
        command.startsWith("go to ") -> {
            val site = command.removePrefix("go to ").trim()
            val url = if (site.contains(".")) site else "$site.com"
            speakAndExecute("Navigating to $url") {
                viewModel.navigateToInput(url)
                onClose()
            }
        }
        command.startsWith("open ") -> {
            val site = command.removePrefix("open ").trim()
            if (site == "bookmarks" || site == "history" || site == "tabs" || site == "theme" || site == "assistant" || site == "ai") {
                // already matched above
            } else {
                val url = if (site.contains(".")) site else "$site.com"
                speakAndExecute("Opening $url") {
                    viewModel.navigateToInput(url)
                    onClose()
                }
            }
        }
        command.startsWith("search ") || command.startsWith("search for ") -> {
            var search = command.removePrefix("search for ").trim()
            search = search.removePrefix("search ").trim()
            speakAndExecute("Searching Google for $search") {
                viewModel.navigateToInput(search)
                onClose()
            }
        }
        else -> {
            // General query: ask Gemini via Chat!
            speakAndExecute("Let's ask the AI Companion.") {
                viewModel.sendAiMessage(text)
                onShowAi()
                onClose()
            }
        }
    }
}

@Composable
fun AnimeGirlAvatar(
    voiceState: VoiceState,
    isTalking: Boolean,
    rmsValue: Float,
    modifier: Modifier = Modifier
) {
    // 1. Breathing up-and-down motion loop
    val infiniteTransition = rememberInfiniteTransition(label = "breathing")
    val breathingOffset by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathingOffset"
    )

    // 2. Twin-tail sway motion (sine wave of time)
    val swayAngle by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sway"
    )

    // 3. Ear twitch motion (random/frequent back and forth when LISTENING)
    val earTwitch by infiniteTransition.animateFloat(
        initialValue = -2f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (voiceState == VoiceState.LISTENING) 150 else 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "earTwitch"
    )

    // 4. Periodical Blinking logic
    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay((3000..6000).random().toLong())
            isBlinking = true
            kotlinx.coroutines.delay(120) // blink duration
            isBlinking = false
        }
    }

    // 5. Talking mouth-flap animation
    val mouthFlapProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(180, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mouthFlap"
    )

    // 6. Halo ring rotate animation
    val haloRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo"
    )

    Box(
        modifier = modifier
            .size(220.dp),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val centerX = width / 2
            val centerY = height / 2 + 15f // offset slightly down
            val scaleFactor = width / 200f // coordinate system based on 200x200 canvas

            // --- 1. Draw glowing magical cyber-halo behind her ---
            val haloColors = if (voiceState == VoiceState.LISTENING) {
                listOf(Color(0xFF00FFC4), Color(0x0000FFC4))
            } else {
                listOf(Color(0xFF6356E5), Color(0x006356E5))
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = haloColors,
                    center = Offset(centerX, centerY - 10f * scaleFactor),
                    radius = 95f * scaleFactor
                ),
                radius = 95f * scaleFactor,
                center = Offset(centerX, centerY - 10f * scaleFactor)
            )

            // Draw thin cyber ring lines with notches
            drawContext.canvas.save()
            drawContext.transform.rotate(haloRotation, Offset(centerX, centerY - 10f * scaleFactor))
            
            drawCircle(
                color = if (voiceState == VoiceState.LISTENING) Color(0xFF00FFC4).copy(alpha = 0.5f) else Color(0xFF6356E5).copy(alpha = 0.4f),
                radius = 80f * scaleFactor,
                center = Offset(centerX, centerY - 10f * scaleFactor),
                style = Stroke(width = 1.5f * scaleFactor, pathEffect = PathEffect.dashPathEffect(floatArrayOf(30f, 15f), 0f))
            )
            drawCircle(
                color = Color(0xFFFF79B0).copy(alpha = 0.3f),
                radius = 86f * scaleFactor,
                center = Offset(centerX, centerY - 10f * scaleFactor),
                style = Stroke(width = 1.0f * scaleFactor, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 25f), 0f))
            )
            drawContext.canvas.restore()

            // --- 2. Floating magical/sakura petals ---
            val petalColor = Color(0xFFFF85C0).copy(alpha = 0.6f)
            // Petal 1
            drawCircle(
                color = petalColor,
                radius = 4f * scaleFactor,
                center = Offset(centerX - 70f * scaleFactor, centerY - 45f * scaleFactor + (breathingOffset * 1.5f))
            )
            // Petal 2
            drawCircle(
                color = petalColor,
                radius = 3f * scaleFactor,
                center = Offset(centerX + 75f * scaleFactor, centerY - 25f * scaleFactor - (breathingOffset * 2f))
            )

            // --- 3. Twintails Swaying (Symmetrical back hair) ---
            val leftTailPath = Path().apply {
                val startX = centerX - 45f * scaleFactor
                val startY = centerY - 15f * scaleFactor + breathingOffset
                moveTo(startX, startY)
                val ctrlX1 = startX - 40f * scaleFactor + (swayAngle * 2)
                val ctrlY1 = startY + 40f * scaleFactor
                val ctrlX2 = startX - 30f * scaleFactor - (swayAngle * 2)
                val ctrlY2 = startY + 80f * scaleFactor
                val endX = startX - 25f * scaleFactor + swayAngle
                val endY = startY + 110f * scaleFactor
                cubicTo(ctrlX1, ctrlY1, ctrlX2, ctrlY2, endX, endY)
                lineTo(endX + 12f * scaleFactor, endY - 10f * scaleFactor)
                cubicTo(ctrlX2 + 8f, ctrlY2 - 10f, ctrlX1 + 10f, ctrlY1 + 10f, startX, startY)
            }
            val rightTailPath = Path().apply {
                val startX = centerX + 45f * scaleFactor
                val startY = centerY - 15f * scaleFactor + breathingOffset
                moveTo(startX, startY)
                val ctrlX1 = startX + 40f * scaleFactor - (swayAngle * 2)
                val ctrlY1 = startY + 40f * scaleFactor
                val ctrlX2 = startX + 30f * scaleFactor + (swayAngle * 2)
                val ctrlY2 = startY + 80f * scaleFactor
                val endX = startX + 25f * scaleFactor - swayAngle
                val endY = startY + 110f * scaleFactor
                cubicTo(ctrlX1, ctrlY1, ctrlX2, ctrlY2, endX, endY)
                lineTo(endX - 12f * scaleFactor, endY - 10f * scaleFactor)
                cubicTo(ctrlX2 - 8f, ctrlY2 - 10f, ctrlX1 - 10f, ctrlY1 + 10f, startX, startY)
            }
            val tailBrush = Brush.linearGradient(
                colors = listOf(Color(0xFF6C5DD3), Color(0xFFFF52AF)),
                start = Offset(centerX - 50f, centerY - 10f),
                end = Offset(centerX - 50f, centerY + 100f)
            )
            drawPath(path = leftTailPath, brush = tailBrush)
            drawPath(path = rightTailPath, brush = tailBrush)

            // --- 4. Cat/Animal Ears (Twitchable) ---
            val earSway = if (voiceState == VoiceState.LISTENING) earTwitch else 0f
            // Left Ear
            drawContext.canvas.save()
            drawContext.transform.rotate(earSway, Offset(centerX - 35f * scaleFactor, centerY - 55f * scaleFactor + breathingOffset))
            val leftEarPath = Path().apply {
                moveTo(centerX - 52f * scaleFactor, centerY - 45f * scaleFactor + breathingOffset)
                lineTo(centerX - 35f * scaleFactor, centerY - 72f * scaleFactor + breathingOffset)
                lineTo(centerX - 18f * scaleFactor, centerY - 40f * scaleFactor + breathingOffset)
                close()
            }
            val leftInnerEarPath = Path().apply {
                moveTo(centerX - 46f * scaleFactor, centerY - 44f * scaleFactor + breathingOffset)
                lineTo(centerX - 35f * scaleFactor, centerY - 64f * scaleFactor + breathingOffset)
                lineTo(centerX - 24f * scaleFactor, centerY - 41f * scaleFactor + breathingOffset)
                close()
            }
            drawPath(path = leftEarPath, color = Color(0xFF6C5DD3))
            drawPath(path = leftInnerEarPath, color = Color(0xFFFFB2D6))
            drawContext.canvas.restore()

            // Right Ear
            drawContext.canvas.save()
            drawContext.transform.rotate(-earSway, Offset(centerX + 35f * scaleFactor, centerY - 55f * scaleFactor + breathingOffset))
            val rightEarPath = Path().apply {
                moveTo(centerX + 18f * scaleFactor, centerY - 40f * scaleFactor + breathingOffset)
                lineTo(centerX + 35f * scaleFactor, centerY - 72f * scaleFactor + breathingOffset)
                lineTo(centerX + 52f * scaleFactor, centerY - 45f * scaleFactor + breathingOffset)
                close()
            }
            val rightInnerEarPath = Path().apply {
                moveTo(centerX + 24f * scaleFactor, centerY - 41f * scaleFactor + breathingOffset)
                lineTo(centerX + 35f * scaleFactor, centerY - 64f * scaleFactor + breathingOffset)
                lineTo(centerX + 46f * scaleFactor, centerY - 44f * scaleFactor + breathingOffset)
                close()
            }
            drawPath(path = rightEarPath, color = Color(0xFF6C5DD3))
            drawPath(path = rightInnerEarPath, color = Color(0xFFFFB2D6))
            drawContext.canvas.restore()

            // --- 5. Base Face Skin ---
            val faceY = centerY - 15f * scaleFactor + breathingOffset
            val faceRadiusX = 42f * scaleFactor
            val faceRadiusY = 40f * scaleFactor
            drawOval(
                color = Color(0xFFFFF1EB),
                topLeft = Offset(centerX - faceRadiusX, faceY - faceRadiusY),
                size = Size(faceRadiusX * 2, faceRadiusY * 2)
            )

            // --- 6. Cheeks & Blush ---
            val blushBrush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF85A1).copy(alpha = 0.5f), Color.Transparent),
                center = Offset(centerX - 24f * scaleFactor, faceY + 14f * scaleFactor),
                radius = 12f * scaleFactor
            )
            drawCircle(
                brush = blushBrush,
                center = Offset(centerX - 24f * scaleFactor, faceY + 14f * scaleFactor),
                radius = 12f * scaleFactor
            )
            val blushBrushRight = Brush.radialGradient(
                colors = listOf(Color(0xFFFF85A1).copy(alpha = 0.5f), Color.Transparent),
                center = Offset(centerX + 24f * scaleFactor, faceY + 14f * scaleFactor),
                radius = 12f * scaleFactor
            )
            drawCircle(
                brush = blushBrushRight,
                center = Offset(centerX + 24f * scaleFactor, faceY + 14f * scaleFactor),
                radius = 12f * scaleFactor
            )

            drawLine(
                color = Color(0xFFFF5282).copy(alpha = 0.6f),
                start = Offset(centerX - 26f * scaleFactor, faceY + 12f * scaleFactor),
                end = Offset(centerX - 21f * scaleFactor, faceY + 17f * scaleFactor),
                strokeWidth = 1.2f * scaleFactor
            )
            drawLine(
                color = Color(0xFFFF5282).copy(alpha = 0.6f),
                start = Offset(centerX - 22f * scaleFactor, faceY + 11f * scaleFactor),
                end = Offset(centerX - 17f * scaleFactor, faceY + 16f * scaleFactor),
                strokeWidth = 1.2f * scaleFactor
            )
            drawLine(
                color = Color(0xFFFF5282).copy(alpha = 0.6f),
                start = Offset(centerX + 18f * scaleFactor, faceY + 11f * scaleFactor),
                end = Offset(centerX + 23f * scaleFactor, faceY + 16f * scaleFactor),
                strokeWidth = 1.2f * scaleFactor
            )
            drawLine(
                color = Color(0xFFFF5282).copy(alpha = 0.6f),
                start = Offset(centerX + 22f * scaleFactor, faceY + 12f * scaleFactor),
                end = Offset(centerX + 27f * scaleFactor, faceY + 17f * scaleFactor),
                strokeWidth = 1.2f * scaleFactor
            )

            // --- 7. Eyes ---
            val eyeLeftX = centerX - 20f * scaleFactor
            val eyeRightX = centerX + 20f * scaleFactor
            val eyeY = faceY + 2f * scaleFactor

            if (isBlinking) {
                val leftBlinkPath = Path().apply {
                    moveTo(eyeLeftX - 10f * scaleFactor, eyeY + 1f * scaleFactor)
                    quadraticTo(eyeLeftX, eyeY + 4f * scaleFactor, eyeLeftX + 10f * scaleFactor, eyeY + 1f * scaleFactor)
                }
                val rightBlinkPath = Path().apply {
                    moveTo(eyeRightX - 10f * scaleFactor, eyeY + 1f * scaleFactor)
                    quadraticTo(eyeRightX, eyeY + 4f * scaleFactor, eyeRightX + 10f * scaleFactor, eyeY + 1f * scaleFactor)
                }
                drawPath(path = leftBlinkPath, color = Color(0xFF3F3F5F), style = Stroke(width = 3.5f * scaleFactor, cap = StrokeCap.Round))
                drawPath(path = rightBlinkPath, color = Color(0xFF3F3F5F), style = Stroke(width = 3.5f * scaleFactor, cap = StrokeCap.Round))
            } else {
                listOf(eyeLeftX, eyeRightX).forEach { eyeCenterX ->
                    val irisRadiusW = 9f * scaleFactor
                    val irisRadiusH = 14f * scaleFactor
                    val eyeRect = Rect(
                        topLeft = Offset(eyeCenterX - irisRadiusW, eyeY - irisRadiusH / 2 - 2f * scaleFactor),
                        bottomRight = Offset(eyeCenterX + irisRadiusW, eyeY + irisRadiusH / 2 + 2f * scaleFactor)
                    )

                    val irisBrush = Brush.linearGradient(
                        colors = listOf(Color(0xFF8B80F9), Color(0xFFFF5E97), Color(0xFF9E43E5)),
                        start = Offset(eyeCenterX, eyeY - 8f * scaleFactor),
                        end = Offset(eyeCenterX, eyeY + 8f * scaleFactor)
                    )
                    drawOval(brush = irisBrush, topLeft = eyeRect.topLeft, size = eyeRect.size)

                    drawCircle(
                        color = Color(0xFF281C4F),
                        radius = 4.5f * scaleFactor,
                        center = Offset(eyeCenterX, eyeY)
                    )

                    drawCircle(
                        color = Color.White,
                        radius = 2.5f * scaleFactor,
                        center = Offset(eyeCenterX - 3f * scaleFactor, eyeY - 4f * scaleFactor)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 1.2f * scaleFactor,
                        center = Offset(eyeCenterX + 3f * scaleFactor, eyeY + 3f * scaleFactor)
                    )

                    val eyelashPath = Path().apply {
                        moveTo(eyeCenterX - 11f * scaleFactor, eyeY - 7f * scaleFactor)
                        quadraticTo(eyeCenterX, eyeY - 11f * scaleFactor, eyeCenterX + 11f * scaleFactor, eyeY - 7f * scaleFactor)
                    }
                    drawPath(path = eyelashPath, color = Color(0xFF32284F), style = Stroke(width = 2.8f * scaleFactor, cap = StrokeCap.Round))

                    val browPath = Path().apply {
                        moveTo(eyeCenterX - 9f * scaleFactor, eyeY - 14f * scaleFactor)
                        quadraticTo(eyeCenterX, eyeY - 16f * scaleFactor, eyeCenterX + 8f * scaleFactor, eyeY - 13f * scaleFactor)
                    }
                    drawPath(path = browPath, color = Color(0xFF5D4BA0), style = Stroke(width = 1.5f * scaleFactor, cap = StrokeCap.Round))
                }
            }

            // Nose dot
            drawCircle(
                color = Color(0xFFE29F94),
                radius = 1.2f * scaleFactor,
                center = Offset(centerX, faceY + 11f * scaleFactor)
            )

            // --- 8. Mouth (Flapping Loop) ---
            val mouthY = faceY + 19f * scaleFactor
            if (isTalking) {
                val flapHeight = 2f * scaleFactor + (8f * scaleFactor * mouthFlapProgress)
                val flapWidth = 5f * scaleFactor + (2f * scaleFactor * (1f - mouthFlapProgress))
                drawOval(
                    color = Color(0xFFE25B6C),
                    topLeft = Offset(centerX - flapWidth, mouthY - flapHeight / 2),
                    size = Size(flapWidth * 2, flapHeight)
                )
                drawOval(
                    color = Color.White,
                    topLeft = Offset(centerX - flapWidth * 0.7f, mouthY - flapHeight / 2),
                    size = Size(flapWidth * 1.4f, 2.5f * scaleFactor)
                )
            } else {
                when (voiceState) {
                    VoiceState.LISTENING -> {
                        val mouthRadius = 4f * scaleFactor
                        drawCircle(
                            color = Color(0xFFE25B6C),
                            radius = mouthRadius,
                            center = Offset(centerX, mouthY)
                        )
                        drawOval(
                            color = Color.White,
                            topLeft = Offset(centerX - 2f * scaleFactor, mouthY - mouthRadius),
                            size = Size(4f * scaleFactor, 1.5f * scaleFactor)
                        )
                    }
                    VoiceState.PROCESSING -> {
                        val wavePath = Path().apply {
                            moveTo(centerX - 6f * scaleFactor, mouthY)
                            quadraticTo(centerX - 3f * scaleFactor, mouthY - 1.5f * scaleFactor, centerX, mouthY)
                            quadraticTo(centerX + 3f * scaleFactor, mouthY + 1.5f * scaleFactor, centerX + 6f * scaleFactor, mouthY)
                        }
                        drawPath(path = wavePath, color = Color(0xFF4C3C58), style = Stroke(width = 2f * scaleFactor, cap = StrokeCap.Round))
                    }
                    else -> {
                        val catMouthPath = Path().apply {
                            moveTo(centerX - 7f * scaleFactor, mouthY - 1f * scaleFactor)
                            quadraticTo(centerX - 3.5f * scaleFactor, mouthY + 2f * scaleFactor, centerX, mouthY)
                            quadraticTo(centerX + 3.5f * scaleFactor, mouthY + 2f * scaleFactor, centerX + 7f * scaleFactor, mouthY - 1f * scaleFactor)
                        }
                        drawPath(path = catMouthPath, color = Color(0xFF4C3C58), style = Stroke(width = 2.2f * scaleFactor, cap = StrokeCap.Round))
                    }
                }
            }

            // --- 9. Front Hair / Cute Bangs ---
            val hairColorStart = Color(0xFF6C5DD3)
            val hairColorEnd = Color(0xFFDF5CA2)
            val hairBrush = Brush.linearGradient(
                colors = listOf(hairColorStart, hairColorEnd),
                start = Offset(centerX, faceY - 45f * scaleFactor),
                end = Offset(centerX, faceY + 18f * scaleFactor)
            )

            val bangsPath = Path().apply {
                moveTo(centerX - 42f * scaleFactor, faceY - 18f * scaleFactor)
                cubicTo(centerX - 40f * scaleFactor, faceY - 35f * scaleFactor, centerX - 18f * scaleFactor, faceY - 35f * scaleFactor, centerX, faceY - 35f * scaleFactor)
                cubicTo(centerX + 18f * scaleFactor, faceY - 35f * scaleFactor, centerX + 40f * scaleFactor, faceY - 35f * scaleFactor, centerX + 42f * scaleFactor, faceY - 18f * scaleFactor)
                lineTo(centerX + 37f * scaleFactor, faceY)
                quadraticTo(centerX + 28f * scaleFactor, faceY - 6f * scaleFactor, centerX + 26f * scaleFactor, faceY - 16f * scaleFactor)
                lineTo(centerX + 18f * scaleFactor, faceY + 1f * scaleFactor)
                quadraticTo(centerX + 14f * scaleFactor, faceY - 10f * scaleFactor, centerX + 11f * scaleFactor, faceY - 20f * scaleFactor)
                lineTo(centerX, faceY - 2f * scaleFactor)
                quadraticTo(centerX - 2f * scaleFactor, faceY - 10f * scaleFactor, centerX - 7f * scaleFactor, faceY - 18f * scaleFactor)
                lineTo(centerX - 18f * scaleFactor, faceY + 2f * scaleFactor)
                quadraticTo(centerX - 15f * scaleFactor, faceY - 10f * scaleFactor, centerX - 12f * scaleFactor, faceY - 20f * scaleFactor)
                lineTo(centerX - 37f * scaleFactor, faceY)
                quadraticTo(centerX - 28f * scaleFactor, faceY - 6f * scaleFactor, centerX - 26f * scaleFactor, faceY - 16f * scaleFactor)
                close()
            }
            drawPath(path = bangsPath, brush = hairBrush)

            val shinePath = Path().apply {
                moveTo(centerX - 25f * scaleFactor, faceY - 28f * scaleFactor)
                lineTo(centerX + 25f * scaleFactor, faceY - 28f * scaleFactor)
            }
            drawPath(
                path = shinePath,
                color = Color.White.copy(alpha = 0.35f),
                style = Stroke(width = 2.5f * scaleFactor, pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 10f), 0f))
            )
        }
    }
}
