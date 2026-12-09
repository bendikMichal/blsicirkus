package com.example.blsicirkus

import java.lang.System.currentTimeMillis

class Timer (var interval: Int, val callback: () -> Unit) {
    var start = 0L
    init {
        start = currentTimeMillis()
    }

    private fun should_trigger (): Boolean {
        val d = currentTimeMillis() - start
        return d >= interval
    }

    fun trigger () {
        if (!should_trigger()) return
        start = currentTimeMillis()
        callback()
    }
}