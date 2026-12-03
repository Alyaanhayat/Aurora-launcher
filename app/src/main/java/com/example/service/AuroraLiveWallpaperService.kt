package com.example.service

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.MotionEvent
import android.view.SurfaceHolder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class AuroraLiveWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = AuroraEngine()

    private inner class AuroraEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private var isVisible = false
        private var widthPx = 0
        private var heightPx = 0
        private var startTimeMs = System.currentTimeMillis()
        private var xOffset = 0.5f
        private var touchX = -1f
        private var touchY = -1f
        private var touchTimeMs = 0L

        private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val auroraPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val ripplePaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val wavePath = Path()

        private val stars = List(42) { idx ->
            val seed = (idx * 73 + 19) % 100
            val seedY = (idx * 41 + 37) % 100
            Triple(seed / 100f, seedY / 100f, 1.2f + (idx % 4) * 0.7f)
        }

        private val drawRunnable = object : Runnable {
            override fun run() {
                drawFrame()
                if (isVisible) {
                    handler.postDelayed(this, 32L)
                }
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            isVisible = visible
            handler.removeCallbacks(drawRunnable)
            if (visible) {
                handler.post(drawRunnable)
            }
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            widthPx = width
            heightPx = height
            drawFrame()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            super.onSurfaceDestroyed(holder)
            isVisible = false
            handler.removeCallbacks(drawRunnable)
        }

        override fun onOffsetsChanged(
            xOffset: Float,
            yOffset: Float,
            xOffsetStep: Float,
            yOffsetStep: Float,
            xPixelOffset: Int,
            yPixelOffset: Int
        ) {
            this.xOffset = xOffset
        }

        override fun onTouchEvent(event: MotionEvent) {
            if (event.action == MotionEvent.ACTION_DOWN || event.action == MotionEvent.ACTION_MOVE) {
                touchX = event.x
                touchY = event.y
                touchTimeMs = System.currentTimeMillis()
            }
            super.onTouchEvent(event)
        }

        private fun drawFrame() {
            val holder = surfaceHolder
            if (widthPx <= 0 || heightPx <= 0) return
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    renderAurora(canvas, widthPx.toFloat(), heightPx.toFloat())
                }
            } catch (_: Throwable) {
            } finally {
                if (canvas != null) {
                    runCatching { holder.unlockCanvasAndPost(canvas) }
                }
            }
        }

        private fun renderAurora(canvas: Canvas, w: Float, h: Float) {
            val elapsedSec = ((System.currentTimeMillis() - startTimeMs) / 1000.0).toFloat()
            val parallaxShift = (xOffset - 0.5f) * w * 0.16f

            // Deep midnight aurora sky
            bgPaint.shader = LinearGradient(
                0f, 0f, w * 0.4f, h,
                intArrayOf(
                    Color.rgb(7, 13, 28),
                    Color.rgb(12, 24, 48),
                    Color.rgb(16, 17, 40)
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, w, h, bgPaint)

            // Subtle twinkling stars
            stars.forEachIndexed { idx, (nx, ny, radius) ->
                val sx = ((nx * w + parallaxShift * 0.25f) % w + w) % w
                val sy = ny * h * 0.75f
                val pulse = 0.35f + 0.55f * (0.5f + 0.5f * sin(elapsedSec * 1.4f + idx))
                starPaint.color = Color.argb((pulse * 190).toInt().coerceIn(30, 220), 220, 238, 255)
                canvas.drawCircle(sx, sy, radius, starPaint)
            }

            // Three flowing aurora ribbons
            drawAuroraRibbon(
                canvas = canvas,
                w = w,
                h = h,
                baseY = h * 0.36f,
                amplitude = h * 0.085f,
                phase = elapsedSec * 0.7f,
                parallax = parallaxShift,
                topColor = Color.argb(135, 34, 211, 238),
                bottomColor = Color.argb(0, 34, 211, 238)
            )
            drawAuroraRibbon(
                canvas = canvas,
                w = w,
                h = h,
                baseY = h * 0.47f,
                amplitude = h * 0.095f,
                phase = elapsedSec * 0.52f + 1.8f,
                parallax = parallaxShift * 1.2f,
                topColor = Color.argb(125, 139, 92, 246),
                bottomColor = Color.argb(0, 139, 92, 246)
            )
            drawAuroraRibbon(
                canvas = canvas,
                w = w,
                h = h,
                baseY = h * 0.60f,
                amplitude = h * 0.07f,
                phase = elapsedSec * 0.85f + 3.4f,
                parallax = parallaxShift * 1.4f,
                topColor = Color.argb(105, 52, 211, 153),
                bottomColor = Color.argb(0, 52, 211, 153)
            )

            // Touch ripple glow
            val touchAgeMs = System.currentTimeMillis() - touchTimeMs
            if (touchX >= 0f && touchAgeMs in 0..1400L) {
                val progress = touchAgeMs / 1400f
                val r = min(w, h) * (0.08f + progress * 0.38f)
                val alpha = ((1f - progress) * 140).toInt().coerceIn(0, 255)
                ripplePaint.shader = RadialGradient(
                    touchX,
                    touchY,
                    r.coerceAtLeast(1f),
                    intArrayOf(Color.argb(alpha, 125, 211, 252), Color.TRANSPARENT),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(touchX, touchY, r, ripplePaint)
            }
        }

        private fun drawAuroraRibbon(
            canvas: Canvas,
            w: Float,
            h: Float,
            baseY: Float,
            amplitude: Float,
            phase: Float,
            parallax: Float,
            topColor: Int,
            bottomColor: Int
        ) {
            wavePath.reset()
            val steps = 20
            val stepW = w / steps
            wavePath.moveTo(0f, h)
            for (i in 0..steps) {
                val x = i * stepW
                val norm = (x + parallax) / w.coerceAtLeast(1f)
                val y = baseY +
                    sin(norm * 2.0 * PI + phase).toFloat() * amplitude +
                    cos(norm * 3.5 * PI - phase * 0.7).toFloat() * (amplitude * 0.45f)
                wavePath.lineTo(x, y)
            }
            wavePath.lineTo(w, h)
            wavePath.close()

            auroraPaint.shader = LinearGradient(
                0f, baseY - amplitude,
                0f, baseY + h * 0.32f,
                topColor,
                bottomColor,
                Shader.TileMode.CLAMP
            )
            canvas.drawPath(wavePath, auroraPaint)
        }
    }
}
