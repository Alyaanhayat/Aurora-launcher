package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class StarSeed(
    val nx: Float,
    val ny: Float,
    val radius: Float,
    val speed: Float,
    val phaseOffset: Float
)

@Composable
fun LiveWallpaperCanvas(
    presetIndex: Int,
    isDark: Boolean,
    pagerParallax: Float = 0f,
    modifier: Modifier = Modifier
) {
    var timeSec by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(presetIndex) {
        val startNanos = System.nanoTime()
        while (true) {
            withFrameNanos { frameTime ->
                timeSec = ((frameTime - startNanos) / 1_000_000_000.0).toFloat()
            }
        }
    }

    val particles = remember {
        List(46) { i ->
            StarSeed(
                nx = ((i * 67 + 13) % 100) / 100f,
                ny = ((i * 39 + 29) % 100) / 100f,
                radius = 1.6f + (i % 4) * 1.1f,
                speed = 0.014f + (i % 5) * 0.006f,
                phaseOffset = i * 0.7f
            )
        }
    }
    val wavePath = remember { Path() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val parallaxX = pagerParallax * w * 0.14f

        when (presetIndex) {
            // 5: Live Aurora
            5 -> {
                val bgColors = if (isDark) {
                    listOf(Color(0xFF060B18), Color(0xFF0B1832), Color(0xFF120E29))
                } else {
                    listOf(Color(0xFF12264A), Color(0xFF1D3F6E), Color(0xFF2B2259))
                }
                drawRect(brush = Brush.verticalGradient(bgColors))

                particles.forEach { star ->
                    val sx = (((star.nx * w) + parallaxX * 0.3f) % w + w) % w
                    val sy = star.ny * h * 0.72f
                    val alpha = 0.25f + 0.55f * (0.5f + 0.5f * sin(timeSec * 1.5f + star.phaseOffset))
                    drawCircle(
                        color = Color(0xFFE0F2FE).copy(alpha = alpha),
                        radius = star.radius,
                        center = Offset(sx, sy)
                    )
                }

                drawWaveCurtain(
                    path = wavePath,
                    w = w,
                    h = h,
                    baseY = h * 0.34f,
                    amp = h * 0.075f,
                    phase = timeSec * 0.65f,
                    parallaxX = parallaxX,
                    topColor = Color(0xFF22D3EE).copy(alpha = 0.42f),
                    bottomColor = Color.Transparent
                )
                drawWaveCurtain(
                    path = wavePath,
                    w = w,
                    h = h,
                    baseY = h * 0.48f,
                    amp = h * 0.09f,
                    phase = timeSec * 0.48f + 2.1f,
                    parallaxX = parallaxX * 1.25f,
                    topColor = Color(0xFFA855F7).copy(alpha = 0.36f),
                    bottomColor = Color.Transparent
                )
                drawWaveCurtain(
                    path = wavePath,
                    w = w,
                    h = h,
                    baseY = h * 0.62f,
                    amp = h * 0.065f,
                    phase = timeSec * 0.8f + 4.0f,
                    parallaxX = parallaxX * 1.45f,
                    topColor = Color(0xFF34D399).copy(alpha = 0.32f),
                    bottomColor = Color.Transparent
                )
            }

            // 6: Live Horizon Waves
            6 -> {
                val bgColors = if (isDark) {
                    listOf(Color(0xFF071324), Color(0xFF0F2744), Color(0xFF172554))
                } else {
                    listOf(Color(0xFF1E3A8A), Color(0xFF0284C7), Color(0xFF38BDF8))
                }
                drawRect(brush = Brush.verticalGradient(bgColors))

                // Soft horizon glow orb
                val orbCenter = Offset(
                    x = w * 0.5f + sin(timeSec * 0.35f) * w * 0.14f - parallaxX * 0.5f,
                    y = h * 0.32f + cos(timeSec * 0.45f) * h * 0.04f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFBAE6FD).copy(alpha = 0.42f),
                            Color(0xFF38BDF8).copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        center = orbCenter,
                        radius = w * 0.65f
                    ),
                    radius = w * 0.65f,
                    center = orbCenter
                )

                drawWaveCurtain(
                    path = wavePath,
                    w = w,
                    h = h,
                    baseY = h * 0.46f,
                    amp = h * 0.055f,
                    phase = timeSec * 0.85f,
                    parallaxX = parallaxX * 0.9f,
                    topColor = Color(0xFF7DD3FC).copy(alpha = 0.34f),
                    bottomColor = Color(0xFF0284C7).copy(alpha = 0.08f)
                )
                drawWaveCurtain(
                    path = wavePath,
                    w = w,
                    h = h,
                    baseY = h * 0.58f,
                    amp = h * 0.065f,
                    phase = timeSec * 0.6f + 1.5f,
                    parallaxX = parallaxX * 1.2f,
                    topColor = Color(0xFF818CF8).copy(alpha = 0.32f),
                    bottomColor = Color(0xFF312E81).copy(alpha = 0.12f)
                )
                drawWaveCurtain(
                    path = wavePath,
                    w = w,
                    h = h,
                    baseY = h * 0.71f,
                    amp = h * 0.05f,
                    phase = timeSec * 1.0f + 3.2f,
                    parallaxX = parallaxX * 1.5f,
                    topColor = Color(0xFFE0F2FE).copy(alpha = 0.25f),
                    bottomColor = Color.Transparent
                )
            }

            // 7: Live Cosmic Stardust
            else -> {
                val bgColors = if (isDark) {
                    listOf(Color(0xFF0A0518), Color(0xFF180C32), Color(0xFF090D1C))
                } else {
                    listOf(Color(0xFF31105E), Color(0xFF4C1D95), Color(0xFF1E1B4B))
                }
                drawRect(brush = Brush.verticalGradient(bgColors))

                val orbA = Offset(
                    x = w * (0.28f + 0.10f * sin(timeSec * 0.32f)) - parallaxX * 0.4f,
                    y = h * (0.30f + 0.06f * cos(timeSec * 0.28f))
                )
                val orbB = Offset(
                    x = w * (0.74f + 0.08f * cos(timeSec * 0.25f)) - parallaxX * 0.7f,
                    y = h * (0.64f + 0.07f * sin(timeSec * 0.36f))
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFF472B6).copy(alpha = 0.34f), Color.Transparent),
                        center = orbA,
                        radius = w * 0.56f
                    ),
                    radius = w * 0.56f,
                    center = orbA
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF60A5FA).copy(alpha = 0.32f), Color.Transparent),
                        center = orbB,
                        radius = w * 0.58f
                    ),
                    radius = w * 0.58f,
                    center = orbB
                )

                particles.forEachIndexed { idx, p ->
                    val driftY = ((p.ny - timeSec * p.speed) % 1f + 1f) % 1f
                    val driftX = ((p.nx + 0.03f * sin(timeSec * 0.7f + p.phaseOffset) + parallaxX / w) % 1f + 1f) % 1f
                    val alpha = 0.30f + 0.55f * (0.5f + 0.5f * cos(timeSec * 1.4f + idx))
                    val color = if (idx % 3 == 0) Color(0xFFFBCFE8) else Color(0xFFBAE6FD)
                    drawCircle(
                        color = color.copy(alpha = alpha),
                        radius = p.radius * 1.25f,
                        center = Offset(driftX * w, driftY * h)
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWaveCurtain(
    path: Path,
    w: Float,
    h: Float,
    baseY: Float,
    amp: Float,
    phase: Float,
    parallaxX: Float,
    topColor: Color,
    bottomColor: Color
) {
    path.reset()
    val steps = 22
    val stepW = w / steps
    path.moveTo(0f, h)
    for (i in 0..steps) {
        val x = i * stepW
        val norm = (x + parallaxX) / w.coerceAtLeast(1f)
        val y = baseY +
            sin(norm * 2.0 * PI + phase).toFloat() * amp +
            cos(norm * 3.4 * PI - phase * 0.65).toFloat() * (amp * 0.42f)
        path.lineTo(x, y)
    }
    path.lineTo(w, h)
    path.close()

    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            colors = listOf(topColor, bottomColor),
            startY = baseY - amp,
            endY = (baseY + h * 0.34f).coerceAtMost(h)
        )
    )
}
