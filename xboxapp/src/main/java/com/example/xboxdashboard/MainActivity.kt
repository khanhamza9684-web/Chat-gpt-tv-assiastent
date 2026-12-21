package com.example.xboxdashboard

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private val Green = Color(0xFF20C65A)
private val Background = Color(0xFF090D0A)
private val Panel = Color(0xFF151D18)

data class CloudGame(
    val id: Long,
    val title: String,
    val serviceName: String,
    val servicePackage: String,
    val launchLink: String,
    val coverUrl: String,
    val favorite: Boolean
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (
            android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or
            android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        )
        val prefs = getSharedPreferences("xbox_dashboard", MODE_PRIVATE)
        setContent {
            var games by remember { mutableStateOf(loadGames(prefs.getString("cloud_games", "[]") ?: "[]")) }
            fun save(next: List<CloudGame>) {
                games = next
                prefs.edit().putString("cloud_games", encodeGames(next)).apply()
            }
            XboxDashboard(
                games = games,
                onSave = ::save,
                onLaunch = { game ->
                    try {
                        if (game.launchLink.isNotBlank()) {
                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(game.launchLink)))
                        } else if (game.servicePackage.isNotBlank()) {
                            val launch = packageManager.getLaunchIntentForPackage(game.servicePackage)
                            if (launch != null) startActivity(launch)
                            else showMessage("Service app not installed: ${game.serviceName}")
                        } else {
                            showMessage("Add the cloud service package or a game launch link first.")
                        }
                    } catch (_: Exception) {
                        showMessage("Could not open this game or service. Check its launch link and app package.")
                    }
                },
                onOpenStore = { openUrl("https://www.xbox.com/en-IN/games/store") },
                onOpenBrowser = { openUrl("https://www.google.com") }
            )
        }
    }

    private fun showMessage(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_LONG).show()
    }

    private fun openUrl(url: String) {
        try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        catch (_: Exception) { showMessage("No browser is available.") }
    }
}

private fun encodeGames(games: List<CloudGame>): String {
    val array = JSONArray()
    games.forEach { g ->
        array.put(JSONObject().apply {
            put("id", g.id); put("title", g.title); put("serviceName", g.serviceName)
            put("servicePackage", g.servicePackage); put("launchLink", g.launchLink)
            put("coverUrl", g.coverUrl); put("favorite", g.favorite)
        })
    }
    return array.toString()
}

private fun loadGames(raw: String): List<CloudGame> = try {
    val array = JSONArray(raw)
    (0 until array.length()).map { i ->
        val o = array.getJSONObject(i)
        CloudGame(o.optLong("id", i.toLong()), o.optString("title"), o.optString("serviceName"),
            o.optString("servicePackage"), o.optString("launchLink"), o.optString("coverUrl"),
            o.optBoolean("favorite", false))
    }
} catch (_: Exception) { emptyList() }

@Composable
private fun XboxDashboard(
    games: List<CloudGame>,
    onSave: (List<CloudGame>) -> Unit,
    onLaunch: (CloudGame) -> Unit,
    onOpenStore: () -> Unit,
    onOpenBrowser: () -> Unit
) {
    var tab by remember { mutableStateOf("HOME") }
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<CloudGame?>(null) }
    var theme by remember { mutableStateOf("Series X|S") }
    val accent = when (theme) {
        "Original Xbox" -> Color(0xFF76B900)
        "Xbox One" -> Color(0xFF31A85A)
        else -> Green
    }
    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(Modifier.fillMaxSize(), color = Background) {
            Column(
                Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(accent.copy(alpha = .16f), Background)))
                    .padding(horizontal = 38.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(17.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("X", color = accent, fontSize = 38.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.width(12.dp))
                    Text("XBOX", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                    Spacer(Modifier.weight(1f))
                    Text(theme.uppercase(), color = Color(0xFF9EAAA1), fontSize = 11.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    listOf("HOME", "MY GAMES", "FAVOURITES", "STORE", "BROWSER", "SETTINGS").forEach { name ->
                        NavChip(name, tab == name, accent) { tab = name }
                    }
                }
                when (tab) {
                    "STORE" -> XboxBrowser(accent, "https://www.xbox.com/en-IN/games/store", "XBOX STORE")
                    "BROWSER" -> XboxBrowser(accent, "https://www.google.com", "XBOX BROWSER")
                    "MY GAMES" -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("MY CLOUD GAMES", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                                Text("Each tile is a game you added, not a streaming app.", color = Color(0xFFB4C0B7), fontSize = 13.sp)
                            }
                            NavChip("+ ADD GAME", false, accent) { editing = null; showAdd = true }
                        }
                        GameShelf(games, accent, onLaunch, onEdit = { editing = it; showAdd = true }, onDelete = { g -> onSave(games.filterNot { it.id == g.id }) }, onFavorite = { g -> onSave(games.map { if (it.id == g.id) it.copy(favorite = !it.favorite) else it }) })
                        Text("Tip: add a game name, assign a cloud service, and optionally enter a game-specific launch link.", color = Color(0xFF849087), fontSize = 12.sp)
                    }
                    "FAVOURITES" -> {
                        Text("FAVOURITES", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        GameShelf(games.filter { it.favorite }, accent, onLaunch, onEdit = { editing = it; showAdd = true }, onDelete = { g -> onSave(games.filterNot { it.id == g.id }) }, onFavorite = { g -> onSave(games.map { if (it.id == g.id) it.copy(favorite = false) else it }) })
                    }
                    "SETTINGS" -> {
                        Text("DASHBOARD THEME", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        listOf("Original Xbox", "Xbox One", "Series X|S").forEach { option -> NavChip(option, theme == option, accent) { theme = option } }
                        Text("Cloud game entries are saved on this TV. A game-specific launch link works only if the selected service supports it.", color = Color(0xFFB4C0B7), fontSize = 14.sp)
                    }
                    else -> {
                        Box(
                            Modifier.fillMaxWidth().height(174.dp)
                                .background(
                                    Brush.horizontalGradient(listOf(Color(0xFF173D27), Color(0xFF101A13), Color(0xFF18251C))),
                                    RoundedCornerShape(18.dp)
                                )
                                .border(1.dp, Color(0xFF31563B), RoundedCornerShape(18.dp))
                                .padding(horizontal = 28.dp, vertical = 20.dp)
                        ) {
                            Column(Modifier.align(Alignment.CenterStart), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("WELCOME TO YOUR GAME SPACE", color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                                Text("PLAY YOUR WAY.", color = Color.White, fontSize = 31.sp, fontWeight = FontWeight.Black)
                                Text("Your cloud games, all in one library.", color = Color(0xFFD1DAD3), fontSize = 15.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    NavChip("OPEN MY GAMES", false, accent) { tab = "MY GAMES" }
                                    NavChip("ADD A GAME", false, accent) { editing = null; showAdd = true }
                                }
                            }
                            Text("X", Modifier.align(Alignment.CenterEnd).padding(end = 28.dp), color = accent.copy(alpha = .22f), fontSize = 104.sp, fontWeight = FontWeight.Black)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            HomeTile("MY GAMES", "${games.size} in your library", accent) { tab = "MY GAMES" }
                            HomeTile("FAVOURITES", "${games.count { it.favorite }} saved", Color(0xFF315C45)) { tab = "FAVOURITES" }
                            HomeTile("STORE", "Discover Xbox games", Color(0xFF267A42)) { tab = "STORE" }
                            HomeTile("BROWSER", "Cloud gaming web", Color(0xFF315C45), onOpenBrowser)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("JUMP BACK IN", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.weight(1f))
                            Text("${games.size} GAMES", color = Color(0xFF9EAAA1), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        if (games.isEmpty()) {
                            Box(Modifier.fillMaxWidth().height(105.dp).background(Panel, RoundedCornerShape(12.dp)).padding(20.dp), contentAlignment = Alignment.CenterStart) {
                                Text("Your game row is empty. Choose ADD A GAME to build your library.", color = Color(0xFFD0D8D2), fontSize = 14.sp)
                            }
                        } else {
                            GameShelf(games.take(8), accent, onLaunch, onEdit = { editing = it; showAdd = true }, onDelete = { g -> onSave(games.filterNot { it.id == g.id }) }, onFavorite = { g -> onSave(games.map { if (it.id == g.id) it.copy(favorite = !it.favorite) else it }) })
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("XBOX  •  HOME  •  MY GAMES  •  SETTINGS", color = Color(0xFF758078), fontSize = 11.sp, letterSpacing = 1.sp)
            }
        }
    }
    if (showAdd) {
        GameEditor(
            existing = editing,
            onDismiss = { showAdd = false },
            onSave = { game ->
                val next = if (editing == null) games + game else games.map { if (it.id == editing!!.id) game else it }
                onSave(next)
                showAdd = false
            }
        )
    }
}

@Composable
private fun GameShelf(
    games: List<CloudGame>, accent: Color, onLaunch: (CloudGame) -> Unit,
    onEdit: (CloudGame) -> Unit, onDelete: (CloudGame) -> Unit, onFavorite: (CloudGame) -> Unit
) {
    if (games.isEmpty()) {
        Box(Modifier.fillMaxWidth().height(160.dp).background(Panel, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
            Text("No games added yet. Choose + ADD GAME.", color = Color(0xFFB4C0B7), fontSize = 15.sp)
        }
    } else {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
            items(games, key = { it.id }) { game ->
                var focused by remember { mutableStateOf(false) }
                Column(
                    Modifier.width(248.dp).height(220.dp)
                        .onFocusChanged { focused = it.isFocused }
                        .background(Brush.linearGradient(listOf(accent.copy(alpha = .7f), Panel)), RoundedCornerShape(14.dp))
                        .border(if (focused) 3.dp else 1.dp, if (focused) Color.White else Color(0xFF344239), RoundedCornerShape(14.dp))
                        .clickable { onLaunch(game) }.focusable().padding(15.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(game.serviceName.ifBlank { "CLOUD SERVICE NOT SET" }.uppercase(), color = Color.White.copy(alpha = .8f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(game.title, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black, maxLines = 2)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("▶  PLAY", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        Spacer(Modifier.weight(1f))
                        Text(if (game.favorite) "★" else "☆", color = Color.White, modifier = Modifier.clickable { onFavorite(game) }.focusable().padding(4.dp))
                        Text("EDIT", color = Color.White, fontSize = 10.sp, modifier = Modifier.clickable { onEdit(game) }.focusable().padding(4.dp))
                        Text("×", color = Color.White, fontSize = 18.sp, modifier = Modifier.clickable { onDelete(game) }.focusable().padding(4.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun GameEditor(existing: CloudGame?, onDismiss: () -> Unit, onSave: (CloudGame) -> Unit) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var service by remember { mutableStateOf(existing?.serviceName ?: "XBLink") }
    var pkg by remember { mutableStateOf(existing?.servicePackage ?: if ((existing?.serviceName ?: "XBLink") == "XBLink") "com.xblink" else "") }
    var link by remember { mutableStateOf(existing?.launchLink ?: "") }
    var cover by remember { mutableStateOf(existing?.coverUrl ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "ADD CLOUD GAME" else "EDIT CLOUD GAME") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("The game becomes the tile. The service is assigned to that game.", color = Color(0xFFB4C0B7), fontSize = 12.sp)
                OutlinedTextField(title, { title = it }, label = { Text("Game name") }, singleLine = true)
                Text("CLOUD SERVICE", color = Color(0xFFB4C0B7), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("XBLink", "XB Player").forEach { option ->
                        NavChip(option, service == option, Green) {
                            service = option
                            pkg = if (option == "XBLink") "com.xblink" else ""
                        }
                    }
                }
                OutlinedTextField(pkg, { pkg = it }, label = { Text("Service app package (needed if not detected)") }, singleLine = true)
                OutlinedTextField(link, { link = it }, label = { Text("Optional game launch link") }, singleLine = true)
                OutlinedTextField(cover, { cover = it }, label = { Text("Optional cover image URL (display support later)") }, singleLine = true)
                Text("Choose XBLink or XB Player for this game. Xbox will use the selected app's existing sign-in session when the app opens. It cannot copy passwords or guarantee shared login. If the app does not open, enter its Android package name above.", color = Color(0xFF9EAAA1), fontSize = 11.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isNotBlank()) onSave(CloudGame(existing?.id ?: System.currentTimeMillis(), title.trim(), service.trim(), pkg.trim(), link.trim(), cover.trim(), existing?.favorite ?: false))
            }) { Text("SAVE GAME") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL") } }
    )
}

@Composable
private fun HomeTile(title: String, subtitle: String, accent: Color, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Column(
        Modifier.width(210.dp).height(145.dp).onFocusChanged { focused = it.isFocused }
            .background(Brush.linearGradient(listOf(accent, Panel)), RoundedCornerShape(13.dp))
            .border(if (focused) 3.dp else 1.dp, if (focused) Color.White else Color(0xFF344239), RoundedCornerShape(13.dp))
            .clickable(onClick = onClick).focusable().padding(15.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text(subtitle, color = Color.White.copy(alpha = .8f), fontSize = 12.sp)
    }
}

@Composable
private fun NavChip(label: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val active = selected || focused
    Box(
        Modifier.onFocusChanged { focused = it.isFocused }
            .background(if (active) accent.copy(alpha = .2f) else Panel, RoundedCornerShape(9.dp))
            .border(if (active) 2.dp else 1.dp, if (active) accent else Color(0xFF344239), RoundedCornerShape(9.dp))
            .clickable(onClick = onClick).focusable().padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(label, color = if (active) Color.White else Color(0xFFB7C1BA), fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}


@Composable
private fun XboxBrowser(accent: Color, startUrl: String, heading: String) {
    val context = LocalContext.current
    var address by remember(startUrl) { mutableStateOf(startUrl) }
    var currentUrl by remember(startUrl) { mutableStateOf(startUrl) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    val browser = remember {
        WebView(context).apply {
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    if (url != null) {
                        currentUrl = url
                        address = url
                    }
                    canGoBack = canGoBack()
                    canGoForward = canGoForward()
                }
            }
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            loadUrl(startUrl)
        }
    }
    fun navigate() {
        val raw = address.trim()
        if (raw.isBlank()) return
        val target = if (raw.startsWith("http://") || raw.startsWith("https://")) raw
            else if (raw.contains(" ") || !raw.contains(".")) "https://www.google.com/search?q=" + Uri.encode(raw)
            else "https://$raw"
        browser.loadUrl(target)
    }
    BackHandler(enabled = canGoBack) {
        browser.goBack()
    }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(heading, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(if (heading == "XBOX STORE") "Explore the Xbox games catalogue inside your dashboard." else "Browse the web without leaving the Xbox dashboard.", color = Color(0xFFB4C0B7), fontSize = 13.sp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                label = { Text("Search or enter website") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
            )
            BrowserButton("GO", accent) { navigate() }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BrowserButton("BACK", accent, enabled = canGoBack) { if (browser.canGoBack()) browser.goBack() }
            BrowserButton("FORWARD", accent, enabled = canGoForward) { if (browser.canGoForward()) browser.goForward() }
            BrowserButton("RELOAD", accent) { browser.reload() }
            BrowserButton("HOME", accent) { address = startUrl; browser.loadUrl(address) }
        }
        AndroidView(
            factory = { browser },
            modifier = Modifier.fillMaxWidth().weight(1f)
        )
        Text(currentUrl, color = Color(0xFF849087), fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun BrowserButton(label: String, accent: Color, enabled: Boolean = true, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Box(
        Modifier.onFocusChanged { focused = it.isFocused }
            .background(if (focused) accent.copy(alpha = .25f) else Panel, RoundedCornerShape(8.dp))
            .border(if (focused) 2.dp else 1.dp, if (focused) accent else Color(0xFF344239), RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick).focusable()
            .padding(horizontal = 13.dp, vertical = 10.dp)
    ) {
        Text(label, color = if (enabled) Color.White else Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}
