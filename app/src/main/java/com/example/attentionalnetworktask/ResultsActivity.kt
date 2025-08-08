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
        backButton = findViewById(R.id.backButton)
    }

    private fun loadResults() {
        val results = TaskDataManager.getResults(this)

        if (results.isEmpty()) {
            resultsText.text =
                "No hay resultados disponibles aún.\nCompleta una sesión de prueba para ver los resultados aquí."
            exportButton.isEnabled = false
        } else {
            val resultSummary = buildString {
                appendLine("Resumen de Resultados:")
                appendLine("Total de ensayos: ${results.size}")
                appendLine()

                results.forEachIndexed { index, result ->
                    appendLine("Ensayo ${index + 1}:")
                    appendLine("  Tiempo de Respuesta: ${result.responseTime}ms")
                    appendLine("  Botón Presionado: ${result.buttonPressed}")
                    appendLine("  Resultado: ${result.result}")
                    appendLine("  Ubicación del Estímulo: ${result.stimuliLocation}")
                    appendLine()
                }
            }
            resultsText.text = resultSummary
            exportButton.isEnabled = true
        }
    }

    private fun setupClickListeners() {
        exportButton.setOnClickListener {
            exportAndShareCSV()
        }

        backButton.setOnClickListener {
            // Return to main menu and clear results from memory
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun exportAndShareCSV() {
        val results = TaskDataManager.getResults(this)
        if (results.isEmpty()) return

        try {
            val timestamp =
                SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault()).format(Date())
            val subjectNum = TaskDataManager.getSubjectNumber(this)
            val testNum = TaskDataManager.getTestNumber(this)
            val fileName = "Flores_Corazones_Sujeto_${subjectNum}_Prueba_${testNum}_$timestamp.csv"

            val file = File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)

            FileWriter(file).use { writer ->
                // Write header in Spanish with new columns at the beginning
                writer.append("Nombre del Aplicador,Número de Tablet,Escuela,Nombre del Participante,Grado,Grupo,Tarea #,Bloque,Tipo de Estímulo,Condición,Ubicación del Estímulo,Respuesta Correcta,Botón Presionado,Resultado,Tiempo de Respuesta\n")

                // Write data
                results.forEach { result ->
                    writer.append("${result.aplicador},${result.tablet},${result.escuela},${result.participante},${result.grado},${result.grupo},${result.trialNumber},${result.block},${result.imageType},${result.condition},${result.stimuliLocation},${result.correctPosition},${result.buttonPressed},${result.result},${result.responseTime}\n")
                }
            }

            // Share the file with multiple options including WhatsApp
            val uri = FileProvider.getUriForFile(this, "${packageName}.provider", file)
            val aplicador = TaskDataManager.getAplicador(this)
            val participante = TaskDataManager.getParticipante(this)

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Resultados FloresyCorazones - $participante")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Resultados de $participante aplicados por $aplicador - Sujeto $subjectNum, Prueba $testNum"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            // Create chooser with WhatsApp as preferred option
            val chooserIntent = Intent.createChooser(shareIntent, "Compartir resultados vía:")

            // Add WhatsApp as specific option if available
            val whatsappIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "Resultados FloresyCorazones - $participante")
                setPackage("com.whatsapp")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            // Check if WhatsApp is installed
            val packageManager = packageManager
            val whatsappInfo = try {
                packageManager.getPackageInfo("com.whatsapp", 0)
                whatsappIntent
            } catch (e: Exception) {
                null
            }

            // Start the appropriate intent
            if (whatsappInfo != null) {
                // Show options including WhatsApp
                startActivity(chooserIntent)
            } else {
                // WhatsApp not installed, show general sharing options
                startActivity(chooserIntent)
            }

        } catch (e: Exception) {
            Toast.makeText(this, "Error al exportar CSV: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}