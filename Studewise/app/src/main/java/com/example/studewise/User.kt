package com.example.studewise



data class User(
    val id: Int = 0,
    val email: String = "",
    val displayName: String = "",
    val language: String = "en",
    val points: Int = 0
)