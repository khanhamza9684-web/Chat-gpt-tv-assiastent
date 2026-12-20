package com.example.xboxdashboard

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Green = Color(0xFF20C65A)
private val Background = Color(0xFF090D0A)
private val Panel = Color(0xFF151D18)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (
            android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or
            android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        )
        setContent { XboxDashboard(
            onOpenXbLink = { launchPackage("com.xblink") },
            onOpenBrowser = { openBrowser() },
            onOpenStore = { openStore() }
        ) }
    }

    private fun launchPackage(packageName: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) startActivity(launch)
        else startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/search?q=XBLink&c=apps")))
    }

    private fun openBrowser() {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")))
    }

    private fun openStore() {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.xbox.com/en-IN/games/store")))
    }
}

@Composable
private fun XboxDashboard(
    onOpenXbLink: () -> Unit,
    onOpenBrowser: () -> Unit,
    onOpenStore: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("HOME") }
    var notice by remember { mutableStateOf("Ready to play") }
    MaterialTheme(colorScheme = androidx.compose.material3.darkColorScheme()) {
        Surface(Modifier.fillMaxSize(), color = Background) {
            Column(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color(0xFF17251B), Background))
                ).padding(horizontal = 54.dp, vertical = 30.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("X", color = Green, fontSize = 38.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.width(12.dp))
                    Text("XBOX", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                    Spacer(Modifier.weight(1f))
                    Text("GAMING DASHBOARD", color = Color(0xFF9EAAA1), fontSize = 12.sp, letterSpacing = 2.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf("HOME", "MY GAMES", "STORE", "BROWSER", "SETTINGS").forEach { tab ->
                        NavChip(tab, selectedTab == tab) {
                            selectedTab = tab
                            notice = when (tab) {
                                "STORE" -> "Select Xbox Store below to open the official regional store."
                                "BROWSER" -> "Open the web browser below."
                                "MY GAMES" -> "Your installed games will appear here as they are added."
                                "SETTINGS" -> "Settings and startup themes are planned for the next build."
                                else -> "Ready to play"
                            }
                        }
                    }
                }
                Column(Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        when (selectedTab) {
                            "MY GAMES" -> "YOUR LIBRARY"
                            "STORE" -> "DISCOVER GAMES"
                            "BROWSER" -> "WEB & CLOUD GAMING"
                            "SETTINGS" -> "PERSONALIZE"
                            else -> "WELCOME BACK"
                        },
                        color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold
                    )
                    Text(
                        when (selectedTab) {
                            "MY GAMES" -> "Launch compatible apps and games installed on this TV."
                            "STORE" -> "Browse the official Xbox Store in your region."
                            "BROWSER" -> "Open websites and supported cloud gaming services."
                            "SETTINGS" -> "More dashboard settings are coming in future updates."
                            else -> "Your games, streaming apps and entertainment in one place."
                        },
                        color = Color(0xFFB4C0B7), fontSize = 16.sp
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
                        item {
                            GameTile("XBLink", "PREFERRED STREAMING", "Open XBLink", Green, onOpenXbLink)
                        }
                        item {
                            GameTile("XBOX STORE", "OFFICIAL STORE", "Browse games", Color(0xFF267A42), onOpenStore)
                        }
                        item {
                            GameTile("BROWSER", "WEB BROWSING", "Open browser", Color(0xFF315C45), onOpenBrowser)
                        }
                        item {
                            GameTile("MY GAMES", "GAME LIBRARY", "Coming soon", Color(0xFF263C30)) {
                                notice = "Game library scanning is not included in this first build."
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("QUICK ACCESS", color = Green, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                            Text(notice, color = Color.White, fontSize = 16.sp)
                        }
                        Text("A", color = Green, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("  SELECT", color = Color(0xFF9EAAA1), fontSize = 11.sp)
                    }
                }
                Text("Xbox dashboard prototype 0.1.0  •  Use your remote or controller", color = Color(0xFF758078), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun NavChip(label: String, selected: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val active = selected || focused
    Box(
        Modifier
            .onFocusChanged { focused = it.isFocused }
            .background(if (active) Green.copy(alpha = 0.18f) else Panel, RoundedCornerShape(9.dp))
            .border(if (active) 2.dp else 1.dp, if (active) Green else Color(0xFF344239), RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .focusable()
            .padding(horizontal = 16.dp, vertical = 11.dp)
    ) {
        Text(label, color = if (active) Color.White else Color(0xFFB7C1BA), fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun GameTile(
    title: String,
    subtitle: String,
    action: String,
    accent: Color,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    Column(
        Modifier
            .width(230.dp)
            .height(205.dp)
            .onFocusChanged { focused = it.isFocused }
            .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.9f), Panel)), RoundedCornerShape(15.dp))
            .border(if (focused) 3.dp else 1.dp, if (focused) Color.White else Color(0xFF3A4B40), RoundedCornerShape(15.dp))
            .clickable(onClick = onClick)
            .focusable()
            .padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(subtitle, color = Color.White.copy(alpha = 0.78f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text(title, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black)
        Text(action.uppercase(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
