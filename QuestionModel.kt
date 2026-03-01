package com.svet.ochka

data class QuestionModel(
    val id: Int,
    val theme: String,
    val question: String,
    val keyPhrases: List<String>,
    val requiredCount: Int,
    val explanation: String
)
