package com.example.blsicirkus

import android.graphics.PointF
import kotlin.random.Random

class Uloha (var prechody: List<List<Int>>, var target: List<Int>, var riesenie: List<Int>, var mask: List<Int>) {
    // riesenie je najkratsia postupnost prikazov

    // todo: tvary resp. layouts
    var state: MutableList<Int> = (0..<(target.size)).toMutableList()
    val shape = get_shape(target.size)

    companion object {
        val MIN_VRCHOLY = 2
        val MAX_VRCHOLY = 6

        fun generate (): Uloha {
            val n = (MIN_VRCHOLY..MAX_VRCHOLY).random()
            val n_farieb = 2
            val prechody = mutableListOf<List<Int>>()

            repeat (n_farieb) {
                prechody.add((0..<n).shuffled())
            }

            val blsky_cnt = (1..n).random()
            val mask = (0..<n).map { if (it < blsky_cnt) 1 else 0 }.shuffled()

            return Uloha(prechody.toList(), (0..<n).toList(), listOf(), mask)
        }

        fun get_shape (n: Int): List<PointF> {
            val shapes = mapOf(
                2 to listOf(
                    PointF(.3f, .5f),
                    PointF(.7f, .5f)
                ),
                3 to listOf(
                    PointF(.3f, .6f),
                    PointF(.7f, .6f),
                    PointF(.5f, .3f),
                ),
                4 to listOf(
                    PointF(.3f, .5f),
                    PointF(.5f, .8f),
                    PointF(.7f, .5f),
                    PointF(.5f, .2f),
                ),
                5 to listOf(
                    PointF(.2f, .5f),
                    PointF(.35f, .8f),
                    PointF(.65f, .8f),
                    PointF(.65f, .2f),
                    PointF(.35f, .2f),
                ),
                6 to listOf(
                    PointF(.2f, .5f),
                    PointF(.35f, .8f),
                    PointF(.65f, .8f),
                    PointF(.8f, .5f),
                    PointF(.65f, .2f),
                    PointF(.35f, .2f),
                ),
            )
            return shapes[n]!!
        }
    }
}
