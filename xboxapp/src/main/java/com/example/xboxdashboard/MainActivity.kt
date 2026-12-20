package com.example.xboxdashboard

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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

data class TvApp(val label: String, val packageName: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (
            android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or
            android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        )
        val prefs = getSharedPreferences("xbox_dashboard", MODE_PRIVATE)
        val apps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            .mapNotNull { info ->
                val launch = packageManager.getLaunchIntentForPackage(info.packageName)
                val label = packageManager.getApplicationLabel(info).toString()
                val gameCategory = android.content.pm.ApplicationInfo.CATEGORY_GAME
                val gamingKeywords = listOf(
                    "xbox", "xblink", "xcloud", "cloud gaming", "cloud game",
                    "geforce now", "nvidia games", "steam", "boosteroid",
                    "blacknut", "amazon luna", "game", "gaming", "play games"
                )
                val isGamingApp = info.category == gameCategory ||
                    gamingKeywords.any { key ->
                        label.contains(key, ignoreCase = true) ||
                        info.packageName.contains(key.replace(" ", ""), ignoreCase = true)
                    }
                if (launch == null || info.packageName == packageName || !isGamingApp) null
                else TvApp(label, info.packageName)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
        setContent {
            XboxDashboard(
                apps = apps,
                initialFavorites = prefs.getStringSet("favorites", emptySet()) ?: emptySet(),
                initialTheme = prefs.getString("theme", "Series X|S") ?: "Series X|S",
                onSaveFavorites = { prefs.edit().putStringSet("favorites", it.toSet()).apply() },
                onSaveTheme = { prefs.edit().putString("theme", it).apply() },
                onLaunchPackage = { launchPackage(it) },
                onOpenBrowser = { openUrl("https://www.google.com") },
                onOpenStore = { openUrl("https://www.xbox.com/en-IN/games/store") }
            )
        }
    }

    private fun launchPackage(packageName: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) startActivity(launch)
    }

    private fun openUrl(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)))
    }
}

@Composable
private fun XboxDashboard(
    apps: List<TvApp>,
    initialFavorites: Set<String>,
    initialTheme: String,
    onSaveFavorites: (Set<String>) -> Unit,
    onSaveTheme: (String) -> Unit,
    onLaunchPackage: (String) -> Unit,
    onOpenBrowser: () -> Unit,
    onOpenStore: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("HOME") }
    var favorites by remember { mutableStateOf(initialFavorites) }
    var theme by remember { mutableStateOf(initialTheme) }
    var notice by remember { mutableStateOf("Ready to play") }
    val accent = when (theme) {
        "Original Xbox" -> Color(0xFF76B900)
        "Xbox One" -> Color(0xFF31A85A)
        else -> Green
    }
    MaterialTheme(colorScheme = androidx.compose.material3.darkColorScheme()) {
        Surface(Modifier.fillMaxSize(), color = Background) {
            Column(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(accent.copy(alpha = 0.18f), Background))
                ).padding(horizontal = 42.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("X", color = accent, fontSize = 38.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.width(12.dp))
                    Text("XBOX", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                    Spacer(Modifier.weight(1f))
                    Text(theme.uppercase(), color = Color(0xFF9EAAA1), fontSize = 11.sp, letterSpacing = 2.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("HOME", "MY GAMES", "FAVOURITES", "STORE", "BROWSER", "SETTINGS").forEach { tab ->
                        NavChip(tab, selectedTab == tab, accent) { selectedTab = tab }
                    }
                }
                when (selectedTab) {
                    "MY GAMES" -> AppLibrary(apps, favorites, accent, onLaunchPackage) { pkg ->
                        favorites = if (pkg in favorites) favorites - pkg else favorites + pkg
                        onSaveFavorites(favorites)
                    }
                    "FAVOURITES" -> {
                        val favApps = apps.filter { it.packageName in favorites }
                        AppLibrary(favApps, favorites, accent, onLaunchPackage) { pkg ->
                            favorites = favorites - pkg
                            onSaveFavorites(favorites)
                        }
                    }
                    "SETTINGS" -> {
                        Column(Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                            Text("PERSONALIZE YOUR XBOX", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                            Text("STARTUP & DASHBOARD THEME", color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            listOf("Original Xbox", "Xbox One", "Series X|S").forEach { option ->
                                NavChip(option, theme == option, accent) {
                                    theme = option
                                    onSaveTheme(option)
                                }
                            }
                            Text("Your selected theme is saved on this TV and used for the dashboard appearance.", color = Color(0xFFB4C0B7), fontSize = 15.sp)
                            Text("Note: this changes the dashboard theme; a full animated boot sequence is not included yet.", color = Color(0xFF8F9B92), fontSize = 13.sp)
                        }
                    }
                    else -> {
                        Column(Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                when (selectedTab) {
                                    "STORE" -> "DISCOVER GAMES"
                                    "BROWSER" -> "WEB & CLOUD GAMING"
                                    else -> "WELCOME BACK"
                                }, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold
                            )
                            Text(
                                when (selectedTab) {
                                    "STORE" -> "Browse the official Xbox Store in your region."
                                    "BROWSER" -> "Open websites and supported cloud gaming services."
                                    else -> "Your games, streaming apps and entertainment in one place."
                                }, color = Color(0xFFB4C0B7), fontSize = 16.sp
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
                                item { GameTile("XBLink", "PREFERRED STREAMING", "Open XBLink", accent) { launchByLabel(apps, "xblink", onLaunchPackage) } }
                                item { GameTile("XBOX STORE", "OFFICIAL STORE", "Browse games", Color(0xFF267A42), onOpenStore) }
                                item { GameTile("BROWSER", "WEB BROWSING", "Open browser", Color(0xFF315C45), onOpenBrowser) }
                                item { GameTile("MY GAMES", "GAME LIBRARY", "${apps.size} launchable apps", Color(0xFF263C30)) { selectedTab = "MY GAMES" } }
                                item { GameTile("FAVOURITES", "SAVED GAMES", "${favorites.size} saved", Color(0xFF314A38)) { selectedTab = "FAVOURITES" } }
                            }
                            Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("QUICK ACCESS", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                                    Text(notice, color = Color.White, fontSize = 16.sp)
                                }
                                Text("A  SELECT", color = Color(0xFF9EAAA1), fontSize = 11.sp)
                            }
                        }
                    }
                }
                Text("Xbox dashboard 0.2.0  •  Use your remote or controller", color = Color(0xFF758078), fontSize = 12.sp)
            }
        }
    }
}

private fun launchByLabel(apps: List<TvApp>, match: String, launch: (String) -> Unit) {
    val app = apps.firstOrNull { it.label.contains(match, ignoreCase = true) || it.packageName.contains(match, ignoreCase = true) }
    if (app != null) launch(app.packageName)
}

@Composable
private fun AppLibrary(
    apps: List<TvApp>,
    favorites: Set<String>,
    accent: Color,
    onLaunch: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(if (apps.isEmpty()) "NO APPS FOUND" else "YOUR GAMES & APPS", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Only detected games and cloud-gaming apps are shown. Use the star to add or remove a favourite.", color = Color(0xFFB4C0B7), fontSize = 14.sp)
        if (apps.isEmpty()) {
            Text("No launchable apps were found on this TV.", color = Color.White, fontSize = 16.sp)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(apps, key = { it.packageName }) { app ->
                    Row(
                        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(10.dp))
                            .border(1.dp, Color(0xFF344239), RoundedCornerShape(10.dp))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f).clickable { onLaunch(app.packageName) }.focusable()) {
                            Text(app.label, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text(app.packageName, color = Color(0xFF89968D), fontSize = 10.sp)
                        }
                        Text(if (app.packageName in favorites) "★" else "☆", color = accent, fontSize = 26.sp,
                            modifier = Modifier.clickable { onToggleFavorite(app.packageName) }.focusable().padding(horizontal = 12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun NavChip(label: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val active = selected || focused
    Box(
        Modifier.onFocusChanged { focused = it.isFocused }
            .background(if (active) accent.copy(alpha = 0.2f) else Panel, RoundedCornerShape(9.dp))
            .border(if (active) 2.dp else 1.dp, if (active) accent else Color(0xFF344239), RoundedCornerShape(9.dp))
            .clickable(onClick = onClick).focusable().padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(label, color = if (active) Color.White else Color(0xFFB7C1BA), fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun GameTile(title: String, subtitle: String, action: String, accent: Color, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Column(
        Modifier.width(220.dp).height(190.dp).onFocusChanged { focused = it.isFocused }
            .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.9f), Panel)), RoundedCornerShape(15.dp))
            .border(if (focused) 3.dp else 1.dp, if (focused) Color.White else Color(0xFF3A4B40), RoundedCornerShape(15.dp))
            .clickable(onClick = onClick).focusable().padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(subtitle, color = Color.White.copy(alpha = 0.78f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text(title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Text(action.uppercase(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
