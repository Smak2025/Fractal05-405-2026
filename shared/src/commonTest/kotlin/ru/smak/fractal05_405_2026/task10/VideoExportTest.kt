package ru.smak.fractal05_405_2026.task10

import ru.smak.fractal05_405_2026.domain.ColorSchemes
import ru.smak.fractal05_405_2026.domain.Keyframe
import ru.smak.fractal05_405_2026.domain.Plane
import ru.smak.fractal05_405_2026.domain.VideoRequest
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

class VideoExportTest {

    @Test
    fun exportsShortMp4() {
        val start = Keyframe(
            plane = Plane(-2.0, 1.0, -1.0, 1.0, 64, 64),
            power = 2,
            colorScheme = ColorSchemes.Original,
            nMax = 100,
            rSquared = 4.0,
        )
        val end = Keyframe(
            plane = Plane(-0.8, -0.7, -0.2, -0.1, 64, 64),
            power = 2,
            colorScheme = ColorSchemes.Ocean,
            nMax = 100,
            rSquared = 4.0,
        )

        val output = File.createTempFile("fractal-tour-test-", ".mp4")
        output.delete()

        try {
            FractalTour.export(
                request = VideoRequest(
                    keyframes = listOf(start, end),
                    duration = 1,
                    fps = 5,
                ),
                output = output,
                width = 64,
                height = 64,
            )

            assertTrue(output.exists(), "Видеофайл должен быть создан")
            assertTrue(output.length() > 0, "Видеофайл не должен быть пустым")
        } finally {
            output.delete()
        }
    }
}
