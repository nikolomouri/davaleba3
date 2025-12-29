package com.example.davaleba3.data

data class DataModel(
    val id: String = "",
    val title: String = "",
    val tags: List<String> = emptyList(),
    val content: String = "",
)

