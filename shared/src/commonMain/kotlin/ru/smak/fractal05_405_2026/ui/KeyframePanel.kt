package ru.smak.fractal05_405_2026.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.smak.fractal05_405_2026.domain.Keyframe
import ru.smak.fractal05_405_2026.domain.VideoRequest

@Composable
fun KeyframePanel(
    keyframes: List<Keyframe>,
    onAdd: () -> Unit,
    onRemove: (Int) -> Unit,
    onExportVideo: (VideoRequest) -> Unit,
    isExporting: Boolean = false,
    exportProgress: Float = 0f,
    exportStatus: String? = null,
    onCancelExport: () -> Unit = {},
) {
    var durationText by remember { mutableStateOf("10") }
    var fpsText by remember { mutableStateOf("30") }

    val duration = durationText.toIntOrNull()
    val fps = fpsText.toIntOrNull()

    val validSettings =
        duration != null && duration > 0 &&
                fps != null && fps in 1..60

    val totalFrames = if (validSettings) {
        duration.toLong() * fps
    } else {
        0L
    }

    MaterialTheme {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Ключевые кадры",
                style = MaterialTheme.typography.headlineSmall
            )

            Text("Ключевых кадров: ${keyframes.size}")

            Button(
                onClick = onAdd,
                enabled = !isExporting,
            ) {
                Text("Добавить кадр")
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(keyframes) { index, keyframe ->
                    val plane = keyframe.toPlane()

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Кадр ${index + 1}")
                                Text("X: ${plane.xMin} ... ${plane.xMax}")
                                Text("Y: ${plane.yMin} ... ${plane.yMax}")
                                Text("Степень: ${keyframe.power}")
                            }

                            TextButton(
                                onClick = { onRemove(index) },
                                enabled = !isExporting,
                            ) {
                                Text("Удалить")
                            }
                        }
                    }
                }
            }

            if (keyframes.isEmpty()) {
                Text("Добавьте ключевые кадры")
            }

            HorizontalDivider()

            Text(
                text = "Настройки видео",
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it },
                    label = { Text("Длительность (сек.)") },
                    singleLine = true,
                    enabled = !isExporting,
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = fpsText,
                    onValueChange = { fpsText = it },
                    label = { Text("FPS") },
                    singleLine = true,
                    enabled = !isExporting,
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Всего кадров: $totalFrames")
            Text(
                "Видео сохраняется в MP4. Разрешение подбирается по размеру окна " +
                        "(не больше 1280×720).",
                style = MaterialTheme.typography.bodySmall
            )

            Button(
                modifier = Modifier.fillMaxWidth(),
                enabled = !isExporting &&
                        validSettings &&
                        keyframes.size >= 2 &&
                        totalFrames >= keyframes.size.toLong(),
                onClick = {
                    onExportVideo(
                        VideoRequest(
                            keyframes = keyframes.toList(),
                            duration = duration!!,
                            fps = fps!!
                        )
                    )
                }
            ) {
                Text("Экспортировать видео")
            }

            if (isExporting) {
                LinearProgressIndicator(
                    progress = { exportProgress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Экспорт: ${(exportProgress * 100).toInt()}%")
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onCancelExport) {
                        Text("Отмена")
                    }
                }
            }

            exportStatus?.let {
                Text(it)
            }

            if (keyframes.size < 2) {
                Text("Добавьте минимум два ключевых кадра")
            }

            if (!validSettings) {
                Text(
                    "Введите корректные параметры",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
