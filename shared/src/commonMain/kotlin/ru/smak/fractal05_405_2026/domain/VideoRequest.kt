package ru.smak.fractal05_405_2026.domain

data class VideoRequest(
    val keyframes: List<Keyframe>,
    val duration: Int,
    val fps: Int,
) {
    val totalFrames: Long
        get() = duration.toLong() * fps
}
