package com.example.blsicirkus.engine

import android.graphics.Canvas

class ViewThread (val vw: SFView, val update: () -> Unit, val draw: (canvas: Canvas) -> Unit): Thread() {
    companion object {
        val FRAME_PERIOD = 1000/30
        val MAX_STEPS = 10
    }
    @Volatile var running = true
    var last = System.currentTimeMillis()
    var acc = 0L

    init {
//        if (!GameState.init) {
//            GameState.init = true
//        }
//        else GameState.update()
    }
    override fun run() {
        val holder = vw.holder

        while (running) {
            var canvas: Canvas? = null
            try {
                // ==== UPDATING
                val start = System.currentTimeMillis()
                acc += start - last
                last = start
                var steps = 0

                // pusti pocet updatov = min(co sa nazbieralo, MAX_STEPS)
                while (acc > FRAME_PERIOD && steps < MAX_STEPS) {
                    // update
                    update()

                    acc -= FRAME_PERIOD
                    steps++
                }
                if (steps == MAX_STEPS) acc = 0

                // ==== DRAWING
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    synchronized(holder) {
                        draw(canvas)
                    }
                }

                val elapsedTime = System.currentTimeMillis() -start
                // wait
                if (elapsedTime <= FRAME_PERIOD) {
                    try {
                        sleep(FRAME_PERIOD - elapsedTime)
                    } catch (e: InterruptedException) {}
                }
            }
            finally {
                if (canvas != null) holder.unlockCanvasAndPost(canvas)
            }
        }
    }
}