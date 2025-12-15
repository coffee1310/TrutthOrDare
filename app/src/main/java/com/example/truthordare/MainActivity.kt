package com.example.truthordare

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.truthordare.data.db.DatabaseInitializer
import com.example.truthordare.R
import com.example.truthordare.domain.model.Player

class MainActivity : AppCompatActivity() {

    companion object {
        val players = mutableListOf<Player>()
        var gameMode = "pair"

        lateinit var questionRepository: com.example.truthordare.domain.QuestionRepository

        fun addGroupPlayer(name: String, gender: Player.Gender, preferences: List<Player.Gender>): Player {
            val player = Player(
                name = name,
                gender = gender,
                preferences = if (preferences.isEmpty()) {
                    listOf(Player.Gender.MALE, Player.Gender.FEMALE) // оба пола по умолчанию
                } else {
                    preferences
                }
            )
            players.add(player)
            return player
        }

        fun setPairPlayers(player1Name: String, player1Gender: Player.Gender,
                           player2Name: String, player2Gender: Player.Gender) {
            players.clear()
            players.add(Player(player1Name, player1Gender,
                listOf(Player.Gender.MALE, Player.Gender.FEMALE)))
            players.add(Player(player2Name, player2Gender,
                listOf(Player.Gender.MALE, Player.Gender.FEMALE)))
        }

        fun canAddMorePlayers(): Boolean {
            return when (gameMode) {
                "pair" -> players.size < 2
                "group" -> true
                else -> true
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeDatabase()
    }

    private fun initializeDatabase() {
        DatabaseInitializer(this).initializeDatabase()

        val database = com.example.truthordare.data.db.AppDatabase.getInstance(this)
        val questionDao = database.questionDao()
        questionRepository = com.example.truthordare.domain.QuestionRepository(questionDao)
    }
}