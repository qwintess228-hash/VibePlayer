package com.vibeplayer.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vibeplayer.app.data.Artist
import com.vibeplayer.app.data.PlaylistEntity
import com.vibeplayer.app.data.Track
import com.vibeplayer.app.player.Player

@Composable
private fun TrackItem(vm: VibeVm, list: List<Track>, i: Int, favIds: Set<Long>, extra: @Composable () -> Unit = {}) {
    val t = list[i]
    TrackRow(
        t = t,
        isFav = favIds.contains(t.id),
        onClick = { Player.play(list, i) },
        onFav = { vm.toggleFavorite(t, favIds.contains(t.id)) },
        onAdd = { vm.pickTrack = t },
        extra = extra
    )
}

@Composable
private fun ArtistChip(a: Artist, onClick: () -> Unit) {
    Column(
        Modifier
            .width(88.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Thumb(a.picture, 76.dp, circle = true)
        Text(
            a.name,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
fun HomeScreen(vm: VibeVm, pad: PaddingValues, onArtist: (String) -> Unit) {
    val fav by vm.favorites.collectAsState()
    val ids = fav.map { it.id }.toSet()
    val err = vm.homeError
    LazyColumn(Modifier.fillMaxSize().padding(pad)) {
        item {
            Text("Тренды", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(16.dp))
        }
        if (vm.homeLoading) {
            item {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }
        if (err != null) {
            item {
                Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Не удалось загрузить: $err", textAlign = TextAlign.Center)
                    Button(onClick = { vm.loadHome() }, modifier = Modifier.padding(top = 8.dp)) { Text("Повторить") }
                }
            }
        }
        if (vm.topArtists.isNotEmpty()) {
            item { SectionTitle("Популярные исполнители") }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(vm.topArtists) { a -> ArtistChip(a) { onArtist(a.name) } }
                }
            }
        }
        if (vm.chart.isNotEmpty()) {
            item { SectionTitle("Топ-чарт") }
            itemsIndexed(vm.chart) { i, _ -> TrackItem(vm, vm.chart, i, ids) }
        }
    }
}

@Composable
fun SearchScreen(vm: VibeVm, pad: PaddingValues) {
    val fav by vm.favorites.collectAsState()
    val ids = fav.map { it.id }.toSet()
    val history by vm.history.collectAsState()
    val serr = vm.searchError
    LazyColumn(Modifier.fillMaxSize().padding(pad)) {
        item {
            OutlinedTextField(
                value = vm.query,
                onValueChange = { vm.query = it },
                singleLine = true,
                placeholder = { Text("Треки, авторы…") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (vm.query.isNotEmpty()) {
                        IconButton(onClick = { vm.query = ""; vm.searched = false }) {
                            Icon(Icons.Filled.Close, contentDescription = "Очистить")
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { vm.search(vm.query) }),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )
        }
        if (vm.searching) {
            item {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }
        if (serr != null) {
            item { Text("Ошибка: $serr", modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error) }
        }
        if (!vm.searched || vm.query.isBlank()) {
            if (history.isNotEmpty()) {
                item {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SectionTitle("История")
                        TextButton(onClick = { vm.clearHistory() }) { Text("Очистить") }
                    }
                }
                items(history) { h ->
                    ListItem(
                        modifier = Modifier.clickable { vm.search(h.text) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        leadingContent = { Icon(Icons.Filled.History, contentDescription = null) },
                        headlineContent = { Text(h.text) }
                    )
                }
            } else {
                item {
                    Text(
                        "Введите запрос, чтобы найти треки и авторов",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            if (vm.foundArtists.isNotEmpty()) {
                item { SectionTitle("Авторы") }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(vm.foundArtists) { a -> ArtistChip(a) { vm.search(a.name) } }
                    }
                }
            }
            item { SectionTitle("Треки") }
            if (vm.foundTracks.isEmpty()) {
                item { Text("Ничего не найдено", modifier = Modifier.padding(16.dp)) }
            }
            itemsIndexed(vm.foundTracks) { i, _ -> TrackItem(vm, vm.foundTracks, i, ids) }
        }
    }
}

@Composable
private fun PlaylistDetail(vm: VibeVm, p: PlaylistEntity, pad: PaddingValues, ids: Set<Long>, onBack: () -> Unit) {
    val flow = remember(p.id) { vm.playlistTracks(p.id) }
    val tracks by flow.collectAsState(initial = emptyList())
    Column(Modifier.fillMaxSize().padding(pad)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Назад") }
            Text(
                p.name,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            IconButton(onClick = { vm.deletePlaylist(p); onBack() }) {
                Icon(Icons.Filled.Delete, contentDescription = "Удалить плейлист")
            }
        }
        if (tracks.isEmpty()) {
            Text("Плейлист пуст. Добавляйте треки кнопкой «В плейлист».", modifier = Modifier.padding(16.dp))
        }
        LazyColumn {
            itemsIndexed(tracks) { i, t ->
                TrackItem(vm, tracks, i, ids) {
                    IconButton(onClick = { vm.removeFromPlaylist(p.id, t) }) {
                        Icon(Icons.Filled.Close, contentDescription = "Убрать")
                    }
                }
            }
        }
    }
}

@Composable
fun LibraryScreen(vm: VibeVm, pad: PaddingValues) {
    val fav by vm.favorites.collectAsState()
    val playlists by vm.playlists.collectAsState()
    val ids = fav.map { it.id }.toSet()
    var tab by remember { mutableStateOf(0) }
    var opened by remember { mutableStateOf<PlaylistEntity?>(null) }
    var showCreate by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }

    val open = opened
    if (open != null) {
        PlaylistDetail(vm, open, pad, ids) { opened = null }
        return
    }

    Column(Modifier.fillMaxSize().padding(pad)) {
        Text("Медиатека", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(16.dp))
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = tab == 0, onClick = { tab = 0 }, label = { Text("Избранное (${fav.size})") })
            FilterChip(selected = tab == 1, onClick = { tab = 1 }, label = { Text("Плейлисты (${playlists.size})") })
        }
        if (tab == 0) {
            if (fav.isEmpty()) Text("Пока пусто. Нажмите сердечко у трека.", modifier = Modifier.padding(16.dp))
            LazyColumn { itemsIndexed(fav) { i, _ -> TrackItem(vm, fav, i, ids) } }
        } else {
            TextButton(onClick = { showCreate = true }, modifier = Modifier.padding(horizontal = 8.dp)) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text("Новый плейлист", modifier = Modifier.padding(start = 8.dp))
            }
            LazyColumn {
                items(playlists) { p ->
                    ListItem(
                        modifier = Modifier.clickable { opened = p },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        leadingContent = { Icon(Icons.Filled.LibraryMusic, contentDescription = null) },
                        headlineContent = { Text(p.name) }
                    )
                }
            }
        }
    }
    if (showCreate) {
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Новый плейлист") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    singleLine = true,
                    label = { Text("Название") }
                )
            },
            confirmButton = {
                TextButton(onClick = { vm.createPlaylist(newName); newName = ""; showCreate = false }) { Text("Создать") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Отмена") } }
        )
    }
}

@Composable
fun PlaylistPicker(vm: VibeVm) {
    val t = vm.pickTrack ?: return
    val playlists by vm.playlists.collectAsState()
    AlertDialog(
        onDismissRequest = { vm.pickTrack = null },
        title = { Text("Добавить в плейлист") },
        text = {
            if (playlists.isEmpty()) {
                Text("Сначала создайте плейлист в Медиатеке.")
            } else {
                LazyColumn {
                    items(playlists) { p ->
                        ListItem(
                            modifier = Modifier.clickable { vm.addToPlaylist(p.id, t); vm.pickTrack = null },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            headlineContent = { Text(p.name) }
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { vm.pickTrack = null }) { Text("Закрыть") } }
    )
}
