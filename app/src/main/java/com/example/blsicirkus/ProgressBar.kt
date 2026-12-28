package com.example.blsicirkus

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Point
import android.graphics.PointF
import android.graphics.RectF
import com.example.blsicirkus.engine.ISceneContext
import kotlin.math.max
import kotlin.math.min

class ProgressBar (val sceneContext: ISceneContext, val pos: PointF, val size: Float) {
    val W: Int get() = sceneContext.W
    val H: Int get() = sceneContext.H

    var percentage = 0.0f
    var _current_percentage = 0.0f

    val img = sceneContext.get_drawable(R.drawable.progress_bar)

    fun update() {
        if (percentage > 1) percentage = 1f
        _current_percentage += (percentage-_current_percentage)*.6f
        if (_current_percentage > 1) _current_percentage = 1f
    }

    fun Canvas.drawRoundRectWH(
        left: Float,
        top: Float,
        w: Float,
        h: Float,
        rx: Float,
        ry: Float,
        paint: Paint
    ) {
        drawRoundRect(RectF(left, top, left + w, top + h), rx, ry, paint)
    }

    fun draw(canvas: Canvas) {
        val p = Point((pos.x * W).toInt(), (pos.y * H).toInt())

        Utils.draw_fit(W, H, canvas, img, p, size)

        if (_current_percentage > 0.0001f) {
            // vypocty pre progress
            val unit = sceneContext.unit()
            val total_width = size*unit
            val total_height = img.intrinsicHeight * (total_width/img.intrinsicWidth)
            val inside_width_percentage = 1-12f/374f
            val original_height = 39f
            val inside_height_percentage = 1-15f/original_height
            val top_percentage = 6f/original_height
            val inside_width = total_width*inside_width_percentage*_current_percentage
            val inside_height = total_height*inside_height_percentage

            val startx = p.x-total_width/2f+(1-inside_width_percentage)/2f*total_width
            val starty = p.y-total_height/2f+top_percentage*total_height
            val r = 7f*(total_height/original_height)
            canvas.drawRoundRectWH(startx, starty, inside_width, inside_height,
                r, r, Paint().apply {
                color = sceneContext.get_color(R.color.blue01)
            })
        }
    }
}