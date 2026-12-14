package ru.smak.fractal05_405_2026.task10

import ru.smak.fractal05_405_2026.domain.ColorScheme
import ru.smak.fractal05_405_2026.domain.FractalRenderer
import ru.smak.fractal05_405_2026.domain.Iterations
import ru.smak.fractal05_405_2026.domain.Keyframe
import ru.smak.fractal05_405_2026.domain.Mandelbrot
import ru.smak.fractal05_405_2026.domain.Plane
import ru.smak.fractal05_405_2026.domain.VideoRequest
import java.awt.image.BufferedImage
import java.io.File
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object FractalTour {

    fun export(
        request: VideoRequest,
        output: File,
        width: Int = 640,
        height: Int = 360,
        onProgress: (Int, Int) -> Unit = { _, _ -> },
        isCancelled: () -> Boolean = { false },
    ) {
        val keyframes = request.keyframes
        require(keyframes.size >= 2) { "Нужно минимум два ключевых кадра" }

        val totalFrames = request.totalFrames
        require(totalFrames in keyframes.size.toLong()..Int.MAX_VALUE.toLong()) {
            "Слишком мало кадров для выбранного количества ключевых кадров"
        }

        val frameWidth = even(width)
        val frameHeight = even(height)
        val count = totalFrames.toInt()

        val interpolator = AnimationInterpolator(
            keys = keyframes.map { it.toPlane().viewPort() },
            width = frameWidth,
            height = frameHeight,
        )

        val frames = interpolator.frames(count).map { frame ->
            renderFrame(keyframes, frame, frameWidth, frameHeight)
        }

        VideoExporter.encode(
            frames = frames,
            output = output,
            fps = request.fps,
            totalFrames = count,
            onProgress = onProgress,
            isCancelled = isCancelled,
        )
    }

    fun defaultVideoSize(
        keyframe: Keyframe,
        maxWidth: Int = 1280,
        maxHeight: Int = 720,
    ): Pair<Int, Int> {
        val plane = keyframe.toPlane()
        val sourceWidth = plane.width.takeIf { it > 0 } ?: 640
        val sourceHeight = plane.height.takeIf { it > 0 } ?: 360
        val scale = min(
            1.0,
            min(maxWidth.toDouble() / sourceWidth, maxHeight.toDouble() / sourceHeight),
        )
        return even((sourceWidth * scale).roundToInt()) to
            even((sourceHeight * scale).roundToInt())
    }

    private fun renderFrame(
        keyframes: List<Keyframe>,
        frame: TourFrame,
        width: Int,
        height: Int,
    ): BufferedImage {
        val from = keyframes[frame.fromKeyframe]
        val to = keyframes[frame.toKeyframe]
        val t = frame.t.coerceIn(0.0, 1.0)

        val power = if (t < 0.5) from.power else to.power
        val minIterations = if (t < 0.5) from.nMax else to.nMax
        val rSquared = from.rSquared + (to.rSquared - from.rSquared) * t
        val colorScheme = blendScheme(from.colorScheme, to.colorScheme, t)

        val fractal = Mandelbrot(
            nMax = minIterations,
            rSquared = rSquared,
            power = power,
        )
        val renderer = FractalRenderer(
            fractal = fractal,
            colorScheme = colorScheme,
            iterationsFor = { plane -> max(minIterations, Iterations.forPlane(plane)) },
        )

        val view = frame.viewport
        val plane = Plane(
            xMin = view.xMin,
            xMax = view.xMax,
            yMin = view.yMin,
            yMax = view.yMax,
            width = width,
            height = height,
        )

        val pixels = renderer.render(plane)
        return BufferedImage(width, height, BufferedImage.TYPE_INT_RGB).apply {
            setRGB(0, 0, width, height, pixels, 0, width)
        }
    }

    private fun blendScheme(a: ColorScheme, b: ColorScheme, t: Double): ColorScheme {
        if (a === b) return a
        val k = t.coerceIn(0.0, 1.0)
        return ColorScheme { value ->
            blendArgb(a.colorFor(value), b.colorFor(value), k)
        }
    }

    private fun blendArgb(a: Int, b: Int, t: Double): Int {
        fun channel(shift: Int): Int {
            val av = (a ushr shift) and 0xFF
            val bv = (b ushr shift) and 0xFF
            return (av + (bv - av) * t).roundToInt().coerceIn(0, 255)
        }

        return (channel(24) shl 24) or
            (channel(16) shl 16) or
            (channel(8) shl 8) or
            channel(0)
    }

    private fun Plane.viewPort() = Viewport(xMin, xMax, yMin, yMax)

    private fun even(value: Int): Int = (value - value % 2).coerceAtLeast(2)
}
