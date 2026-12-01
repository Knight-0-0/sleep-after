package com.dafeiyu.sleepafter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.os.SystemClock
import android.util.AttributeSet
import android.view.View
import kotlin.math.sin
import kotlin.random.Random

/**
 * 夜空：星点固定位置，各自缓慢明暗闪烁。
 * 只在可见时跑，且限帧到 ~20fps，不给电池添负担。
 */
class NightSkyView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private class Star(
        val x: Float, val y: Float, val r: Float,
        val phase: Float, val speed: Float, val base: Float
    )

    private val stars = ArrayList<Star>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private var time = 0f
    private var lastFrame = 0L
    private var seeded = false
    private var animator: ValueAnimator? = null

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        if (w == 0 || h == 0 || seeded) return
        seeded = true
        val density = resources.displayMetrics.density
        val rnd = Random(20261130)
        stars.clear()
        // 稀疏一点：按面积给星，避免变成噪点
        val count = (w * h / (density * density * 1600f)).toInt().coerceIn(16, 40)
        for (i in 0 until count) {
            stars.add(
                Star(
                    x = rnd.nextFloat() * w,
                    y = rnd.nextFloat() * h * 0.85f,
                    r = (rnd.nextFloat() * 1.4f + 0.8f) * density,
                    phase = rnd.nextFloat() * 6.28f,
                    speed = rnd.nextFloat() * 0.5f + 0.35f,
                    base = rnd.nextFloat() * 0.3f + 0.2f
                )
            )
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (animator == null) {
            animator = ValueAnimator.ofFloat(0f, 100000f).apply {
                duration = 1000L * 60 * 60
                repeatCount = ValueAnimator.INFINITE
                addUpdateListener {
                    val now = SystemClock.uptimeMillis()
                    if (now - lastFrame < 50L) return@addUpdateListener
                    lastFrame = now
                    time = it.animatedValue as Float
                    invalidate()
                }
            }
        }
        animator?.start()
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!isShown) return
        for (s in stars) {
            val a = s.base + 0.5f * (sin(time * s.speed * 0.6f + s.phase) * 0.5f + 0.5f)
            paint.color = 0xFF9DC1FF.toInt()
            paint.alpha = (a * 255).toInt().coerceIn(0, 255)
            canvas.drawCircle(s.x, s.y, s.r, paint)
        }
    }
}
