package com.example.blsicirkus

import android.graphics.PointF
import kotlin.math.max
import kotlin.math.min

class Uloha (var prechody: List<List<Int>>, var target: List<Int>, var riesenie: List<Int>, var mask: List<Int>) {
    // --- riesenie je najkratsia postupnost prikazov ---
    // vyznam zalezi od typu ulohy

    var state: MutableList<Int> = (0..<(target.size)).toMutableList()
    val shape = get_shape(target.size)
    enum class ZadanieTyp () {
        A, B
    }
    var typ: ZadanieTyp = ZadanieTyp.A

    fun check_correct (): Boolean {
        if (typ == ZadanieTyp.B) {
            val resulting_state = apply_riesenie(riesenie, prechody)
            return states_match(resulting_state, target)
        }

        return states_match(state, target)
    }

    fun states_match (a: List<Int>, target: List<Int>): Boolean {
        // dostali sme blsky, ktore vidime do stavu v akom ich chceme mat
        for (i in 0..<a.size) {
            // blska ktoru vidime, nie je tam kde ma byt
            if (mask[target[i]] == 1 && a[i] != target[i]) return false
        }
        return true
    }

    companion object {
        val MIN_VRCHOLY = 2
        val MAX_VRCHOLY = 6
        val UROVEN_1_MAX_DLZKA_RIESENIA = 5
        val UROVEN_1_MAX_POCET_FARIEB = 2

        fun get_uroven_min_uloh(uroven: Int): Int {
            return 15
        }

        fun apply_riesenie (riesenie: List<Int>, prechody: List<List<Int>>): List<Int> {
            var res: MutableList<Int> = (0..<(prechody[0].size)).toMutableList()
            for (prechod_id in riesenie) {
                val prechod = prechody[prechod_id]
                res = apply_prechod(prechod, res)
            }
            return res
        }

        fun apply_prechod (prechod: List<Int>, state: List<Int>): MutableList<Int> {
            val res = MutableList(prechod.size) {0}
            for (i in 0..<prechod.size) {
                val curr_val = state[i]
                val res_pos = prechod[i]
                res[res_pos] = curr_val
            }
            return res
        }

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

        fun generate_uroven (uroven: Int, percentage: Float): Uloha {
            var min_difficulty: Float = percentage-0.10f
            var max_difficulty: Float = percentage+0.15f
            if (percentage >= 1) {
                min_difficulty = 0.4f
                max_difficulty = 1f
            }

            val attempts = 150

            when (uroven) {
                1 -> {
                    while (true) {
                        var u = generate_uroven1()
                        for (i in 0..attempts) {
                            val d = get_difficulty_uroven1(u)
                            if (min_difficulty <= d && d <= max_difficulty) return u
                            u = generate_uroven1()
                        }
                        max_difficulty += 0.05f
                    }
                }
                else -> return generate()
            }
        }

        fun generate_uroven1 (): Uloha {
            val n = (MIN_VRCHOLY..MAX_VRCHOLY).random()
            val n_farieb = (1..UROVEN_1_MAX_POCET_FARIEB).random()
            val prechody = mutableListOf<List<Int>>()

            repeat (n_farieb) {
                prechody.add((0..<n).shuffled())
            }

            val blsky_cnt = 1
            val mask = (0..<n).map { if (it < blsky_cnt) 1 else 0 }.shuffled()

            val riesenie = mutableListOf<Int>()
            val dlzka = (1..UROVEN_1_MAX_DLZKA_RIESENIA).random()
            repeat (dlzka) {
                riesenie.add((0..<(n_farieb)).random())
            }

            val target = apply_riesenie(riesenie, prechody)
            val res = Uloha(prechody.toList(), target, riesenie, mask)
            res.typ = ZadanieTyp.A

            return res
        }

        fun get_difficulty_uroven1 (u: Uloha): Double {
            var count_of_pos_changes = 0

            var curr = (0..<(u.target.size)).toMutableList()
            for (prechod_id in u.riesenie) {
                val prechod = u.prechody[prechod_id]
                val new = apply_prechod(prechod, curr)
                if (!u.states_match(curr, new)) count_of_pos_changes++
                curr = new
            }

            val starting_state = (0..<(u.target.size)).toMutableList()
            return (
//                    0.4*(min(1.0, count_of_pos_changes/u.target.size.toDouble())) // prilis ceni napr. s 2 vrcholmi kde sa pohne raz
                    0.2*(min(1.0, count_of_pos_changes/max(u.riesenie.size, MAX_VRCHOLY).toDouble()))
//                    + 0.2*(u.target.size/MAX_VRCHOLY.toDouble())
                    + 0.2*(u.riesenie.size/UROVEN_1_MAX_DLZKA_RIESENIA.toDouble())
                    + 0.5*((u.prechody.count()*u.target.size)/(UROVEN_1_MAX_POCET_FARIEB*MAX_VRCHOLY).toDouble())
                    + (if (u.states_match(starting_state, u.target)) 0.0 else 0.1)
                    )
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
