package com.example.blsicirkus

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Point
import android.graphics.PointF
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.MotionEvent
import androidx.core.content.ContextCompat
import com.example.blsicirkus.Graph.Graf
import com.example.blsicirkus.engine.SFView

class Plocha (ctx: Context, attrs: AttributeSet) : SFView (ctx, attrs) {

    val done_0: Drawable = ContextCompat.getDrawable(context, R.drawable.done_0)!!
    val done_1: Drawable = ContextCompat.getDrawable(context, R.drawable.done_1)!!
    val graf0 = Graf(this, PointF(0.1f, 0.2f))
    val done_btn = CircleButton(PointF(0.92f, 0.18f), 0.18f, done_0, done_1, {
        graf0.change_uloha(Uloha.generate())
    })

    init {
        graf0.change_uloha(Uloha.generate())
//        graf0.disabled = true
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        // update w, h for elements
        graf0.setSize ((0.8*w).toInt(), (0.8*h).toInt())
        done_btn.setSize (w, h)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        graf0.onTouchEvent(event)
        done_btn.onTouchEvent(event)
        return true
    }

    override fun update() {
        graf0.update()
    }

    override fun handledraw(canvas: Canvas) {
        canvas.drawColor(resources.getColor(R.color.yellow3))
        graf0.draw(canvas)
        done_btn.draw(canvas)
    }

}