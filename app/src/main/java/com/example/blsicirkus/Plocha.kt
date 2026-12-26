package com.example.blsicirkus

import android.graphics.Canvas
import android.graphics.PointF
import android.view.MotionEvent
import com.example.blsicirkus.Graph.Graf
import com.example.blsicirkus.engine.ISceneContext
import com.example.blsicirkus.engine.Scene

class Plocha: Scene {
    var graf0: Graf? = null
    var done_btn: CircleButton? = null

    var sceneContext: ISceneContext? = null

    override fun onAttach(sceneContext: ISceneContext) {
        this.sceneContext = sceneContext

        graf0 = Graf(sceneContext, PointF(0.1f, 0.2f), PointF(.8f, .8f))
        graf0?.change_uloha(Uloha.generate())
//        graf0.disabled = true

        done_btn = CircleButton(sceneContext, PointF(0.92f, 0.18f), 0.18f,
            sceneContext.get_drawable(R.drawable.done_0),
            sceneContext.get_drawable(R.drawable.done_1),
            {
            graf0?.change_uloha(Uloha.generate())
        })
    }

    override fun onDetach() {
    }

    override fun onSizeChanged(w: Int, h: Int) {
        graf0?.onSizeChanged()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        graf0?.onTouchEvent(event)
        done_btn?.onTouchEvent(event)
        return true
    }

    override fun update() {
        graf0?.update()
    }

    override fun handledraw(canvas: Canvas) {
        if (sceneContext == null) return
        canvas.drawColor(sceneContext!!.get_color(R.color.yellow3))
        graf0?.draw(canvas)
        done_btn?.draw(canvas)
    }
}