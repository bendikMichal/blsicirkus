package com.example.blsicirkus.Graph

import android.graphics.Canvas
import android.graphics.Point
import android.graphics.PointF
import android.graphics.drawable.Drawable
import android.view.MotionEvent
import androidx.core.graphics.toPoint
import com.example.blsicirkus.engine.ISceneContext
import com.example.blsicirkus.R
import com.example.blsicirkus.Uloha
import com.example.blsicirkus.Utils
import kotlin.math.min

class Graf(val sceneContext: ISceneContext, val UOrigin: PointF, val USize: PointF) {
    private val lock = Any()
    private val vrchol_img: Drawable =
        sceneContext.get_drawable(R.drawable.vrchol)
    val blska_outline_img: Drawable =
        sceneContext.get_drawable(R.drawable.blska_outline)
    private val blska_noleter_img: Drawable =
        sceneContext.get_drawable(R.drawable.blska_noleter)
    private val blsky_img: List<Drawable> = listOf(
        sceneContext.get_drawable(R.drawable.blska1),
        sceneContext.get_drawable(R.drawable.blska2),
        sceneContext.get_drawable(R.drawable.blska3),
        sceneContext.get_drawable(R.drawable.blska4),
        sceneContext.get_drawable(R.drawable.blska5),
        sceneContext.get_drawable(R.drawable.blska6),
    )

    val PRECHODY_COLORS = listOf(
        sceneContext.get_color(R.color.red2),
        sceneContext.get_color(R.color.blue01),
        sceneContext.get_color(R.color.green1),
    )
    val self_sipky = mapOf (
        sceneContext.get_color(R.color.red2)   to sceneContext.get_drawable(R.drawable.arrow_self_0),
        sceneContext.get_color(R.color.blue01) to sceneContext.get_drawable(R.drawable.arrow_self_1),
        sceneContext.get_color(R.color.green1) to sceneContext.get_drawable(R.drawable.arrow_self_2),
    )
    val sipky_heads = mapOf (
        sceneContext.get_color(R.color.red2)   to sceneContext.get_drawable(R.drawable.arrow_head_0),
        sceneContext.get_color(R.color.blue01) to sceneContext.get_drawable(R.drawable.arrow_head_1),
        sceneContext.get_color(R.color.green1) to sceneContext.get_drawable(R.drawable.arrow_head_2),
//        sceneContext.get_color(R.color.purple1)to sceneContext.get_drawable(R.drawable.arrow_head_3),
    )

    var disabled = false
    var uloha: Uloha? = null
    var blsky: MutableList<Blska> = mutableListOf()
    var arrows: MutableList<Arrow> = mutableListOf()
    var selected: Blska? = null
    var W: Int = 1
    var H: Int = 1

    init {
        onSizeChanged()
    }

    fun onSizeChanged () {
        W = (USize.x * sceneContext.W).toInt()
        H = (USize.y * sceneContext.H).toInt()
    }

    fun get_posun_sipky (id: Int) = id* Utils.unit(W, H) *0.04f
    fun get_origin_x () = UOrigin.x * sceneContext.W.toFloat()
    fun get_origin_y () = UOrigin.y * sceneContext.H.toFloat()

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
        onSizeChanged() // todo: nemusi byt takto len treba najst krajsie miesto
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
                blsky.add(Blska(this@Graf, img, u.mask[i] == 1, i))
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

    fun reset_stav_ulohy () {
        synchronized(lock) {
            val u = uloha!!
            u.state = (0..<(u.target.size)).toMutableList()
            blsky.sortBy { it.id }
        }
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