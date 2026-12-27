package com.example.blsicirkus

import android.graphics.Canvas
import android.graphics.Point
import com.example.blsicirkus.engine.ISceneContext
import kotlin.math.max
import kotlin.math.min

class Zadavac(val sceneContext: ISceneContext, var povely: List<Int>) {
    val W: Int get() = sceneContext.W
    val H: Int get() = sceneContext.H

    var zadavac_size = 0.2f
    var povel_size = 0.1f
    var zadavac_img = sceneContext.get_drawable(R.drawable.zadavac)
    val povely_imgs = listOf (
        sceneContext.get_drawable(R.drawable.povel_0),
        sceneContext.get_drawable(R.drawable.povel_1),
        sceneContext.get_drawable(R.drawable.povel_2),
//        sceneContext.get_color(R.color.purple1) to sceneContext.get_drawable(R.drawable.povel_3),
    )

    var yoff = 0f
    var shown_povely_count = 0
    val timer = Timer(300) {
        if (shown_povely_count < povely.size) {
            shown_povely_count++
            yoff = -0.05f
        }
    }
    var povely_size_decrease = MutableList(povely.size) { povel_size }

    fun change_povely (newPovely: List<Int>) {
        povely = newPovely
        shown_povely_count = 0
        timer.start = System.currentTimeMillis()
        povely_size_decrease = MutableList(povely.size) { povel_size }
    }

    fun update() {
        timer.trigger()
        yoff *= 0.8f
    }

    fun draw(canvas: Canvas) {
        val m = sceneContext.unit()
        val final_width = m*zadavac_size + povely.size*povel_size*m*.9f
        val startx = (W*0.5f) - final_width/2

        val zadavac_pos = Point(startx.toInt(), (H * (0.13f+yoff)).toInt())
        Utils.draw_fit(W, H, canvas, zadavac_img, zadavac_pos, zadavac_size)

        for (i in 0..<(shown_povely_count)) {
            val size = max(.0f, povel_size - povely_size_decrease[i])
            val povel_pos = Point((startx + zadavac_size*m + (1.1f*i*povel_size*m)).toInt(), (H * 0.15f).toInt())
            Utils.draw_fit(W, H, canvas, povely_imgs[povely[i]], povel_pos, size)
            povely_size_decrease[i] *= 0.7f
        }

    }
}
