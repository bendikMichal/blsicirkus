package com.example.blsicirkus.engine

import android.content.Context
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.MotionEvent
import androidx.core.content.ContextCompat
import com.example.blsicirkus.Utils
import com.example.blsicirkus.ZadanieTypA
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.coroutines.CoroutineContext
import kotlin.math.max
import kotlin.math.min

class SceneHolder(ctx: Context, attrs: AttributeSet) : SFView (ctx, attrs), ISceneContext {
    val assets = mutableMapOf<Int, Drawable>()
    val colors = mutableMapOf<Int, Int>()
    override fun get_drawable(id: Int): Drawable {
        return assets.getOrPut(id) { ContextCompat.getDrawable(context.applicationContext, id)!! }
    }
    override fun get_color(id: Int): Int{
        return colors.getOrPut(id) { this@SceneHolder.resources.getColor(id, null) }
    }
    override fun unit (): Int {
        return Utils.unit(W, H)
    }

    override var coroutineScopeDefault: CoroutineScope = CoroutineScope(Dispatchers.Default)

    var scenes = mutableListOf<Scene>(
        ZadanieTypA(1)
    )
    var active_scene_id = -1
    var scene_q = mutableListOf<Int>()

//    override fun surfaceCreated(holder: SurfaceHolder) {
//        super.surfaceCreated(holder)
//        set_active_scene(0) // uz existuje surface
//    }
    init {
        set_active_scene(0)
    }

    fun get_active_scene () = scenes[active_scene_id]
    fun set_active_scene (id: Int) {
        if (id == active_scene_id) return
        if (id < 0 || id >= scenes.size) return
        if (active_scene_id >= 0) get_active_scene().onDetach()
        active_scene_id = id
        get_active_scene().onAttach(this)
    }
    override fun request_scene_change (id: Int) {
        synchronized(scene_q) {
            scene_q.add(id)
        }
    }


    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        get_active_scene().onSizeChanged(w, h)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        return get_active_scene().onTouchEvent(event)
    }

    override fun update() {
        synchronized(scene_q) {
            if (scene_q.isNotEmpty()) {
                set_active_scene(scene_q.removeAt(0))
            }
        }
        get_active_scene().update()
    }

    override fun handledraw(canvas: Canvas) {
        get_active_scene().handledraw(canvas)
    }
}
