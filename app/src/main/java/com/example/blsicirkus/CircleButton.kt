package com.example.blsicirkus

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Point
import android.graphics.PointF
import android.graphics.drawable.Drawable
import android.view.MotionEvent
import com.example.blsicirkus.engine.ISceneContext
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

class CircleButton (val sceneContext: ISceneContext, val pos: PointF, val size: Float, val image: Drawable, val image_clicked: Drawable, val onPressed: () -> Unit, var disabled: Boolean = false) {
    val SHOW_HITBOX = false
    var pressed = false
    val W: Int get() = sceneContext.W
    val H: Int get() = sceneContext.H
    fun getR () = size*sceneContext.unit()/2

    fun isIn (px: Float, py: Float): Boolean {
        val x = pos.x*W
        val y = pos.y*H
        val r = getR()
        val dist = sqrt((x - px.toDouble()).pow(2.0) + (y - py.toDouble()).pow(2.0))
        return dist <= r
    }

    fun onTouchEvent(event: MotionEvent): Boolean {
        if (disabled) return false

        val x = event.x
        val y = event.y
        val touched = isIn(x, y)

        val action = event.actionMasked

        if (action == MotionEvent.ACTION_DOWN) {
            if (touched) {
                pressed = true
                return true
            }
        }
        if (action == MotionEvent.ACTION_UP) {
            if (pressed) {
                if (touched) onPressed()
                pressed = false
                return true
            }
        }
        return false
    }

    fun update() {
    }

    fun draw(canvas: Canvas) {
        val img = if (pressed) image_clicked else image
        val p = Point((pos.x*W).toInt(), (pos.y*H).toInt())
        Utils.draw_fit(W, H, canvas, img, p, size)

        // hitbox
        if (SHOW_HITBOX)
            canvas.drawCircle(p.x.toFloat(), p.y.toFloat(), getR(), Paint().apply {
                strokeWidth = 8f
                color = Color.RED
                style = Paint.Style.STROKE
            }
            )
    }
}