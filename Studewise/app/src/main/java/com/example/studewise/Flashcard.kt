package com.example.studewise


data class Flashcard(
    val id: Int = 0,
    val userId: Int = 0,
    val setId: String = "",
    val title: String = "",
    val term: String = "",
    val definition: String = "",
    val imageUrl: String? = null
)