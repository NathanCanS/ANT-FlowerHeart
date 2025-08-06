package com.example.attentionalnetworktask

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class TaskActivity : AppCompatActivity() {

    private lateinit var fixationCross: ImageView
    private lateinit var leftColumn: LinearLayout
    private lateinit var rightColumn: LinearLayout
    private lateinit var leftHeart: ImageView
    private lateinit var rightHeart: ImageView
    private lateinit var leftButton: Button
    private lateinit var rightButton: Button
    private lateinit var buttonContainer: LinearLayout

    private val handler = Handler(Looper.getMainLooper())
    private var taskStartTime: Long = 0
    private var heartPosition: String = ""
    private var slideNumber = 0
    private var currentTrial = 0
    private var currentScreen = "fixation"

    private val sessionData = mutableListOf<TaskResult>()
    private val heartPositions = listOf("right", "left", "left", "right") // Predefined sequence
    private val totalTrials = 4

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task)

        initViews()
        startTestSequence()
    }

    private fun initViews() {
        fixationCross = findViewById(R.id.fixationCross)
        leftColumn = findViewById(R.id.leftColumn)
        rightColumn = findViewById(R.id.rightColumn)
        leftHeart = findViewById(R.id.leftHeart)
        rightHeart = findViewById(R.id.rightHeart)
        leftButton = findViewById(R.id.leftButton)
        rightButton = findViewById(R.id.rightButton)
        buttonContainer = findViewById(R.id.buttonContainer)

        setupButtonListeners()
    }

    private fun setupButtonListeners() {
        leftButton.setOnClickListener { handleButtonPress("left") }
        rightButton.setOnClickListener { handleButtonPress("right") }
    }

    private fun startTestSequence() {
        // Clear any existing handlers
        handler.removeCallbacksAndMessages(null)

        // Initialize trial counter
        currentTrial = 0
        slideNumber = 0

        // Start first trial
        startNextTrial()
    }

    private fun startNextTrial() {
        if (currentTrial >= totalTrials) {
            // All trials completed, show final blank screen and return to menu
            showFinalBlankScreen()
            return
        }

        // Increment counters
        currentTrial++
        slideNumber = currentTrial

        // Set heart position for this trial
        heartPosition = heartPositions[currentTrial - 1]

        // Screen 1: Fixation cross for 300ms
        showFixationScreen()

        handler.postDelayed({
            showTaskScreen()
        }, 300)
    }

    private fun showFixationScreen() {
        currentScreen = "fixation"

        // Show only fixation cross
        fixationCross.visibility = View.VISIBLE

        // Hide all other elements
        leftColumn.visibility = View.GONE
        rightColumn.visibility = View.GONE
        buttonContainer.visibility = View.GONE
        leftHeart.visibility = View.GONE
        rightHeart.visibility = View.GONE
    }

    private fun showTaskScreen() {
        currentScreen = "task"
        taskStartTime = System.currentTimeMillis()

        // Keep fixation cross visible during task
        fixationCross.visibility = View.VISIBLE

        // Show columns and buttons
        leftColumn.visibility = View.VISIBLE
        rightColumn.visibility = View.VISIBLE
        buttonContainer.visibility = View.VISIBLE

        // Reset buttons
        resetButtons()

        // Use predefined heart position for this trial
        showHeart()

        // Hide heart after 1200ms
        handler.postDelayed({
            if (currentScreen == "task") {  // Only hide if still in task screen
                hideHeart()
            }
        }, 1200)

        // Auto-advance after 4000ms
        handler.postDelayed({
            if (currentScreen == "task") {  // Only timeout if still in task screen
                handleTimeout()
            }
        }, 4000)
    }

    private fun showHeart() {
        // Show heart in the correct column
        if (heartPosition == "left") {
            leftHeart.visibility = View.VISIBLE
            rightHeart.visibility = View.GONE
        } else {
            leftHeart.visibility = View.GONE
            rightHeart.visibility = View.VISIBLE
        }
    }

    private fun hideHeart() {
        leftHeart.visibility = View.GONE
        rightHeart.visibility = View.GONE
    }

    private fun handleButtonPress(buttonSide: String) {
        if (currentScreen != "task") return

        // Clear all pending handlers to prevent conflicts
        handler.removeCallbacksAndMessages(null)

        val responseTime = System.currentTimeMillis() - taskStartTime
        val isCorrect = buttonSide == heartPosition

        // Update button appearance
        updateButtonAppearance(buttonSide, isCorrect)

        // Save result
        val result = TaskResult(
            slideNumber = slideNumber,
            responseTime = responseTime,
            buttonPressed = buttonSide,
            result = if (isCorrect) "Checkmark" else "Cross",
            correctPosition = heartPosition
        )
        sessionData.add(result)

        // Brief delay to show result, then proceed to next trial or end
        handler.postDelayed({
            showBlankScreen()
        }, 500)
    }

    private fun handleTimeout() {
        if (currentScreen != "task") return

        val result = TaskResult(
            slideNumber = slideNumber,
            responseTime = 4000,
            buttonPressed = "timeout",
            result = "Timeout",
            correctPosition = heartPosition
        )
        sessionData.add(result)

        showBlankScreen()
    }

    private fun updateButtonAppearance(pressedButton: String, isCorrect: Boolean) {
        if (pressedButton == "left") {
            if (isCorrect) {
                leftButton.text = "✓"
                leftButton.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark))
            } else {
                leftButton.text = "✗"
                leftButton.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark))
            }
        } else {
            if (isCorrect) {
                rightButton.text = "✓"
                rightButton.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark))
            } else {
                rightButton.text = "✗"
                rightButton.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark))
            }
        }
    }

    private fun resetButtons() {
        leftButton.text = ""
        rightButton.text = ""
        leftButton.setTextColor(ContextCompat.getColor(this, android.R.color.black))
        rightButton.setTextColor(ContextCompat.getColor(this, android.R.color.black))
    }

    private fun showBlankScreen() {
        currentScreen = "blank"

        // Hide all elements
        fixationCross.visibility = View.GONE
        leftColumn.visibility = View.GONE
        rightColumn.visibility = View.GONE
        leftHeart.visibility = View.GONE
        rightHeart.visibility = View.GONE
        buttonContainer.visibility = View.GONE

        // Show blank screen for 500ms then proceed to next trial or finish
        handler.postDelayed({
            startNextTrial()
        }, 500)
    }

    private fun showFinalBlankScreen() {
        currentScreen = "blank"

        // Hide all elements
        fixationCross.visibility = View.GONE
        leftColumn.visibility = View.GONE
        rightColumn.visibility = View.GONE
        leftHeart.visibility = View.GONE
        rightHeart.visibility = View.GONE
        buttonContainer.visibility = View.GONE

        // Show final blank screen for 500ms then return to main menu
        handler.postDelayed({
            returnToMainMenu()
        }, 500)
    }

    private fun returnToMainMenu() {
        // Save results to shared preferences or database here if needed
        TaskDataManager.saveResults(this, sessionData)

        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}