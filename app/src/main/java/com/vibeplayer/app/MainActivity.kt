package com.vibeplayer.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vibeplayer.app.data.AppSettings
import com.vibeplayer.app.data.COVER_FULL
import com.vibeplayer.app.player.Player
import com.vibeplayer.app.ui.CoverArt
import com.vibeplayer.app.ui.HomeScreen
import com.vibeplayer.app.ui.LibraryScreen
import com.vibeplayer.app.ui.PlaylistPicker
import com.vibeplayer.app.ui.SearchScreen
import com.vibeplayer.app.ui.SettingsScreen
import com.vibeplayer.app.ui.Thumb
import com.vibeplayer.app.ui.VibeTheme
import com.vibeplayer.app.ui.VibeVm
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: VibeVm = viewModel()
            val s by vm.settings.collectAsState()
            VibeTheme(s) { AppRoot(vm, s) }
        }
    }
}

@Composable
fun AppRoot(vm: VibeVm, s: AppSettings) {
    var tab by rememberSaveable { mutableStateOf(0) }
    var showPlayer by rememberSaveable { mutableStateOf(false) }
    val names = listOf("Главная", "Поиск", "Медиатека", "Настройки")
    val icons = listOf(Icons.Filled.Home, Icons.Filled.Search, Icons.Filled.LibraryMusic, Icons.Filled.Settings)
    Scaffold(
        bottomBar = {
            Column {
                MiniPlayer { showPlayer = true }
                NavigationBar {
                    for (i in names.indices) {
                        NavigationBarItem(
                            selected = tab == i,
                            onClick = { tab = i },
                            icon = { Icon(icons[i], contentDescription = names[i]) },
                            label = { Text(names[i], maxLines = 1) }
                        )
                    }
                }
            }
        }
    ) { inner ->
        val pad = PaddingValues(top = inner.calculateTopPadding() + 24.dp, bottom = inner.calculateBottomPadding())
        when (tab) {
            0 -> HomeScreen(vm, pad) { name -> vm.search(name); tab = 1 }
            1 -> SearchScreen(vm, pad)
            2 -> LibraryScreen(vm, pad)
            else -> SettingsScreen(vm, s, pad)
        }
    }
    PlaylistPicker(vm)
    if (showPlayer) FullPlayer(s) { showPlayer = false }
}

@Composable
fun MiniPlayer(onOpen: () -> Unit) {
    val t by Player.current.collectAsState()
    val playing by Player.playing.collectAsState()
    val track = t ?: return
    Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Thumb(track.cover, 44.dp)
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(track.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    track.artist,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = { Player.toggle() }) {
                Icon(
                    if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = "Пауза/Играть"
                )
            }
            IconButton(onClick = { Player.next() }) {
                Icon(Icons.Filled.SkipNext, contentDescription = "Следующий")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullPlayer(s: AppSettings, onClose: () -> Unit) {
    val t by Player.current.collectAsState()
    val playing by Player.playing.collectAsState()
    var pos by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    var dur by remember { mutableFloatStateOf(30000f) }
    LaunchedEffect(Unit) {
        while (true) {
            if (!dragging) pos = Player.position().toFloat()
            val d = Player.duration()
            dur = if (d > 0) d.toFloat() else 30000f
            delay(300)
        }
    }
    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        val track = t
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (track == null) {
                Text("Ничего не играет", modifier = Modifier.padding(32.dp))
            } else {
                CoverArt(
                    url = track.cover,
                    style = s.coverStyle,
                    radius = s.radius,
                    playing = playing,
                    modifier = if (s.coverStyle == COVER_FULL) {
                        Modifier.fillMaxWidth()
                    } else {
                        Modifier.fillMaxWidth().padding(horizontal = 32.dp)
                    }
                )
                Text(
                    track.title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp)
                )
                Text(
                    track.artist,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = pos.coerceIn(0f, dur),
                    valueRange = 0f..dur,
                    onValueChange = { dragging = true; pos = it },
                    onValueChangeFinished = { Player.seekTo(pos.toInt()); dragging = false },
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Text(
                    "Превью 30 сек (Deezer)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    IconButton(onClick = { Player.prev() }) {
                        Icon(Icons.Filled.SkipPrevious, contentDescription = "Предыдущий")
                    }
                    FilledIconButton(onClick = { Player.toggle() }) {
                        Icon(
                            if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = "Пауза/Играть"
                        )
                    }
                    IconButton(onClick = { Player.next() }) {
                        Icon(Icons.Filled.SkipNext, contentDescription = "Следующий")
                    }
                }
            }
        }
    }
}
