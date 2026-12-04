package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.GurujiAvatar
import com.example.viewmodel.AiChatState
import com.example.viewmodel.EceViewModel
import com.example.viewmodel.GurujiTeachingMode
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

private enum class VoiceLocaleOption(
    val label: String,
    val bcp47: String,
    val ttsLocale: Locale
) {
    HINGLISH("Hinglish (en-IN)", "en-IN", Locale.forLanguageTag("en-IN")),
    HINDI("Hindi (hi-IN)", "hi-IN", Locale.forLanguageTag("hi-IN")),
    ENGLISH("English (en-US)", "en-US", Locale.US)
}

private fun speechErrorToMessage(error: Int): String = when (error) {
    SpeechRecognizer.ERROR_AUDIO -> "Audio recording error. Check microphone."
    SpeechRecognizer.ERROR_CLIENT -> "Voice recognition stopped."
    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission required for voice input."
    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network error during voice recognition. Check connection or type your question."
    SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized. Speak clearly in Hinglish, Hindi, or English and try again."
    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech recognizer is busy. Wait a moment and retry."
    SpeechRecognizer.ERROR_SERVER -> "Speech recognition server unavailable."
    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected before timeout. Tap mic and speak immediately."
    else -> "Voice input error (code $error). Try again or type your question."
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiGurujiScreen(
    viewModel: EceViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val selectedMode by viewModel.selectedMode.collectAsStateWithLifecycle()
    val webSearchEnabled by viewModel.webSearchGroundingEnabled.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()

    var inputText by rememberSaveable { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var micPermissionError by remember { mutableStateOf<String?>(null) }
    var activeRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }

    var selectedVoiceLocaleName by rememberSaveable(userProfile.preferredLanguage) {
        mutableStateOf(
            when (userProfile.preferredLanguage) {
                "Hindi" -> VoiceLocaleOption.HINDI.name
                "English" -> VoiceLocaleOption.ENGLISH.name
                else -> VoiceLocaleOption.HINGLISH.name
            }
        )
    }
    val voiceLocale = remember(selectedVoiceLocaleName) {
        VoiceLocaleOption.entries.firstOrNull { it.name == selectedVoiceLocaleName } ?: VoiceLocaleOption.HINGLISH
    }

    val listState = rememberLazyListState()

    // Lazy Text-To-Speech for Voice Teacher Mode (avoid cold-binding TTS engine unless enabled)
    var ttsReady by remember { mutableStateOf(false) }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }

    LaunchedEffect(userProfile.voiceTeacherEnabled) {
        if (userProfile.voiceTeacherEnabled && tts == null) {
            var engine: TextToSpeech? = null
            engine = TextToSpeech(context) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    engine?.language = voiceLocale.ttsLocale
                    ttsReady = true
                }
            }
            tts = engine
        }
    }

    LaunchedEffect(ttsReady, voiceLocale) {
        if (ttsReady) {
            tts?.language = voiceLocale.ttsLocale
        }
    }

    fun stopActiveSpeechInput() {
        runCatching {
            activeRecognizer?.stopListening()
            activeRecognizer?.destroy()
        }
        activeRecognizer = null
        isListening = false
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                tts?.stop()
                stopActiveSpeechInput()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            stopActiveSpeechInput()
            tts?.stop()
            tts?.shutdown()
            tts = null
            ttsReady = false
        }
    }

    GurujiVoiceSpeakerEffect(
        aiStateFlow = viewModel.aiState,
        voiceTeacherEnabled = userProfile.voiceTeacherEnabled,
        ttsReady = ttsReady,
        tts = tts
    )

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    fun startSpeechRecognition() {
        if (isListening) {
            stopActiveSpeechInput()
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            micPermissionError = "Speech recognition service is not available on this device."
            return
        }
        stopActiveSpeechInput()
        micPermissionError = null
        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        activeRecognizer = recognizer
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { isListening = true }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) {
                isListening = false
                if (error != SpeechRecognizer.ERROR_CLIENT) {
                    micPermissionError = speechErrorToMessage(error)
                }
                runCatching { recognizer.destroy() }
                if (activeRecognizer === recognizer) {
                    activeRecognizer = null
                }
            }
            override fun onResults(results: Bundle?) {
                isListening = false
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!spoken.isNullOrBlank()) {
                    inputText = spoken
                    micPermissionError = null
                }
                runCatching { recognizer.destroy() }
                if (activeRecognizer === recognizer) {
                    activeRecognizer = null
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, voiceLocale.bcp47)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, voiceLocale.bcp47)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your ECE question (${voiceLocale.label})...")
        }
        recognizer.startListening(intent)
    }

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            micPermissionError = null
            startSpeechRecognition()
        } else {
            micPermissionError = "Microphone permission denied. Type your question or grant mic access in Settings."
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GurujiAvatar(size = 34.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = "Guruji AI Teacher", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = if (webSearchEnabled) "Master Book + Google Search Grounding" else "Grounded in 49-Page Master Book",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val next = !userProfile.voiceTeacherEnabled
                            viewModel.toggleVoiceTeacher(next)
                            if (!next) tts?.stop()
                        },
                        modifier = Modifier.testTag("voice_teacher_toggle")
                    ) {
                        Icon(
                            imageVector = if (userProfile.voiceTeacherEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = if (userProfile.voiceTeacherEnabled) "Disable Voice Teacher" else "Enable Voice Teacher"
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 8.dp, modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                Column {
                    if (micPermissionError != null) {
                        Text(
                            text = micPermissionError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                if (isListening) {
                                    stopActiveSpeechInput()
                                } else {
                                    val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                    if (hasMic) {
                                        startSpeechRecognition()
                                    } else {
                                        micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            },
                            modifier = Modifier.testTag("voice_mic_button")
                        ) {
                            Icon(
                                imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                                contentDescription = if (isListening) "Stop Voice Input" else "Speak Question",
                                tint = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = {
                                Text(
                                    if (selectedMode == GurujiTeachingMode.TEACH_IT_BACK)
                                        "Explain a topic to Guruji..."
                                    else "Ask Guruji (formula, PYQ, viva, circuit)..."
                                )
                            },
                            modifier = Modifier.weight(1f).testTag("guruji_input_field"),
                            maxLines = 4
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = {
                                if (inputText.isNotBlank()) {
                                    viewModel.askGuruji(inputText, selectedMode)
                                    inputText = ""
                                }
                            },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("guruji_send_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Voice, Google Search Grounding & TTS Language Selector Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = webSearchEnabled,
                    onClick = { viewModel.setWebSearchGroundingEnabled(!webSearchEnabled) },
                    leadingIcon = {
                        Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("Book + Google Search", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("web_search_grounding_chip")
                )
                Text("Voice:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                VoiceLocaleOption.entries.forEach { opt ->
                    FilterChip(
                        selected = voiceLocale == opt,
                        onClick = { selectedVoiceLocaleName = opt.name },
                        label = { Text(opt.label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            // 10 Teaching Modes Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GurujiTeachingMode.entries.forEach { mode ->
                    FilterChip(
                        selected = selectedMode == mode,
                        onClick = { viewModel.setTeachingMode(mode) },
                        label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(
                    items = messages,
                    key = { it.id },
                    contentType = { if (it.sender == "Guruji") "guruji_msg" else "student_msg" }
                ) { msg ->
                    val isGuruji = msg.sender == "Guruji"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isGuruji) Arrangement.Start else Arrangement.End
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = when {
                                msg.isError -> MaterialTheme.colorScheme.errorContainer
                                isGuruji -> MaterialTheme.colorScheme.surface
                                else -> MaterialTheme.colorScheme.primary
                            },
                            tonalElevation = if (isGuruji) 2.dp else 0.dp,
                            modifier = Modifier.widthIn(max = 320.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "${msg.sender} • ${msg.mode}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isGuruji) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary
                                )
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = when {
                                        msg.isError -> MaterialTheme.colorScheme.onErrorContainer
                                        isGuruji -> MaterialTheme.colorScheme.onSurface
                                        else -> MaterialTheme.colorScheme.onPrimary
                                    }
                                )
                                if (isGuruji && msg.citations.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        msg.citations.forEach { cit ->
                                            Surface(
                                                color = MaterialTheme.colorScheme.secondaryContainer,
                                                shape = MaterialTheme.shapes.small
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(11.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = "${cit.subjectCode} PDF p.${cit.pdfPage}",
                                                        style = MaterialTheme.typography.labelSmall
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "guruji_ai_status", contentType = "ai_status") {
                    GurujiAiStatusCard(aiStateFlow = viewModel.aiState)
                }
            }
        }
    }
}

@Composable
private fun GurujiVoiceSpeakerEffect(
    aiStateFlow: StateFlow<AiChatState>,
    voiceTeacherEnabled: Boolean,
    ttsReady: Boolean,
    tts: TextToSpeech?
) {
    val aiState by aiStateFlow.collectAsStateWithLifecycle()
    LaunchedEffect(aiState, voiceTeacherEnabled, ttsReady) {
        if (voiceTeacherEnabled && ttsReady && aiState is AiChatState.Success) {
            val cleanText = (aiState as AiChatState.Success).text.take(800)
            tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "guruji_reply")
        }
    }
}

@Composable
private fun GurujiAiStatusCard(aiStateFlow: StateFlow<AiChatState>) {
    when (val s = aiStateFlow.collectAsStateWithLifecycle().value) {
        is AiChatState.Loading -> {
            Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.medium) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Guruji is searching Master Book & thinking...", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        is AiChatState.Streaming -> {
            Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.medium) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Guruji (Streaming...)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(s.text, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        else -> Unit
    }
}
