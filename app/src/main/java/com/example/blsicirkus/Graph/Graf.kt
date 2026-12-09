package com.example.blsicirkus.Graph

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Point
import android.graphics.PointF
import android.graphics.drawable.Drawable
import android.view.MotionEvent
import androidx.core.content.ContextCompat
import androidx.core.graphics.toPoint
import com.example.blsicirkus.R
import com.example.blsicirkus.engine.SFView
import com.example.blsicirkus.Uloha
import com.example.blsicirkus.Utils
import kotlin.math.cos
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.PI
import kotlin.math.atan2

class Graf(val view: SFView, val Uorigin: PointF) {
    private val lock = Any()
    private val vrchol_img: Drawable =
        ContextCompat.getDrawable(view.context, R.drawable.vrchol)!!
    val blska_outline_img: Drawable =
        ContextCompat.getDrawable(view.context, R.drawable.blska_outline)!!
    private val blska_noleter_img: Drawable =
        ContextCompat.getDrawable(view.context, R.drawable.blska_noleter)!!
    private val blsky_img: List<Drawable> = listOf(
        ContextCompat.getDrawable(view.context, R.drawable.blska1)!!,
        ContextCompat.getDrawable(view.context, R.drawable.blska2)!!,
        ContextCompat.getDrawable(view.context, R.drawable.blska3)!!,
        ContextCompat.getDrawable(view.context, R.drawable.blska4)!!,
        ContextCompat.getDrawable(view.context, R.drawable.blska5)!!,
        ContextCompat.getDrawable(view.context, R.drawable.blska6)!!,
    )

    val PRECHODY_COLORS = listOf(
        view.resources.getColor(R.color.red2),
        view.resources.getColor(R.color.blue01),
        view.resources.getColor(R.color.green1),
    )
    val self_sipky = mapOf (
        view.resources.getColor(R.color.red2) to ContextCompat.getDrawable(view.context, R.drawable.arrow_self_0)!!,
        view.resources.getColor(R.color.blue01) to ContextCompat.getDrawable(view.context, R.drawable.arrow_self_1)!!,
        view.resources.getColor(R.color.green1) to ContextCompat.getDrawable(view.context, R.drawable.arrow_self_2)!!,
    )
    val sipky_heads = mapOf (
        view.resources.getColor(R.color.red2) to ContextCompat.getDrawable(view.context, R.drawable.arrow_head_0)!!,
        view.resources.getColor(R.color.blue01) to ContextCompat.getDrawable(view.context, R.drawable.arrow_head_1)!!,
        view.resources.getColor(R.color.green1) to ContextCompat.getDrawable(view.context, R.drawable.arrow_head_2)!!,
//        view.resources.getColor(R.color.purple1) to ContextCompat.getDrawable(view.context, R.drawable.arrow_head_3)!!,
    )

    var disabled = false
    var uloha: Uloha? = null
    var blsky: MutableList<Blska> = mutableListOf()
    var arrows: MutableList<Arrow> = mutableListOf()
    var selected: Blska? = null
    var W: Int = 1
    var H: Int = 1

    fun get_posun_sipky (id: Int) = id*min(W, H)*0.04f
    fun get_origin_x () = Uorigin.x * view.W.toFloat()
    fun get_origin_y () = Uorigin.y * view.H.toFloat()

    fun get_vrchol_center (i: Int) : Point {
        return PointF(uloha!!.shape[i].x*W, uloha!!.shape[i].y*H).toPoint()
    }

    fun onTouchEvent(event: MotionEvent): Boolean {
        if (disabled) return false

        val x = event.x.toInt() - get_origin_x().toInt()
        val y = event.y.toInt() - get_origin_y().toInt()

        val action = event.actionMasked

        // drag and drop blsiek
        if (action == MotionEvent.ACTION_DOWN) {
            for (b in blsky) {
                val hit = b.isIn(x, y) && b.draggable
                if (hit && selected == null) {
                    selected = b
                    b.drag = Point(x, y)
                    return true
                }
            }
        }
        if (action == MotionEvent.ACTION_MOVE) {
            if (selected != null) {
                selected!!.drag!!.x = x
                selected!!.drag!!.y = y
                return true
            }
        }
        if (action == MotionEvent.ACTION_UP) {
            if (selected != null) {
                val pt = selected!!.drag!!
                // swap
                val touched = blsky.filter { it.isIn(pt.x, pt.y) && it != selected }
                if (touched.isNotEmpty()) {
                    val swapwith = touched.first()
                    swap_blsky(selected!!, swapwith)
                }
                selected!!.drag = null
                selected = null
                return true
            }
            selected = null
        }
        return false
    }

    fun update() {
        synchronized(lock) {
            for (b in blsky) {
                b.move()
            }
        }
    }

    fun draw(canvas: Canvas) {
        canvas.save()
        canvas.translate(get_origin_x(), get_origin_y())
        // clipne, kreslenie v ramci w, h a posunu
//        canvas.clipRect(0f, 0f, W.toFloat(), H.toFloat())
//        canvas.drawColor(view.resources.getColor(R.color.yellow3))

        synchronized(lock) {
            var u = uloha!!

            for (i in 0..<(u.target.size)) {
                //val p = get_vrchol_center(i)
                val p = PointF(u.shape[i].x*W, u.shape[i].y*H).toPoint()
                Utils.draw_fit(W, H, canvas, vrchol_img, p, 0.2f)
            }

            for (a in arrows) {
                a.draw(canvas)
            }

            // separatne kvoli layeringu
            for (i in 0..<(u.target.size)) {
                if (blsky[i] == selected) continue // preskoc selected
                val p = get_vrchol_center(i)
                blsky[i].draw(canvas, p)
            }
            // selected vykresli navrchu uplne
            if (selected != null) selected!!.draw(canvas, Utils.TOPLEFT)
        }


        canvas.restore()
    }

    fun change_uloha (u: Uloha) {
        synchronized(lock) {
            uloha = u
            blsky = mutableListOf()
            for (i in 0..<(u.target.size)) {
                var img = blska_noleter_img
                if (u.mask[i] == 1)
                    img = blsky_img[u.state[i]]
                blsky.add(Blska(this@Graf, img, u.mask[i] == 1))
            }

            arrows = mutableListOf()
            var i = 0
            for (prechod in u.prechody) {
                val c = PRECHODY_COLORS[i]
                for (j in 0..<prechod.size) {
                    arrows.add(Arrow(this, j, prechod[j], c, i))
                }
                i++
            }
        }
    }

    fun setSize (nW: Int, nH: Int) {
       W = nW
       H = nH
    }

    fun swap_blsky (a: Blska, b: Blska) {
        val i1 = blsky.indexOf(a)
        val i2 = blsky.indexOf(b)

        var tmpi = uloha!!.state[i1]
        uloha!!.state[i1] = uloha!!.state[i2]
        uloha!!.state[i2] = tmpi
        var tmpb = a
        blsky[i1] = blsky[i2]
        blsky[i2] = tmpb
    }

}