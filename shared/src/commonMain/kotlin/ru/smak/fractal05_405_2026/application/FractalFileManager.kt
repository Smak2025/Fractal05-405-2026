package ru.smak.fractal05_405_2026.application

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.openFileSaver
import io.github.vinceglb.filekit.writeString
import ru.smak.fractal05_405_2026.domain.Plane
import io.github.vinceglb.filekit.readString
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.write
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ru.smak.fractal05_405_2026.domain.FractalRenderer
import java.awt.Color
import java.awt.Font
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO

object FractalFileManager {

    suspend fun save(plane: Plane): Boolean {
        return try {
            val file = FileKit.openFileSaver(
                suggestedName = "my_fractal",
                defaultExtension = "frac",
                allowedExtensions = setOf("frac")
            ) ?: return false
            val text = "${plane.xMin},${plane.xMax},${plane.yMin},${plane.yMax}"
            file.writeString(text)
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun load(): Plane? {
        return try {
            val file = FileKit.openFilePicker(type = FileKitType.File("frac")) ?: return null
            val parts = file.readString().split(",")

            if (parts.size == 4) {
                Plane(
                    xMin = parts[0].toDouble(),
                    xMax = parts[1].toDouble(),
                    yMin = parts[2].toDouble(),
                    yMax = parts[3].toDouble()
                )
            } else null
        } catch (e: Exception) {
            null
        }
    }

    fun saveAsImage(plane: Plane, renderer: FractalRenderer) {
        if (plane.width <= 0 || plane.height <= 0) return

        CoroutineScope(Dispatchers.IO).launch {
            // Открываем файловый менеджер (на windows - проводник, для linux - проверить)
            val file = FileKit.openFileSaver(
                suggestedName = "fractal",
                defaultExtension = "png",
                allowedExtensions = setOf("png", "jpg", "jpeg")
            ) ?: return@launch

            // Определяем формат по концовке имени файла
            val fileName = file.name.lowercase()
            val format = if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) "jpg" else "png"

            // Создаем изображение фрактала
            val pixels = renderer.render(plane)
            val image = BufferedImage(plane.width, plane.height, BufferedImage.TYPE_INT_RGB)
            image.setRGB(0, 0, plane.width, plane.height, pixels, 0, plane.width)


            // Слева снизу (на изображении) показаны координаты видимой области (на чёрном прямоугольнике)
            val g = image.createGraphics()
            val text = "Re: [${plane.xMin}; ${plane.xMax}], Im: [${plane.yMin}; ${plane.yMax}]"

            g.color = Color.BLACK
            g.fillRect(10, image.height - 30, 420, 22)

            g.color = Color.WHITE
            g.font = Font("Arial", Font.PLAIN, 12)
            g.drawString(text, 15, image.height - 15)
            g.dispose()


            val byteStream = ByteArrayOutputStream()
            ImageIO.write(image, format, byteStream)
            file.write(byteStream.toByteArray())
        }
    }

}