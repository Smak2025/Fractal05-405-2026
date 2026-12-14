package ru.smak.fractal05_405_2026.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.smak.fractal05_405_2026.domain.AlgebraicFractal
import ru.smak.fractal05_405_2026.ui.rendering.ComposableFractalPainter
import ru.smak.fractal05_405_2026.ui.rendering.FractalPainter
import ru.smak.fractal05_405_2026.ui.viewmodels.MainViewModel
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.*

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun App(
    viewModel: MainViewModel,
    painter: ComposableFractalPainter,
) {

    val focusRequester = remember { FocusRequester() } // объект для фиксации фокуса на одном элементе
    LaunchedEffect(Unit) { focusRequester.requestFocus() } // фиксация focusRequester при запуске

    MaterialTheme {

        Box( //
            Modifier
                .fillMaxSize()
                .focusRequester(focusRequester)
                .focusable() // разрешение на принимание фокуса
                .onKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown && // обработка нажатий
                        (event.isCtrlPressed or  event.isMetaPressed) &&
                        event.key == Key.Z
                    ) {
                        viewModel.undo() // возвращаем предыдущее состояние
                        true // событие обработано
                    } else false
                }
        ) {

            Canvas(
                Modifier
                    .fillMaxSize()
                    .padding(8.dp)
                    .background(Color.White)
                    .onSizeChanged { viewModel.onCanvasSizeChange(it) }
            ) {
                with(painter) {
                    drawScope = this@Canvas
                    paint(viewModel.plane)
                }
            }
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
                    .onPointerEvent(PointerEventType.Press) {
                        val position = it.changes.first().position
                        when (it.button) {
                            PointerButton.Primary -> {     // левая кнопка: выделение
                                viewModel.showSelection = true
                                viewModel.addSelectionPoint(position)
                            }
                            PointerButton.Secondary -> viewModel.startPan(position) // правая: сдвиг
                            else -> {}
                        }
                    }
                    .onPointerEvent(PointerEventType.Move) {
                        val position = it.changes.first().position
                        if (viewModel.showSelection) {
                            viewModel.addSelectionPoint(position)
                        }
                        viewModel.pan(position)
                    }
                    .onPointerEvent(PointerEventType.Release) {
                        when (it.button) {
                            PointerButton.Primary -> {
                                viewModel.showSelection = false
                                if (!viewModel.selectionRect.isDefined) {
                                    viewModel.selectionRect.point?.let { p -> viewModel.selectJuliaPoint(p) }
                                }
                                viewModel.clearSelection()
                            }
                            PointerButton.Secondary -> viewModel.endPan()
                            else -> {}
                        }
                    }
                    .clipToBounds()
            ) {
                if (viewModel.showSelection && viewModel.selectionRect.isDefined) {
                    this.drawRect(
                        Color.Blue,
                        viewModel.selectionRect.topLeft!!,
                        viewModel.selectionRect.size!!,
                        0.4f,
                    )
                }
            }
        }
    }
}