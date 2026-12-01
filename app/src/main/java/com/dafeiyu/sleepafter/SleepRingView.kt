package com.dafeiyu.sleepafter

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 守夜页的进度圆环：围着月亮慢慢走完这一晚。
 * 每秒只给一个目标值，圆环自己平滑补间，看起来是连续流动的。
 */
class SleepRingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var target = 0f
    private var displayed = 0f
    private var animator: ValueAnimator? = null

    private fun dp(v: Float) = v * resources.displayMetrics.density

    private val track = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2.5f)
        color = 0x26FFFFFF
        strokeCap = Paint.Cap.ROUND
    }
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(10f)
        strokeCap = Paint.Cap.ROUND
        color = 0x269DC1FF
    }
    private val arc = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2.5f)
        strokeCap = Paint.Cap.ROUND
        color = 0xFF9DC1FF.toInt()
    }
    private val tipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0xFFEAF2FF.toInt()
    }

    fun setProgressAnimated(p: Float) {
        val t = p.coerceIn(0f, 1f)
        if (t == target) return
        target = t
        animator?.cancel()
        animator = ValueAnimator.ofFloat(displayed, t).apply {
            duration = 950L
            addUpdateListener {
                displayed = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f
        val cy = height / 2f
        val r = min(cx, cy) - dp(8f)
        val rect = RectF(cx - r, cy - r, cx + r, cy + r)
        canvas.drawCircle(cx, cy, r, track)
        if (displayed > 0.001f) {
            val sweep = 360f * displayed
            canvas.drawArc(rect, -90f, sweep, false, glow)
            canvas.drawArc(rect, -90f, sweep, false, arc)
            val rad = Math.toRadians((-90f + sweep).toDouble())
            val tx = cx + r * cos(rad).toFloat()
            val ty = cy + r * sin(rad).toFloat()
            canvas.drawCircle(tx, ty, dp(3.4f), tipPaint)
        }
    }
}
