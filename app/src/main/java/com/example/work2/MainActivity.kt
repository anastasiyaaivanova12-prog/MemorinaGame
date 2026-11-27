package com.example.work2


import android.annotation.SuppressLint
import android.app.ActionBar
import android.graphics.Color
import android.graphics.Typeface
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.AttributeSet
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.ui.text.LinkAnnotation
import androidx.core.view.marginStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainActivity : AppCompatActivity() {
    @SuppressLint("ResourceType")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setContentView(R.layout.activity_main)
        val layout = LinearLayout(applicationContext)
        layout.orientation = LinearLayout.VERTICAL
        layout.id = R.id.container
        layout.setBackgroundResource(R.drawable.table)

        val params = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT)
        params.weight = 1.toFloat() // единичный вес
        params.topMargin = 0
        params.bottomMargin = 0
        params.marginEnd = 5

        val cardViews = ArrayList<ImageView>()
        for (i in 1..2) {
            cardViews.add(
                ImageView(applicationContext).apply {
                    setImageResource(R.drawable.queen_card)
                    layoutParams = params
                    tag = "r_queen"
                    setOnClickListener(colorListener)
                })
            cardViews.add(
                ImageView(applicationContext).apply {
                    setImageResource(R.drawable.king_card)
                    layoutParams = params
                    tag = "r_king"
                    setOnClickListener(colorListener)
                })
            cardViews.add(
                ImageView(applicationContext).apply {
                    setImageResource(R.drawable.valet_card)
                    layoutParams = params
                    tag = "r_valet"
                    setOnClickListener(colorListener)
                })
            cardViews.add(
                ImageView(applicationContext).apply {
                    setImageResource(R.drawable.t_card)
                    layoutParams = params
                    tag = "r_tus"
                    setOnClickListener(colorListener)
                })
            cardViews.add(
                ImageView(applicationContext).apply {
                    setImageResource(R.drawable.queenb_card)
                    layoutParams = params
                    tag = "b_queen"
                    setOnClickListener(colorListener)
                })
            cardViews.add(
                ImageView(applicationContext).apply {
                    setImageResource(R.drawable.kingb_card)
                    layoutParams = params
                    tag = "b_king"
                    setOnClickListener(colorListener)
                })
            cardViews.add(
                ImageView(applicationContext).apply {
                    setImageResource(R.drawable.valetb_card)
                    layoutParams = params
                    tag = "b_valet"
                    setOnClickListener(colorListener)
                })
            cardViews.add(
                ImageView(applicationContext).apply {
                    setImageResource(R.drawable.tb_card)
                    layoutParams = params
                    tag = "b_tus"
                    setOnClickListener(colorListener)
                })
        }
        val shuffleArray = cardViews.shuffled()
        val rows = Array(4, { LinearLayout(applicationContext)})

        var count = 0
        for (view in shuffleArray) {
            val row: Int = count / 4
            rows[row].addView(view)
            view.setImageResource(R.drawable.card)
            count ++
        }
        for (row in rows) {
            layout.addView(row)
        }
        setContentView(layout)
    }

    val listOpenCard = mutableListOf<ImageView>()
    var winCount = 0
    var isLocked = false
    suspend fun setBackgroundWithDelay(v: View) {
        if(isLocked) {
            return
        }
        val tag = v.tag
        when {
                tag == "r_valet" -> {
                    (v as ImageView).setImageResource(R.drawable.valet_card)
                }

                tag == "r_king" -> {
                    (v as ImageView).setImageResource(R.drawable.king_card)
                }

                tag == "r_queen" -> {
                    (v as ImageView).setImageResource(R.drawable.queen_card)
                }

                tag == "r_tus" -> {
                    (v as ImageView).setImageResource(R.drawable.t_card)
                }

                tag == "b_valet" -> {
                    (v as ImageView).setImageResource(R.drawable.valetb_card)
                }

                tag == "b_king" -> {
                    (v as ImageView).setImageResource(R.drawable.kingb_card)
                }

                tag == "b_queen" -> {
                    (v as ImageView).setImageResource(R.drawable.queenb_card)
                }

                tag == "b_tus" -> {
                    (v as ImageView).setImageResource(R.drawable.tb_card)
                }
            }
        listOpenCard.add(v as ImageView)
        if(listOpenCard.size == 2){
            isLocked = true
            delay(1000)
            checkOpenCard()
            isLocked = false
        }
    }
    suspend fun checkOpenCard() {
        val tag1 = listOpenCard[0].tag
        val tag2 = listOpenCard[1].tag
        if(tag1 == tag2){
            for(view in listOpenCard){
                view.isClickable = false
                view.visibility = View.INVISIBLE
            }
            winCount++
        } else {
            for(view in listOpenCard){
                view.setImageResource(R.drawable.card)
            }
        }
        listOpenCard.clear()
        if(winCount == 8) {
            winScreen()
        }
    }

    suspend fun winScreen() {
        val layout = findViewById<LinearLayout>(R.id.container)
        layout.removeAllViews()
        layout.setBackgroundColor(Color.parseColor("#1F6E37"))
        val a = TextView(applicationContext).apply{
            text = "Вы выиграли!"
            textSize = 32f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(16, 8, 16, 8)

        }
        val paramsTextView = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(16, 900, 16, 50)
            gravity = Gravity.CENTER_VERTICAL
        }
        a.layoutParams = paramsTextView
        layout.addView(a)

        val restartButton = Button(applicationContext).apply {
            text = "Начать заново"
            setOnClickListener {
                recreate()
            }
        }
        val paramsButton = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(16, 8, 16, 8)
            gravity = Gravity.CENTER_HORIZONTAL
        }
        restartButton.layoutParams = paramsButton
        layout.addView(restartButton)
    }

    // обработчик нажатия на кнопку
    val colorListener = View.OnClickListener() {
        // запуск функции в фоновом потоке
        GlobalScope.launch (Dispatchers.Main)
        { setBackgroundWithDelay(it) }
    }
}