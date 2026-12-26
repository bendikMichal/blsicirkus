package com.example.blsicirkus

import android.graphics.Canvas
import android.graphics.Point
import android.graphics.drawable.Drawable
import kotlin.math.PI
import kotlin.math.min

object Utils {
    val TOPLEFT = Point(0, 0)
    fun draw_fit(W: Int, H: Int, canvas: Canvas, icon: Drawable, p: Point, size: Float, xoff: Float = 0f, yoff: Float = 0f,
            flip_x: Boolean = false, flip_y: Boolean = false, angle: Double = 0.0
    ) {
        val min_size = min(W, H)
        val nw = min_size*size
        val nh = icon.intrinsicHeight * (nw/icon.intrinsicWidth)
        val cx = p.x+xoff*min_size
        val cy = p.y+yoff*min_size
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate((angle/PI*180).toFloat())
        canvas.scale(if (flip_x) -1f else 1f, if (flip_y) -1f else 1f)
        icon.setBounds(
            (-nw/2).toInt(), (-nh/2).toInt(),
            (nw/2).toInt(), (nh/2).toInt()
        )
        icon.draw(canvas)
        canvas.restore()
    }

    fun draw_fit_width(W: Int, canvas: Canvas, icon: Drawable, p: Point, size: Float, xoff: Float = 0f, yoff: Float = 0f
    ) {
        val chosen_size = W
        val nw = chosen_size*size
        val nh = icon.intrinsicHeight * (nw/icon.intrinsicWidth)
        val cx = p.x+xoff*chosen_size
        val cy = p.y+yoff*chosen_size
        canvas.save()
        canvas.translate(cx, cy)
        icon.setBounds(
            (-nw/2).toInt(), (-nh/2).toInt(),
            (nw/2).toInt(), (nh/2).toInt()
        )
        icon.draw(canvas)
        canvas.restore()
    }
}