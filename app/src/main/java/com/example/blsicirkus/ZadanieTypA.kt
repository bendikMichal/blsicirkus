package com.example.blsicirkus


import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.drawable.Drawable
import android.view.MotionEvent
import com.example.blsicirkus.engine.ISceneContext
import com.example.blsicirkus.engine.Scene
import com.example.blsicirkus.Graph.Graf

class ZadanieTypA: Scene {
    var graf0: Graf? = null
    var done_btn: CircleButton? = null
    var reset_btn: CircleButton? = null
    var zadavac: Zadavac? = null
    var wrong_img: Drawable? = null
    var correct_img: Drawable? = null
    var done_popup: ImagePopup? = null

    var sceneContext: ISceneContext? = null

    val done_size = 0.18f
    val reset_size = 0.15f
    fun new_uloha () {
        val u = Uloha.generate_uroven1()
        graf0?.change_uloha(u)
        zadavac?.change_povely(u.riesenie)
    }

    fun reset_button_y (): Float {
        if (sceneContext == null) return .0f
        val unit = sceneContext?.unit() ?: 1
        return 0.18f+(done_size/2+reset_size/2)*1.3f*unit/sceneContext!!.H
    }
    override fun onAttach(sceneContext: ISceneContext) {
        this.sceneContext = sceneContext

        wrong_img = sceneContext.get_drawable(R.drawable.wrong)
        correct_img = sceneContext.get_drawable(R.drawable.correct)

        val correct_popup = ImagePopup(sceneContext, 1.0f, correct_img!!,
            PointF(0.85f, 0.5f),
            sceneContext.get_drawable(R.drawable.done_0),
            sceneContext.get_drawable(R.drawable.done_1))
            {
                done_popup = null
                new_uloha()
            }
        val wrong_popup = ImagePopup(sceneContext, 1.0f, wrong_img!!,
            PointF(0.85f, 0.5f),
            sceneContext.get_drawable(R.drawable.reset_0),
            sceneContext.get_drawable(R.drawable.reset_1))
            {
                done_popup = null
                graf0?.reset_stav_ulohy()
            }

        graf0 = Graf(sceneContext, PointF(0.1f, 0.2f), PointF(.8f, .8f))
        graf0?.change_uloha(Uloha.generate_uroven1())
//        graf0.disabled = true

        done_btn = CircleButton(sceneContext, PointF(0.92f, 0.18f), done_size,
            sceneContext.get_drawable(R.drawable.done_0),
            sceneContext.get_drawable(R.drawable.done_1),
            {
                val correct = graf0?.uloha?.check_correct() ?: false
                done_popup = if (correct) correct_popup else wrong_popup
            }
        )
        reset_btn = CircleButton(sceneContext, PointF(0.92f, reset_button_y()),
            reset_size,
            sceneContext.get_drawable(R.drawable.reset_0),
            sceneContext.get_drawable(R.drawable.reset_1),
            {
                graf0?.reset_stav_ulohy()
        })

        zadavac = Zadavac(sceneContext, graf0!!.uloha!!.riesenie)
    }

    override fun onDetach() {
    }

    override fun onSizeChanged(w: Int, h: Int) {
        reset_btn?.pos?.y = reset_button_y()
        graf0?.onSizeChanged()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (done_popup != null) {
            done_popup!!.onTouchEvent(event)
            return true
        }

        graf0?.onTouchEvent(event)
        done_btn?.onTouchEvent(event)
        reset_btn?.onTouchEvent(event)
        return true
    }

    override fun update() {
        reset_btn?.pos?.y = reset_button_y()
        graf0?.update()
        zadavac?.update()
        done_popup?.update()
    }

    override fun handledraw(canvas: Canvas) {
        if (sceneContext == null) return
        canvas.drawColor(sceneContext!!.get_color(R.color.yellow3))
        graf0?.draw(canvas)

        if (done_popup == null) {
            done_btn?.draw(canvas)
            reset_btn?.draw(canvas)
            zadavac?.draw(canvas)

            canvas.drawText("Odhad. narocnost (0-1): ${String.format("%.2f", Uloha.get_difficulty_uroven1(graf0!!.uloha!!))}",
                (sceneContext!!.W * 0.05f),
                (sceneContext!!.H * 0.1f), Paint().apply {
                    textSize= 40f
                }
            )
        }

        else {
            done_popup?.draw(canvas)
        }
    }
}