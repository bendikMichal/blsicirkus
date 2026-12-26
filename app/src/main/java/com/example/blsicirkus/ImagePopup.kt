package com.example.blsicirkus

import android.graphics.Canvas
import android.graphics.Point
import android.graphics.PointF
import android.graphics.drawable.Drawable
import android.view.MotionEvent
import com.example.blsicirkus.engine.ISceneContext
import kotlin.math.max

class ImagePopup(val sceneContext: ISceneContext, val size: Float, val image: Drawable,
                 val buttonPos: PointF, val button_image: Drawable, val button_image_clicked: Drawable, val onPressed: () -> Unit) {

    val W: Int get() = sceneContext.W
    val H: Int get() = sceneContext.H
    var decrease_size = size

    val curtain_img = sceneContext.get_drawable(R.drawable.curtain)
    val button = CircleButton(sceneContext, buttonPos, 0.18f,
        button_image, button_image_clicked,
        {
            onPressed()
            decrease_size = size
        })

    fun onTouchEvent(event: MotionEvent): Boolean {
        return button.onTouchEvent(event)
    }

    fun update() {
        decrease_size *= 0.7f
        button.update()
    }

    fun draw(canvas: Canvas) {
        Utils.draw_fit_width(W, canvas, curtain_img,
            Point(W/2, (H/4-H*(decrease_size/10)).toInt()), 1.0f)

        Utils.draw_fit(W, H, canvas, image,
            Point(W/2, H/2), max(.0f, size-decrease_size))
        button.draw(canvas)
    }
}