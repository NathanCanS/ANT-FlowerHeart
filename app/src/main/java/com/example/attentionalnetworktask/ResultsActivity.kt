package com.example.attentionalnetworktask

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

class ResultsActivity : AppCompatActivity() {

    private lateinit var resultsText: TextView
    private lateinit var exportButton: Button
    private lateinit var clearButton: Button
    private lateinit var backButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_results)

        initViews()
        loadResults()
        setupClickListeners()
    }

    private fun initViews() {
        resultsText = findViewById(R.id.resultsText)
        exportButton = findViewById(R.id.exportButton)
        clearButton = findViewById(R.id.clearButton)
        backButton = findViewById(R.id.backButton)
    }

    private fun loadResults() {
        val results = TaskDataManager.getResults(this)

        if (results.isEmpty()) {
            resultsText.text = "No results available yet.\nComplete a test session to see results here."
            exportButton.isEnabled = false
            clearButton.isEnabled = false
        } else {
            val resultSummary = buildString {
                appendLine("Results Summary:")
                appendLine("Total trials: ${results.size}")
                appendLine()

                results.forEachIndexed { index, result ->
                    appendLine("Trial ${index + 1}:")
                    appendLine("  Response Time: ${result.responseTime}ms")
                    appendLine("  Button Pressed: ${result.buttonPressed}")
                    appendLine("  Result: ${result.result}")
                    appendLine("  Heart Position: ${result.correctPosition}")
                    appendLine()
                }
            }
            resultsText.text = resultSummary
        }
    }

    private fun setupClickListeners() {
        exportButton.setOnClickListener {
            exportToCSV()
        }

        clearButton.setOnClickListener {
            TaskDataManager.clearResults(this)
            loadResults()
            Toast.makeText(this, "Results cleared", Toast.LENGTH_SHORT).show()
        }

        backButton.setOnClickListener {
            finish()
        }
    }

    private fun exportToCSV() {
        val results = TaskDataManager.getResults(this)
        if (results.isEmpty()) return

        try {
            val timestamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault()).format(Date())
            val fileName = "attention_task_$timestamp.csv"

            val file = File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)

            FileWriter(file).use { writer ->
                // Write header
                writer.append("Trial Number,Block,Image Type,Condition,Stimuli Location,Correct Position,Button Pressed,Result,Response Time\n")

                // Write data
                results.forEach { result ->
                    writer.append("${result.trialNumber},${result.block},${result.imageType},${result.condition},${result.stimuliLocation},${result.correctPosition},${result.buttonPressed},${result.result},${result.responseTime}\n")
                }
            }

            // Share the file
            val uri = FileProvider.getUriForFile(this, "${packageName}.provider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Attention Task Results")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(Intent.createChooser(intent, "Share CSV file"))

        } catch (e: Exception) {
            Toast.makeText(this, "Error exporting CSV: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}