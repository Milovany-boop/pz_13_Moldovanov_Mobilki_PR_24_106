package com.example.drivergame

import android.os.Bundle
import android.os.Handler
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.ToggleButton
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var car1: ImageView
    private lateinit var car2: ImageView
    private lateinit var startButton: Button
    private lateinit var player1Button: Button
    private lateinit var player2Button: Button
    private lateinit var resultLabel: TextView
    private lateinit var car1Progress: TextView
    private lateinit var car2Progress: TextView
    private lateinit var modeSwitch: ToggleButton
    private lateinit var finishLine: ImageView

    private var car1Position = 0
    private var car2Position = 0
    private var gameStarted = false
    private val FINISH_LINE = 1000
    private val handler = Handler()
    private var aiRunnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeViews()
        setupListeners()
    }

    private fun initializeViews() {
        car1 = findViewById(R.id.car1)
        car2 = findViewById(R.id.car2)
        startButton = findViewById(R.id.startButton)
        player1Button = findViewById(R.id.player1Button)
        player2Button = findViewById(R.id.player2Button)
        resultLabel = findViewById(R.id.resultLabel)
        car1Progress = findViewById(R.id.car1Progress)
        car2Progress = findViewById(R.id.car2Progress)
        modeSwitch = findViewById(R.id.modeSwitch)
        finishLine = findViewById(R.id.finishLine)
    }

    private fun setupListeners() {
        startButton.setOnClickListener {
            startGame()
        }

        player1Button.setOnClickListener {
            if (gameStarted) {
                moveCar1()
            }
        }

        player2Button.setOnClickListener {
            if (gameStarted) {
                moveCar2()
            }
        }

        modeSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                // Режим одного игрока
                updateStartButtonText(" (1 PLAYER)")
                player2Button.visibility = View.GONE
            } else {
                // Режим двух игроков
                updateStartButtonText(" (2 PLAYERS)")
                player2Button.visibility = View.VISIBLE
            }
            resetGame()
        }
    }

    private fun updateStartButtonText(suffix: String) {
        startButton.text = "${getString(R.string.start_button)}$suffix"
    }

    private fun startGame() {
        if (!gameStarted) {
            gameStarted = true
            car1Position = 0
            car2Position = 0

            resultLabel.visibility = View.GONE
            player1Button.visibility = View.VISIBLE

            if (!modeSwitch.isChecked) {
                player2Button.visibility = View.VISIBLE
            } else {
                // Запуск AI для компьютера (зеленая машина)
                startAI()
            }

            updateCarPositions()
            startButton.isEnabled = false
        }
    }

    private fun moveCar1() {
        if (gameStarted) {
            car1Position += 10 + (0..20).random()
            updateCarPositions()
            checkWinner()
        }
    }

    private fun moveCar2() {
        if (gameStarted) {
            car2Position += 10 + (0..20).random()
            updateCarPositions()
            checkWinner()
        }
    }

    private fun startAI() {
        aiRunnable = object : Runnable {
            override fun run() {
                if (gameStarted) {
                    car2Position += 8 // Постоянная скорость AI
                    updateCarPositions()
                    checkWinner()

                    if (gameStarted) {
                        handler.postDelayed(this, 200)
                    }
                }
            }
        }
        handler.postDelayed(aiRunnable!!, 200)
    }

    private fun updateCarPositions() {
        // Получаем ширину дорожки
        val trackWidth = findViewById<View>(R.id.track1).width - car1.width - 40

        // Обновляем позиции машин
        car1.translationX = (car1Position.toFloat() / FINISH_LINE) * trackWidth
        car2.translationX = (car2Position.toFloat() / FINISH_LINE) * trackWidth

        // Обновляем прогресс
        val progress1 = (car1Position * 100 / FINISH_LINE).coerceAtMost(100)
        val progress2 = (car2Position * 100 / FINISH_LINE).coerceAtMost(100)

        car1Progress.text = getString(R.string.progress_percent, progress1)
        car2Progress.text = getString(R.string.progress_percent, progress2)
    }

    private fun checkWinner() {
        if (car1Position >= FINISH_LINE || car2Position >= FINISH_LINE) {
            gameStarted = false
            startButton.isEnabled = true

            val winner = when {
                car1Position >= FINISH_LINE && car2Position >= FINISH_LINE ->
                    getString(R.string.draw)
                car1Position >= FINISH_LINE ->
                    getString(R.string.player1_wins)
                else -> if (modeSwitch.isChecked)
                    getString(R.string.computer_wins)
                else
                    getString(R.string.player2_wins)
            }

            resultLabel.text = winner
            resultLabel.visibility = View.VISIBLE

            player1Button.visibility = View.GONE
            player2Button.visibility = View.GONE

            // Останавливаем AI
            aiRunnable?.let { handler.removeCallbacks(it) }
        }
    }

    private fun resetGame() {
        gameStarted = false
        car1Position = 0
        car2Position = 0

        updateCarPositions()

        resultLabel.visibility = View.GONE
        player1Button.visibility = View.GONE
        player2Button.visibility = View.GONE
        startButton.isEnabled = true
        startButton.text = getString(R.string.start_button)

        // Останавливаем AI
        aiRunnable?.let { handler.removeCallbacks(it) }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Очищаем handler при уничтожении активности
        handler.removeCallbacksAndMessages(null)
    }
}