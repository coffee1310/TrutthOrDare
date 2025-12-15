package com.example.truthordare.domain.model

data class Player(
    val name: String,
    val gender: Gender,
    val preferences: List<Gender>
) {
    enum class Gender {
        MALE, FEMALE
    }
}