package ru.smak.fractal05_405_2026

import androidx.compose.runtime.*
import androidx.compose.ui.window.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.smak.fractal05_405_2026.application.FractalFileManager
import ru.smak.fractal05_405_2026.domain.AlgebraicFractal
import ru.smak.fractal05_405_2026.domain.ColorScheme
import ru.smak.fractal05_405_2026.domain.ColorSchemes
import ru.smak.fractal05_405_2026.domain.FractalRenderer
import ru.smak.fractal05_405_2026.domain.Julia
import ru.smak.fractal05_405_2026.domain.Keyframe
import ru.smak.fractal05_405_2026.domain.Mandelbrot
import ru.smak.fractal05_405_2026.task10.FractalTour
import ru.smak.fractal05_405_2026.ui.App
import ru.smak.fractal05_405_2026.ui.KeyframePanel
import ru.smak.fractal05_405_2026.ui.rendering.ComposableFractalPainter
import ru.smak.fractal05_405_2026.ui.viewmodels.MainViewModel
import java.io.File
import java.util.concurrent.CancellationException
import javax.swing.JFileChooser
import javax.swing.JOptionPane
import javax.swing.filechooser.FileNameExtensionFilter

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Fractal05-405-2026",
    ) {
        val nMax = 200
        val rSquared = 4.0

        var power by remember { mutableStateOf(2) }

        var colorScheme by remember {
            mutableStateOf<ColorScheme>(ColorSchemes.Original)
        }

        val fractal: AlgebraicFractal = remember(power) {
            Mandelbrot(nMax, rSquared, power)
        }

        val renderer = remember(fractal, colorScheme) {
            FractalRenderer(fractal, colorScheme)
        }

        val painter = remember(renderer) {
            ComposableFractalPainter(renderer)
        }

        val viewModel = remember { MainViewModel() }
        var showKeyframeWindow by remember {
            mutableStateOf(false)
        }
        var showAboutWindow by remember {
            mutableStateOf(false)
        }
        var showSecret by remember {
            mutableStateOf(false)
        }

        val keyframes = remember {
            mutableStateListOf<Keyframe>()
        }

        val exportScope = rememberCoroutineScope()
        var exportJob by remember { mutableStateOf<Job?>(null) }
        var isExporting by remember { mutableStateOf(false) }
        var exportProgress by remember { mutableStateOf(0f) }
        var exportStatus by remember { mutableStateOf<String?>(null) }

        MenuBar {
            Menu("Формула") {
                RadioButtonItem(
                    text = "z² + c",
                    selected = power == 2,
                    onClick = { power = 2 }
                )

                RadioButtonItem(
                    text = "z³ + c",
                    selected = power == 3,
                    onClick = { power = 3 }
                )

                RadioButtonItem(
                    text = "z⁵ + c",
                    selected = power == 5,
                    onClick = { power = 5 }
                )
            }
            Menu("Экскурсия") {
                Item(
                    text = "Ключевые кадры",
                    onClick = {
                        showKeyframeWindow = true
                    }
                )
            }
            Menu("Цветовая схема") {
                RadioButtonItem(
                    text = "Исходная",
                    selected = colorScheme == ColorSchemes.Original,
                    onClick = {
                        colorScheme = ColorSchemes.Original
                    }
                )

                RadioButtonItem(
                    text = "Океан",
                    selected = colorScheme == ColorSchemes.Ocean,
                    onClick = {
                        colorScheme = ColorSchemes.Ocean
                    }
                )

                RadioButtonItem(
                    text = "Огонь",
                    selected = colorScheme == ColorSchemes.Fire,
                    onClick = {
                        colorScheme = ColorSchemes.Fire
                    }
                )

                RadioButtonItem(
                    text = "Северное сияние",
                    selected = colorScheme == ColorSchemes.Aurora,
                    onClick = {
                        colorScheme = ColorSchemes.Aurora
                    }
                )
            }
            Menu("Файл") {
                Item("Сохранить", onClick = viewModel::saveToFile)
                Item("Открыть", onClick = viewModel::loadFromFile)
                Item("Создать изображение", onClick = {
                    FractalFileManager.saveAsImage(viewModel.plane, renderer)
                })
            }
            Menu("Справка") {
                Item("О программе", onClick = { showAboutWindow = true })
                Item("Секретная кнопочка", onClick = { showSecret = true })
            }
        }

        App(viewModel, painter)

        if (showKeyframeWindow) {
            Window(
                onCloseRequest = {
                    showKeyframeWindow = false
                },
                title = "Экскурсия по фракталу"
            ) {
                KeyframePanel(
                    keyframes = keyframes,
                    onAdd = {
                        keyframes.add(
                            Keyframe(
                                plane = viewModel.plane,
                                power = power,
                                colorScheme = colorScheme,
                                nMax = nMax,
                                rSquared = rSquared
                            )
                        )
                    },
                    onRemove = { index ->
                        keyframes.removeAt(index)
                    },
                    onExportVideo = { request ->
                        if (!isExporting) {
                            val file = chooseVideoFile()
                            if (file != null) {
                                val (videoWidth, videoHeight) =
                                    FractalTour.defaultVideoSize(request.keyframes.first())

                                isExporting = true
                                exportProgress = 0f
                                exportStatus = "Подготовка видео..."

                                exportJob = exportScope.launch(Dispatchers.IO) {
                                    val job = coroutineContext[Job]
                                    try {
                                        FractalTour.export(
                                            request = request,
                                            output = file,
                                            width = videoWidth,
                                            height = videoHeight,
                                            onProgress = { done, total ->
                                                val progress =
                                                    if (total > 0) done.toFloat() / total else 0f
                                                exportScope.launch(Dispatchers.Main) {
                                                    exportProgress = progress
                                                    exportStatus =
                                                        "Экспорт: $done из $total кадров"
                                                }
                                            },
                                            isCancelled = { job?.isActive == false },
                                        )

                                        withContext(Dispatchers.Main) {
                                            exportProgress = 1f
                                            exportStatus = "Видео сохранено: ${file.absolutePath}"
                                            JOptionPane.showMessageDialog(
                                                null,
                                                "Видео сохранено:\n${file.absolutePath}",
                                                "Готово",
                                                JOptionPane.INFORMATION_MESSAGE,
                                            )
                                        }
                                    } catch (e: CancellationException) {
                                        withContext(NonCancellable + Dispatchers.Main) {
                                            exportStatus = "Экспорт отменён"
                                        }
                                    } catch (e: Exception) {
                                        withContext(NonCancellable + Dispatchers.Main) {
                                            exportStatus = "Ошибка экспорта: ${e.message}"
                                            JOptionPane.showMessageDialog(
                                                null,
                                                "Не удалось сохранить видео:\n${e.message}",
                                                "Ошибка",
                                                JOptionPane.ERROR_MESSAGE,
                                            )
                                        }
                                    } finally {
                                        withContext(NonCancellable) {
                                            withContext(Dispatchers.Main) {
                                                isExporting = false
                                                exportJob = null
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    },
                    isExporting = isExporting,
                    exportProgress = exportProgress,
                    exportStatus = exportStatus,
                    onCancelExport = { exportJob?.cancel() },
                )
            }
        }
        if (showAboutWindow) {
            DialogWindow(
                onCloseRequest = { showAboutWindow = false},
                title = "О программе"
            ) {
                Column (
                ) {
                    Text(
                        "MondelBRO",
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Ультрамега-просмоторщик фракталов\n"
                    )
                    Text(
                        "Авторы: коммунистическая партия мехмата\n"
                    )
                    Text("Вот они слева направо:")
                    Text("Денис")
                    Text("Рамис")
                    Text("Рафаэль")
                    Text("Василий")
                    Text("Виталий")
                    Text("Влад")
                    Text("Ильнур")
                    Text("Максим")
                    Text("Куан")
                    Text("Илья")
                    Text("Никита")
                }
            }
        }
        if (showSecret) {
            DialogWindow(
                onCloseRequest = { showSecret = false},
                title = "Поздравление"
            ) {
                Column(

                ){
                    Text("Сергей Владиславович, с Днём рождения!!! \uD83C\uDF89")
                    Text("Долгих лет жизни!")
                    Text("Меньше должников!")
                    Text("Радости и здоровья!")
                }

            }
        }

        val jp = viewModel.juliaPoint
        if (jp != null) {
            val juliaFractal: AlgebraicFractal = remember(jp) { Julia(jp, nMax, rSquared) }
            val juliaRenderer = remember(juliaFractal) { FractalRenderer(juliaFractal) }
            val juliaPainter = remember(juliaRenderer) { ComposableFractalPainter(juliaRenderer) }
            val juliaViewModel = remember(jp) { MainViewModel() }
            Window(
                onCloseRequest = { viewModel.juliaPoint = null },
                title = "Julia (${"%.3f".format(jp.re)} + ${"%.3f".format(jp.im)}i)",
            ) {
                App(juliaViewModel, juliaPainter)
            }
        }
    }
}

private fun chooseVideoFile(): File? {
    val chooser = JFileChooser().apply {
        dialogTitle = "Сохранить видео"
        isAcceptAllFileFilterUsed = false
        val mp4Filter = FileNameExtensionFilter("MP4 видео (*.mp4)", "mp4")
        addChoosableFileFilter(mp4Filter)
        fileFilter = mp4Filter
        selectedFile = File("fractal_tour.mp4")
    }

    if (chooser.showSaveDialog(null) != JFileChooser.APPROVE_OPTION) {
        return null
    }

    var file = chooser.selectedFile ?: return null

    if (!file.name.endsWith(".mp4", ignoreCase = true)) {
        val baseName = file.name
            .substringBeforeLast('.', file.name)
            .ifBlank { "fractal_tour" }
        file = File(file.parentFile, "$baseName.mp4")
    }

    if (file.exists()) {
        val result = JOptionPane.showConfirmDialog(
            null,
            "Файл уже существует. Перезаписать?\n${file.absolutePath}",
            "Подтверждение",
            JOptionPane.YES_NO_OPTION,
        )
        if (result != JOptionPane.YES_OPTION) {
            return null
        }
    }

    return file
}
