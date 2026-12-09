package com.example.blsicirkus.engine

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.SurfaceHolder
import android.view.SurfaceView

open class SFView(ctx: Context, attrs: AttributeSet): SurfaceView(ctx, attrs), SurfaceHolder.Callback {
    @Volatile var W: Int = 1
    @Volatile var H: Int = 1
    lateinit var thread: ViewThread
    init {
        holder.addCallback(this)
    }

    open fun update(): Unit {

    }
    open fun handledraw (canvas: Canvas): Unit {

    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        thread = ViewThread(this, { update() }, { handledraw(it) })
        thread.start()
    }
    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        W = width
        H = height
    }
    override fun surfaceDestroyed(holder: SurfaceHolder) {
        var retry = true
        thread.running = false

        while (retry) {
            try {
                thread.join()
                retry = false
            }
            catch (e :InterruptedException) {}
        }
    }
}