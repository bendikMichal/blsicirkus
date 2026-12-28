package com.example.blsicirkus.engine

import android.graphics.drawable.Drawable
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import kotlinx.coroutines.CoroutineScope

interface ISceneContext {
    public fun get_drawable (@DrawableRes id: Int): Drawable
    public fun get_color (@ColorRes id: Int): Int
    public fun request_scene_change (id: Int)
    public var W: Int
    public var H: Int
    var coroutineScopeDefault: CoroutineScope
    fun unit (): Int
}