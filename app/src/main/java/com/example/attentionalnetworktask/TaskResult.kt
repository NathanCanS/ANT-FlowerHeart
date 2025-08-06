package com.example.attentionalnetworktask

data class TaskResult(
    val trialNumber: Int,
    val block: String,
    val imageType: String, // "corazón" or "flor"
    val condition: String, // "congruente" or "incongruente"
    val stimuliLocation: String, // "izquierda" or "derecha"
    val correctPosition: String, // "izquierda" or "derecha"
    val buttonPressed: String, // "izquierda", "derecha", or "NA"
    val result: String, // "Correcto", "Incorrecto", or "Tiempo agotado"
    val responseTime: Long // Time from image disappearance to button press
)
