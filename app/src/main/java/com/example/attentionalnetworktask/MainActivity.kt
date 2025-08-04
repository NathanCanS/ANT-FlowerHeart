// MainActivity.kt
package com.example.attentionalnetworktask

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var playButton: Button
    private lateinit var resultsButton: Button
    private lateinit var titleText: TextView
    private lateinit var instructionText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupClickListeners()
    }

    private fun initViews() {
        playButton = findViewById(R.id.playButton)
        resultsButton = findViewById(R.id.resultsButton)
        titleText = findViewById(R.id.titleText)
        instructionText = findViewById(R.id.instructionText)
    }

    private fun setupClickListeners() {
        playButton.setOnClickListener {
            val intent = Intent(this, TaskActivity::class.java)
            startActivity(intent)
        }

        resultsButton.setOnClickListener {
            val intent = Intent(this, ResultsActivity::class.java)
            startActivity(intent)
        }
    }
}