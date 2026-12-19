package com.example.chatgpttvpopup

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to ChatGPT TV Pop-up")
        }
        runCatching { speechLauncher.launch(intent) }
    }
}

@Composable
private fun TvAssistantScreen(speechText: String, onVoice: () -> Unit) {
    var message by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Ready") }
    MaterialTheme(colorScheme = darkColorScheme()) {
        Row(
            Modifier.fillMaxSize().background(Color(0xFF090B12)).padding(34.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                Modifier.fillMaxWidth(0.82f).background(Color(0xFF171B29), RoundedCornerShape(28.dp)).padding(30.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text("CHATGPT TV", color = Color(0xFFB7C5FF), fontSize = 15.sp, fontWeight = FontWeight.Bold)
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
                Text("Prototype 0.1.0", color = Color(0xFF707A96), fontSize = 12.sp)
            }
        }
    }
}
