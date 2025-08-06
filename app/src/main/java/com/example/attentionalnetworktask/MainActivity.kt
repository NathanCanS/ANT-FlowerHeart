package com.example.attentionalnetworktask

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var playButton: Button
    private lateinit var resultsButton: Button
    private lateinit var titleText: TextView
    private lateinit var instructionText: TextView
    private lateinit var subjectNumberEditText: EditText
    private lateinit var testNumberEditText: EditText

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
        subjectNumberEditText = findViewById(R.id.subjectNumberEditText)
        testNumberEditText = findViewById(R.id.testNumberEditText)
    }

    private fun setupClickListeners() {
        playButton.setOnClickListener {
            // Validate input fields before starting test
            val subjectNumber = subjectNumberEditText.text.toString().trim()
            val testNumber = testNumberEditText.text.toString().trim()

            if (subjectNumber.isEmpty()) {
                Toast.makeText(this, "Por favor ingrese el número de sujeto", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (testNumber.isEmpty()) {
                Toast.makeText(this, "Por favor ingrese el número de prueba", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, TaskActivity::class.java)
            intent.putExtra("SUBJECT_NUMBER", subjectNumber)
            intent.putExtra("TEST_NUMBER", testNumber)
            startActivity(intent)
        }

        resultsButton.setOnClickListener {
            val intent = Intent(this, ResultsActivity::class.java)
            startActivity(intent)
        }
    }
}
