package com.vibeplayer.app.ui

import android.os.Build
import android.widget.ImageView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.vibeplayer.app.AppIcon
import com.vibeplayer.app.IconManager
import com.vibeplayer.app.data.AppSettings
import com.vibeplayer.app.data.COVER_FULL
import com.vibeplayer.app.data.COVER_SQUARE
import com.vibeplayer.app.data.COVER_VINYL
import com.vibeplayer.app.data.THEME_AMOLED
import com.vibeplayer.app.data.THEME_DARK
import com.vibeplayer.app.data.THEME_LIGHT
import com.vibeplayer.app.data.THEME_SYSTEM

@Composable
private fun Group(title: String, content: @Composable () -> Unit) {
    Column(Modifier.padding(vertical = 8.dp)) {
        SectionTitle(title)
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(vm: VibeVm, s: AppSettings, pad: PaddingValues) {
    val ctx = LocalContext.current
    var icon by remember { mutableStateOf(IconManager.current(ctx)) }
    val dynamicAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val swatches = listOf(
        0xFF7C4DFF, 0xFFE91E63, 0xFFF44336, 0xFFFF9800,
        0xFFFFC107, 0xFF4CAF50, 0xFF00BCD4, 0xFF2196F3
    ).map { it.toInt() }
    var hue by remember { mutableStateOf(0f) }
    val useDynamic = s.dynamicColor && dynamicAvailable

    Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState())) {
        Text("Настройки", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(16.dp))

        Group("Тема") {
            FlowRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    THEME_SYSTEM to "Системная",
                    THEME_LIGHT to "Светлая",
                    THEME_DARK to "Тёмная",
                    THEME_AMOLED to "AMOLED-чёрная"
                ).forEach { (v, n) ->
                    FilterChip(selected = s.theme == v, onClick = { vm.setTheme(v) }, label = { Text(n) })
                }
            }
        }

        Group("Цвета") {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Material You (из обоев)")
                    if (!dynamicAvailable) {
                        Text(
                            "Требуется Android 12+",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(checked = useDynamic, enabled = dynamicAvailable, onCheckedChange = { vm.setDynamic(it) })
            }
            if (!useDynamic) {
                Text("Акцентный цвет", modifier = Modifier.padding(start = 16.dp, top = 12.dp))
                FlowRow(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    swatches.forEach { c ->
                        Box(
                            Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(c))
                                .border(
                                    if (s.accent == c) 3.dp else 0.dp,
                                    MaterialTheme.colorScheme.onSurface,
                                    CircleShape
                                )
                                .clickable { vm.setAccent(c) }
                        )
                    }
                }
                Text("Свой оттенок", modifier = Modifier.padding(start = 16.dp))
                Slider(
                    value = hue,
                    onValueChange = {
                        hue = it
                        vm.setAccent(Color.hsv(it, 0.75f, 0.95f).toArgb())
                    },
                    valueRange = 0f..360f,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        Group("Обложка в плеере") {
            FlowRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    COVER_SQUARE to "Квадратная",
                    COVER_VINYL to "Винил",
                    COVER_FULL to "Полноразмерная"
                ).forEach { (v, n) ->
                    FilterChip(selected = s.coverStyle == v, onClick = { vm.setCover(v) }, label = { Text(n) })
                }
            }
        }

        Group("Скругление: ${s.radius} dp") {
            Slider(
                value = s.radius.toFloat(),
                onValueChange = { vm.setRadius(it.toInt()) },
                valueRange = 0f..32f,
                steps = 31,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
                Text("Пример карточки с выбранным радиусом", modifier = Modifier.padding(16.dp))
            }
        }

        Group("Иконка приложения") {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppIcon.values().forEach { item ->
                    Card(
                        border = if (icon == item) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                        modifier = Modifier.fillMaxWidth().clickable {
                            IconManager.apply(ctx, item)
                            icon = item
                        }
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            AndroidView(
                                factory = { c -> ImageView(c).apply { setImageResource(item.previewRes) } },
                                modifier = Modifier.size(56.dp)
                            )
                            Text(item.label, modifier = Modifier.padding(start = 16.dp).weight(1f))
                            if (icon == item) Text("✓", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                Text(
                    "Лаунчер может обновить иконку с небольшой задержкой.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
