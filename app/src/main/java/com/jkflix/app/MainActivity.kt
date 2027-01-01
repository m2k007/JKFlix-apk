package com.jkflix.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFE3101F))) {
                val context = LocalContext.current
                val visuals by remember { context.visuals() }.collectAsState(Visuals())
                CompositionLocalProvider(LocalVisuals provides visuals) { App() }
            }
        }
    }
}

private enum class Tab(val label: Int, val icon: ImageVector) {
    Home(R.string.home, Icons.Rounded.Home),
    Movies(R.string.movies, Icons.Rounded.Movie),
    Series(R.string.series, Icons.Rounded.Tv),
    Search(R.string.search, Icons.Rounded.Search),
    Library(R.string.library, Icons.Rounded.VideoLibrary),
    Profile(R.string.profile, Icons.Rounded.Person),
}

@Composable
private fun App() {
    var index by rememberSaveable { mutableIntStateOf(0) }
    val tab = Tab.entries[index]
    BackHandler(enabled = index != 0) { index = 0 }
    Box(Modifier.fillMaxSize()) {
        GalaxyBackground()
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Image(painterResource(R.drawable.logo), "JKFlix", Modifier.size(if (tab == Tab.Home) 200.dp else 88.dp).clip(RoundedCornerShape(24.dp)).argbBorder(24))
                Text(stringResource(tab.label), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                if (tab == Tab.Home || tab == Tab.Library) PlayCard()
                if (tab == Tab.Profile) SettingsCard() else EmptyCard()
            }
            Dock(tab) { index = it.ordinal }
        }
    }
}

private fun Modifier.glass(): Modifier = clip(RoundedCornerShape(18.dp)).background(Color(0x1FFFFFFF)).argbBorder()

@Composable
private fun EmptyCard() {
    Column(Modifier.fillMaxWidth().glass().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(R.string.no_server), color = Color.White, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Text(stringResource(R.string.no_server_body), Modifier.padding(top = 8.dp), color = Color(0xFFCFCBE0), textAlign = TextAlign.Center)
    }
}

@Composable
private fun PlayCard() {
    val context = LocalContext.current
    var link by rememberSaveable { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            // Keeps access to the file so that the resume position stays useful.
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            PlayerActivity.start(context, uri)
        }
    }
    val valid = link.trim().startsWith("https://")

    Column(Modifier.fillMaxWidth().glass().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button({ picker.launch(arrayOf("video/*")) }, Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.open_file))
        }
        OutlinedTextField(link, { link = it }, Modifier.fillMaxWidth(), singleLine = true,
            label = { Text(stringResource(R.string.video_link)) })
        Button({ PlayerActivity.start(context, Uri.parse(link.trim())) }, Modifier.fillMaxWidth(), enabled = valid) {
            Text(stringResource(R.string.play_link))
        }
    }
}

@Composable
private fun SettingsCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val v = LocalVisuals.current
    fun save(new: Visuals) { scope.launch { context.save(new) } }

    Column(Modifier.fillMaxWidth().glass().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.settings), color = Color.White, fontWeight = FontWeight.SemiBold)
        Toggle(R.string.animation, v.animation) { save(v.copy(animation = it)) }
        Toggle(R.string.stars, v.stars) { save(v.copy(stars = it)) }
        Level(R.string.intensity, v.intensity) { save(v.copy(intensity = it)) }
        Level(R.string.speed, v.speed) { save(v.copy(speed = it)) }
        Text(stringResource(R.string.version, "0.2.0"), color = Color(0xFFCFCBE0), fontSize = 12.sp)
    }
}

@Composable
private fun Toggle(label: Int, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(label), Modifier.weight(1f), color = Color.White)
        Switch(checked, onChange)
    }
}

@Composable
private fun Level(label: Int, value: Float, onDone: (Float) -> Unit) {
    var current by remember(value) { mutableStateOf(value) }
    Text("${stringResource(label)}: ${(current * 100).toInt()}%", color = Color.White)
    Slider(current, { current = it }, onValueChangeFinished = { onDone(current) })
}

@Composable
private fun Dock(selected: Tab, onSelect: (Tab) -> Unit) {
    Row(Modifier.padding(8.dp).fillMaxWidth().glass().padding(vertical = 8.dp)) {
        Tab.entries.forEach { tab ->
            val color = if (tab == selected) Color(0xFFFF3B47) else Color(0xFFCFCBE0)
            Column(
                Modifier.weight(1f).selectable(tab == selected, role = Role.Tab) { onSelect(tab) },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(tab.icon, null, Modifier.size(if (tab == selected) 28.dp else 22.dp), tint = color)
                Text(stringResource(tab.label), color = color, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
