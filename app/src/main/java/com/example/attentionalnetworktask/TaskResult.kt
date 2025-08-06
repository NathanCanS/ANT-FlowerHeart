package com.example.attentionalnetworktask

data class TaskResult(
    val slideNumber: Int,
    val responseTime: Long,
    val buttonPressed: String,
    val result: String,
    val correctPosition: String,
    val imageType: String = "heart" // "heart" or "flower"
)
