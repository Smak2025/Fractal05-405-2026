package ru.smak.fractal05_405_2026.task10

import org.jcodec.api.awt.AWTSequenceEncoder
import java.awt.image.BufferedImage
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.concurrent.CancellationException

object VideoExporter {

    fun encode(
        frames: Sequence<BufferedImage>,
        output: File,
        fps: Int,
        totalFrames: Int,
        onProgress: (Int, Int) -> Unit = { _, _ -> },
        isCancelled: () -> Boolean = { false },
    ) {
        require(fps in 1..120) { "FPS должен быть в диапазоне 1..120" }
        require(totalFrames > 0) { "Количество кадров должно быть положительным" }

        val target = output.absoluteFile
        val parent = target.parentFile ?: File(".")
        if (!parent.exists() && !parent.mkdirs()) {
            error("Не удалось создать каталог ${parent.path}")
        }

        val temp = File.createTempFile("fractal-tour-", ".mp4", parent)
        var encoder: AWTSequenceEncoder? = null

        try {
            encoder = AWTSequenceEncoder.createSequenceEncoder(temp, fps)
            val iterator = frames.iterator()
            var index = 0

            while (iterator.hasNext()) {
                if (isCancelled() || Thread.currentThread().isInterrupted) {
                    throw CancellationException("Экспорт видео отменён")
                }

                encoder.encodeImage(iterator.next())
                index++
                onProgress(index, totalFrames)
            }

            check(index == totalFrames) {
                "Ожидалось $totalFrames кадров, получено $index"
            }

            encoder.finish()
            encoder = null

            Files.move(
                temp.toPath(),
                target.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
            )
        } finally {
            try {
                encoder?.finish()
            } catch (_: Exception) {
            }
            if (temp.exists()) {
                temp.delete()
            }
        }
    }
}
