package com.example.attentionalnetworktask

data class TaskResult(
    val trialNumber: Int,
    val block: String,
    val imageType: String, // "heart" or "flower"
    val condition: String, // "congruent" or "incongruent"
    val stimuliLocation: String, // "left" or "right"
    val correctPosition: String, // "left" or "right"
    val buttonPressed: String, // "left", "right", or "NA"
    val result: String, // "Checkmark", "Cross", or "Timeout"
    val responseTime: Long // Time from image disappearance to button press
)
