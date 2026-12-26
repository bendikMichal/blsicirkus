package com.example.blsicirkus.engine

import android.graphics.Canvas
import android.view.MotionEvent

interface Scene {
    fun onAttach(sceneContext: ISceneContext)
    fun onDetach()
    fun onSizeChanged(w: Int, h: Int)
    fun onTouchEvent(event: MotionEvent): Boolean
    fun update()
    fun handledraw(canvas: Canvas)
}