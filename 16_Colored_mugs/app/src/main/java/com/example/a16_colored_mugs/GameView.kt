package com.example.a16_colored_mugs

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.random.Random

private data class Circle(var x: Float, var y: Float, val radius: Float, val color: Int) {
    fun contains(touchX: Float, touchY: Float): Boolean {
        val dx = touchX - x
        val dy = touchY - y
        return dx * dx + dy * dy <= radius * radius
    }
}

class GameView(context: Context, attrs: AttributeSet) : View(context, attrs) {
    var onFinished: () -> Unit = {}

    private val colors = listOf(0xD9424A, 0x1675D1, 0x298B54, 0xF49416, 0x8647B8, 0x00848A)
        .map { it or 0xFF000000.toInt() }
    private val circles = mutableListOf<Circle>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pocket = RectF()
    private var dragged: Circle? = null
    private var pointerId = -1
    private var offsetX = 0f
    private var offsetY = 0f

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w == 0 || h == 0) return

        val remainingColors = if (pocket.isEmpty) colors.shuffled() else circles.map { it.color }
        val radius = minOf(26f * resources.displayMetrics.density, w / 9f, h / 12f)
        pocket.set(w / 2f - 2 * radius, h - 4 * radius, w / 2f + 2 * radius, h - radius)
        val cellWidth = w / 3f
        val cellHeight = (pocket.top - radius) / 2f

        dragged = null
        circles.clear()
        remainingColors.forEachIndexed { index, color ->
            val x = index % 3 * cellWidth + radius + Random.nextFloat() * (cellWidth - 2 * radius)
            val y = index / 3 * cellHeight + radius + Random.nextFloat() * (cellHeight - 2 * radius)
            circles.add(Circle(x, y, radius, color))
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val target = circles.firstOrNull() ?: return
        paint.color = target.color
        canvas.drawRect(pocket, paint)
        circles.forEach { if (it !== dragged) drawCircle(canvas, it) }
        dragged?.let { drawCircle(canvas, it) }
    }

    private fun drawCircle(canvas: Canvas, circle: Circle) {
        paint.color = circle.color
        canvas.drawCircle(circle.x, circle.y, circle.radius, paint)
    }

    // The board handles drag gestures.
    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            val circle = circles.lastOrNull { it.contains(event.x, event.y) } ?: return false
            dragged = circle
            pointerId = event.getPointerId(0)
            offsetX = circle.x - event.x
            offsetY = circle.y - event.y
            invalidate()
            return true
        }

        val circle = dragged ?: return false
        when (event.actionMasked) {
            MotionEvent.ACTION_MOVE -> {
                val index = event.findPointerIndex(pointerId)
                if (index >= 0) move(circle, event.getX(index), event.getY(index))
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                val index = event.actionIndex
                if (event.getPointerId(index) != pointerId) return true
                move(circle, event.getX(index), event.getY(index))
                val r = circle.radius
                if (circle === circles.first() &&
                    pocket.contains(circle.x - r, circle.y - r, circle.x + r, circle.y + r)
                ) {
                    circles.removeAt(0)
                    if (circles.isEmpty()) onFinished()
                }
                dragged = null
            }
            MotionEvent.ACTION_CANCEL -> dragged = null
        }
        invalidate()
        return true
    }

    private fun move(circle: Circle, x: Float, y: Float) {
        circle.x = (x + offsetX).coerceIn(circle.radius, width - circle.radius)
        circle.y = (y + offsetY).coerceIn(circle.radius, height - circle.radius)
    }
}
