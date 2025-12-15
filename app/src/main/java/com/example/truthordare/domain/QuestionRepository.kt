package com.example.truthordare.domain

import com.example.truthordare.data.db.QuestionDao
import com.example.truthordare.data.db.QuestionEntity
import com.example.truthordare.domain.model.Player
import kotlinx.coroutines.flow.Flow

class QuestionRepository(private val questionDao: QuestionDao) {

    suspend fun getRandomTruth(player: Player, mode: String): String {
        val gender = when (player.gender) {
            Player.Gender.MALE -> "male"
            Player.Gender.FEMALE -> "female"
        }

        val question = questionDao.getRandomQuestion("truth", gender, mode)
        return question?.text ?: getDefaultTruthQuestion()
    }

    suspend fun getRandomDare(player: Player, mode: String): String {
        val gender = when (player.gender) {
            Player.Gender.MALE -> "male"
            Player.Gender.FEMALE -> "female"
        }

        val question = questionDao.getRandomQuestion("dare", gender, mode)
        return question?.text ?: getDefaultDareQuestion()
    }

    private fun getDefaultTruthQuestion(): String {
        return "Расскажи о самом интересном событии в твоей жизни"
    }

    private fun getDefaultDareQuestion(): String {
        return "Сделай смешное лицо и сфотографируй себя"
    }

    suspend fun getAllQuestions(): List<QuestionEntity> {
        return questionDao.getAllQuestions()
    }

    suspend fun getQuestionCount(): Int {
        return questionDao.getQuestionCount()
    }
}