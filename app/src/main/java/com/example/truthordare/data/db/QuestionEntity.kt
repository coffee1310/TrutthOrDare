package com.example.truthordare.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "type")
    val type: String, // "truth" или "dare"

    @ColumnInfo(name = "gender_target")
    val genderTarget: String, // "male", "female", "any"

    @ColumnInfo(name = "mode")
    val mode: String, // "pair", "group", "any"

    @ColumnInfo(name = "text")
    val text: String
)