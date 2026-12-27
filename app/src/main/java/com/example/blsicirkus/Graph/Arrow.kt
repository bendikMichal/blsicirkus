package com.example.blsicirkus.Graph

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.drawable.Drawable
import com.example.blsicirkus.Utils
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class Arrow (val graf: Graf, val origin_from: Int, val origin_to: Int, val color: Int, val posun_id: Int) {
    fun update () {
    }

    fun draw (canvas: Canvas) {
        val posun_sipky = graf.get_posun_sipky(posun_id)
        val from = graf.get_vrchol_center(origin_from)
        val to = graf.get_vrchol_center(origin_to)
        val W = graf.W
        val H = graf.H

        val angle = atan2((from.y-to.y).toDouble(), (from.x-to.x).toDouble())
        val angle90 = angle+PI/2.0
        val size = Utils.unit(W, H)*0.11
        // offset aby sipky neboli vnutri vrcholov
        val offx = -cos(angle)*size
        val offy = -sin(angle)*size
        // posun vlavo, vpravo aby 2 siky smerujuce do toho isteho neboli v sebe
        val movx = cos(angle90)*(size/5+posun_sipky)
        val movy = sin(angle90)*(size/5+posun_sipky)

        val same = from == to
        if (same) {
            val sipka: Drawable = graf.self_sipky[color]!!
            //                                                magia co vznikla testovanim   vvvvvvvvvvvvvvvvvvvv
            val center_angle = atan2((H/2-to.y).toDouble(), (W/2-to.x).toDouble())-PI*1.2+posun_sipky/25
            // posun aby sipka nebola vo vrchole
            val sz = 0.14f
            val xoff = (sz*1.2*cos(center_angle)).toFloat()
            val yoff = (sz*sin(center_angle)).toFloat()
            Utils.draw_fit(W, H, canvas, sipka, from, 0.12f, xoff = xoff, yoff = yoff, angle = center_angle)
            return
        }

        // posuvanie sipky; chcelo to byt aby sa nebili tie iste orznej farby  o miesto
        from.x += (offx+movx).toInt()
        from.y += (offy+movy).toInt()
        to.x += (-offx+movx).toInt()
        to.y += (-offy+movy).toInt()

        // vypocet kontrolneho bodu pre zakrivenie sipky
        val ctrl = PointF(
            (from.x+to.x)/2f,
            (from.y+to.y)/2f
        )
        val center_angle = atan2(ctrl.y- (H/2), ctrl.x- (W/2))
        val inc = Utils.unit(W, H)*0.05
        ctrl.x += (cos(center_angle)*inc).toInt()
        ctrl.y += (sin(center_angle)*inc).toInt()

        val path = Path().apply {
            moveTo(from.x.toFloat(), from.y.toFloat())
            quadTo(ctrl.x, ctrl.y, to.x.toFloat(), to.y.toFloat())
//            lineTo(to.x.toFloat(), to.y.toFloat())
        }
        val p = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = Utils.unit(W, H)*(12f/900f)
            color = this@Arrow.color
        }

        canvas.drawPath(path, p)
        val angle_head = atan2((ctrl.y-to.y).toDouble(), (ctrl.x-to.x).toDouble())
//        val original_to = graf.get_vrchol_center(origin_to)
//        val angle_head = atan2((ctrl.y-original_to.y).toDouble(), (ctrl.x-original_to.x).toDouble())
//        val angle_head = angle
        Utils.draw_fit(W, H, canvas, graf.sipky_heads[color]!!, to, 0.155f, angle = angle_head+PI/4)
    }
}