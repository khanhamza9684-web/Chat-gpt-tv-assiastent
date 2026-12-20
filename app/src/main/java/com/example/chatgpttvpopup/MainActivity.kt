package com.example.chatgpttvpopup

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Locale

class MainActivity : ComponentActivity() {
    private var speechResult by mutableStateOf("")
    private val speechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        speechResult = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
    }
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) startSpeech() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TvAssistantScreen(speechText = speechResult, onVoice = {
                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) startSpeech()
                else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            })
        }
    }

    private fun startSpeech() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to NOVA")
        }
        runCatching { speechLauncher.launch(intent) }
    }
}

@Composable
private fun TvAssistantScreen(speechText: String, onVoice: () -> Unit) {
    var message by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Ready") }
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(2300)
        showSplash = false
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Box(
            Modifier.fillMaxSize().background(Color(0xFF090B12)),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = showSplash,
                enter = fadeIn(tween(300)) + scaleIn(initialScale = 0.88f, animationSpec = tween(600, easing = FastOutSlowInEasing)),
                exit = fadeOut(tween(350))
            ) {
                CrunchBiteIntro()
            }

            AnimatedVisibility(
                visible = !showSplash,
                enter = fadeIn(tween(500)) + scaleIn(initialScale = 0.96f, animationSpec = tween(500))
            ) {
                Row(
                    Modifier.fillMaxSize().padding(34.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        Modifier.fillMaxWidth(0.82f).background(Color(0xFF171B29), RoundedCornerShape(28.dp)).padding(30.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            AssistantLogo(size = 48.dp)
                            Text("NOVA", color = Color(0xFFB7C5FF), fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                        }
                        Text("Your TV assistant", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Voice input is available on supported devices. AI replies need a secure service connection.",
                            color = Color(0xFFB8BED0), fontSize = 17.sp
                        )
                        OutlinedTextField(
                            value = if (speechText.isNotBlank()) speechText else message,
                            onValueChange = { message = it },
                            label = { Text("Ask something") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Button(onClick = onVoice) { Text("Speak") }
                            OutlinedButton(onClick = { status = "Prototype: AI service is not connected yet." }) { Text("Send") }
                        }
                        Text(status, color = Color(0xFF9FA8C5), fontSize = 14.sp)
                        Text("NOVA • Prototype 0.4.0", color = Color(0xFF707A96), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

/** NOVA splash: original geometric N mark with an orbital accent. */
@Composable
private fun CrunchBiteIntro() {
    var reveal by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        delay(250)
        reveal = 1
        delay(450)
        reveal = 2
    }
    val titleAlpha by animateFloatAsState(
        targetValue = if (reveal >= 1) 1f else 0f,
        animationSpec = tween(650),
        label = "novaTitle"
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AssistantLogo(size = 132.dp)
        Text(
            "NOVA",
            color = Color.White.copy(alpha = titleAlpha),
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 7.sp
        )
        Text(
            "YOUR TV. YOUR AI.",
            color = Color(0xFFADB8D4),
            fontSize = 14.sp,
            letterSpacing = 2.4.sp
        )
        Text(
            if (reveal < 2) "A new way to ask." else "Ready to help",
            color = Color(0xFF7DDACB),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun AssistantLogo(size: Dp) {
    Box(
        Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.linearGradient(listOf(Color(0xFF101B3C), Color(0xFF28164D))),
                CircleShape
            )
        )
        // Original NOVA mark: a bold geometric N with a slim orbital arc.
        Text(
            "N",
            color = Color(0xFFEAF0FF),
            fontSize = (size.value * 0.58f).sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-2).sp
        )
        Box(
            Modifier.fillMaxWidth(0.88f).height((size.value * 0.12f).dp)
                .offset(y = (size.value * 0.27f).dp)
                .background(
                    Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFF62C9FF), Color(0xFF9B73FF), Color.Transparent)),
                    RoundedCornerShape(100)
                )
        )
    }
}
