package com.example.truthordare.data.db

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DatabaseInitializer(private val context: Context) {

    private val database: AppDatabase = AppDatabase.getInstance(context)
    private val dao = database.questionDao()

    fun initializeDatabase() {
        CoroutineScope(Dispatchers.IO).launch {
            val count = dao.getQuestionCount()
            if (count == 0) {
                insertDefaultQuestions()
            }
        }
    }

    private suspend fun insertDefaultQuestions() {
        val defaultQuestions = listOf(
            QuestionEntity(type = "truth", genderTarget = "male", mode = "pair", text = "Какая твоя самая большая мечта?"),
            QuestionEntity(type = "truth", genderTarget = "male", mode = "pair", text = "Что тебя больше всего смущает в себе?"),
            QuestionEntity(type = "truth", genderTarget = "male", mode = "pair", text = "Какой твой самый большой страх?"),

            QuestionEntity(type = "truth", genderTarget = "female", mode = "pair", text = "О чем ты больше всего сожалеешь в жизни?"),
            QuestionEntity(type = "truth", genderTarget = "female", mode = "pair", text = "Какая твоя самая смешная история из детства?"),
            QuestionEntity(type = "truth", genderTarget = "female", mode = "pair", text = "Что бы ты сделала, если бы стала невидимой на день?"),

            QuestionEntity(type = "truth", genderTarget = "any", mode = "pair", text = "Кого ты считаешь своим лучшим другом и почему?"),
            QuestionEntity(type = "truth", genderTarget = "any", mode = "pair", text = "Какое твое самое любимое воспоминание?"),

            QuestionEntity(type = "dare", genderTarget = "male", mode = "pair", text = "Сделай 10 отжиманий"),
            QuestionEntity(type = "dare", genderTarget = "male", mode = "pair", text = "Изобрази животное по выбору других игроков"),
            QuestionEntity(type = "dare", genderTarget = "male", mode = "pair", text = "Позвони другу и спой ему песню"),

            QuestionEntity(type = "dare", genderTarget = "female", mode = "pair", text = "Спой куплет из любимой песни"),
            QuestionEntity(type = "dare", genderTarget = "female", mode = "pair", text = "Станцуй под музыку 1 минуту"),
            QuestionEntity(type = "dare", genderTarget = "female", mode = "pair", text = "Сделай 5 приседаний"),

            QuestionEntity(type = "dare", genderTarget = "any", mode = "pair", text = "Расскажи смешной анекдот"),
            QuestionEntity(type = "dare", genderTarget = "any", mode = "pair", text = "Изобрази знаменитость, чтобы все отгадали"),

            QuestionEntity(type = "truth", genderTarget = "any", mode = "group", text = "Кто в этой комнате тебе нравится больше всего?"),
            QuestionEntity(type = "truth", genderTarget = "any", mode = "group", text = "С кем из присутствующих ты бы хотел(а) отправиться в путешествие?"),
            QuestionEntity(type = "dare", genderTarget = "any", mode = "group", text = "Обойди комнату на корточках"),
            QuestionEntity(type = "dare", genderTarget = "any", mode = "group", text = "Попроси у соседа что-нибудь съесть и съешь это"),

            QuestionEntity(type = "truth", genderTarget = "any", mode = "any", text = "Какая твоя самая странная привычка?"),
            QuestionEntity(type = "truth", genderTarget = "any", mode = "any", text = "Если бы у тебя был миллион долларов, что бы ты сделал первым делом?"),
            QuestionEntity(type = "truth", genderTarget = "any", mode = "any", text = "Какая самая глупая вещь, которую ты когда-либо делал?"),
            QuestionEntity(type = "dare", genderTarget = "any", mode = "any", text = "Станцуй танец маленьких утят"),
            QuestionEntity(type = "dare", genderTarget = "any", mode = "any", text = "Произнеси скороговорку 3 раза быстро без ошибок"),
            QuestionEntity(type = "dare", genderTarget = "any", mode = "any", text = "Сделай селфи с самым глупым лицом")
        )

        dao.insertAll(defaultQuestions)
    }
}