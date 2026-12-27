package com.example.blsicirkus.Graph

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Point
import android.graphics.drawable.Drawable
import com.example.blsicirkus.Utils
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

class Blska (val graf: Graf, val img: Drawable, val draggable: Boolean, val id: Int) {
    val SHOW_HITBOX = false

    val size = 0.2f
    var drag: Point? = null
    var last_pt: Point? = null
    var current_pos: Point = Point(graf.W/2, graf.H/2)
    fun getR () = size*Utils.unit(graf.W, graf.H)*0.8f

    fun move () {
        if (last_pt == null) return
        val p = last_pt!!
        val delta = 0.6
        current_pos.x += ((p.x - current_pos.x) * delta).roundToInt()
        current_pos.y += ((p.y - current_pos.y) * delta).roundToInt()
        if (current_pos.x < 0) current_pos.x = 0
        if (current_pos.x > graf.W) current_pos.x = graf.W
        if (current_pos.y < 0) current_pos.y = 0
        if (current_pos.y > graf.H) current_pos.y = graf.H
    }

    fun isIn (px: Int, py: Int): Boolean {
        if (last_pt == null) return false
        val p = last_pt!!
        val x = p.x
        val y = p.y
        val r = getR()
        val dist = sqrt((x - px.toDouble()).pow(2.0) + (y - py.toDouble()).pow(2.0))
        return dist <= r
    }

    fun draw (canvas: Canvas, p: Point) {
        last_pt = if (drag == null) p else drag!!
        if (!draggable) return
        val pt = current_pos
        // outline
        val selected: Blska? = graf.selected
        val sp: Point? = selected?.drag
        if (selected != null && sp != null && this != selected) {
            if (isIn(sp.x, sp.y))
                Utils.draw_fit(graf.W, graf.H, canvas, graf.blska_outline_img, pt, size*1.1f, xoff = -0.02f, yoff = -0.03f)
        }
        // blska
        Utils.draw_fit(graf.W, graf.H, canvas, img, pt, size, xoff = -0.02f, yoff = -0.03f)

        // hitbox
        if (SHOW_HITBOX)
            canvas.drawCircle(pt.x.toFloat(), pt.y.toFloat(), getR(), Paint().apply {
                    strokeWidth = 8f
                    color = if (selected == null) Color.BLACK else Color.GREEN
                    style = Paint.Style.STROKE
                }
            )
    }
}