package com.example.psrwars

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class GameActivity : AppCompatActivity() {

    private lateinit var game: Game
    private lateinit var gridView: GridView
    private lateinit var spawnIndicator: TextView

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var gameLoop: Runnable

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)
        game = Game()

        gridView = findViewById(R.id.gridView)
        gridView.setGame(game)
        gridView.onColumnTappedListener = { column ->
            game.teams.find { it.name == "Red" }?.let {
                it.spawnIndex = column
                updateGame()
            }
        }

        spawnIndicator = findViewById(R.id.spawnIndicator)

        val rockButton = findViewById<Button>(R.id.rockButton)
        rockButton.setOnClickListener {
            game.teams.find { it.name == "Red" }?.spawnType = ChipType.ROCK
            updateGame()
        }

        val paperButton = findViewById<Button>(R.id.paperButton)
        paperButton.setOnClickListener {
            game.teams.find { it.name == "Red" }?.spawnType = ChipType.PAPER
            updateGame()
        }

        val scissorsButton = findViewById<Button>(R.id.scissorsButton)
        scissorsButton.setOnClickListener {
            game.teams.find { it.name == "Red" }?.spawnType = ChipType.SCISSORS
            updateGame()
        }

        val restartButton = findViewById<Button>(R.id.restartButton)
        restartButton.setOnClickListener {
            game.restart()
            updateGame()
        }

        gameLoop = Runnable {
            val chipsToRemove = game.turn()
            if (chipsToRemove.isNotEmpty()) {
                gridView.animateChipRemoval(chipsToRemove) {
                    game.removeChips(chipsToRemove)
                    updateGame()
                }
            } else {
                updateGame()
            }
            handler.postDelayed(gameLoop, 1000)
        }
    }

    override fun onResume() {
        super.onResume()
        handler.post(gameLoop)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(gameLoop)
    }

    private fun updateGame() {
        updateSpawnIndicator()
        gridView.invalidate()
    }

    private fun updateSpawnIndicator() {
        val redTeam = game.teams.find { it.name == "Red" } ?: return
        val cellWidth = gridView.width / 9f
        val indicatorX = (redTeam.spawnIndex * cellWidth) + (cellWidth / 2) - (spawnIndicator.width / 2)
        spawnIndicator.x = indicatorX
    }
}