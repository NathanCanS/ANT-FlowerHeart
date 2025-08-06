package com.example.attentionalnetworktask

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class TaskActivity : AppCompatActivity() {

    private lateinit var fixationCross: ImageView
    private lateinit var leftColumn: LinearLayout
    private lateinit var rightColumn: LinearLayout
    private lateinit var leftHeart: ImageView
    private lateinit var rightHeart: ImageView
    private lateinit var leftFlower: ImageView
    private lateinit var rightFlower: ImageView
    private lateinit var leftButton: Button
    private lateinit var rightButton: Button
    private lateinit var buttonContainer: LinearLayout
    private lateinit var blockText: TextView

    private val handler = Handler(Looper.getMainLooper())
    private var taskStartTime: Long = 0
    private var imagePosition: String = ""
    private var currentImageType: String = "" // "heart" or "flower"
    private var slideNumber = 0
    private var currentTrial = 0
    private var currentScreen = "fixation"

    private val sessionData = mutableListOf<TaskResult>()

    // Trial configurations: position and type
    private val trialConfigs = listOf(
        Pair("right", "heart"),  // Trial 1
        Pair("left", "heart"),   // Trial 2
        Pair("left", "heart"),   // Trial 3
        Pair("right", "heart"),  // Trial 4
        Pair("left", "flower"),  // Trial 5
        Pair("left", "flower"),  // Trial 6
        Pair("right", "flower"), // Trial 7
        Pair("right", "flower"), // Trial 8
        Pair("left", "heart"),   // Trial 9
        Pair("left", "flower"),  // Trial 10
        Pair("left", "heart"),   // Trial 11
        Pair("left", "flower"),  // Trial 12
        Pair("right", "heart"),  // Trial 13
        Pair("left", "heart"),   // Trial 14
        Pair("right", "heart"),  // Trial 15
        Pair("right", "heart"),  // Trial 16
        Pair("right", "heart"),  // Trial 17
        Pair("left", "heart"),   // Trial 18
        Pair("right", "heart"),  // Trial 19
        Pair("left", "heart"),   // Trial 20
        Pair("right", "heart"),  // Trial 21
        Pair("right", "heart"),  // Trial 22
        Pair("left", "heart"),   // Trial 23
        Pair("right", "heart"),  // Trial 24
        Pair("right", "heart"),  // Trial 25
        Pair("left", "heart"),   // Trial 26
        Pair("left", "heart"),   // Trial 27
        Pair("left", "heart"),   // Trial 28
        Pair("right", "heart"),  // Trial 29
        Pair("left", "heart"),   // Trial 30
        Pair("right", "heart"),  // Trial 31
        Pair("left", "heart"),   // Trial 32
        Pair("left", "heart"),   // Trial 33
        Pair("left", "heart"),   // Trial 34
        Pair("left", "heart"),   // Trial 35
        Pair("right", "heart")   // Trial 36
    )
    private val totalTrials = 36
    private val blockTransitions = mapOf(12 to "Block 1", 36 to "Block 2")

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
        leftFlower = findViewById(R.id.leftFlower)
        rightFlower = findViewById(R.id.rightFlower)
        leftButton = findViewById(R.id.leftButton)
        rightButton = findViewById(R.id.rightButton)
        buttonContainer = findViewById(R.id.buttonContainer)
        blockText = findViewById(R.id.blockText)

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

        // Set image position and type for this trial
        val (position, imageType) = trialConfigs[currentTrial - 1]
        imagePosition = position
        currentImageType = imageType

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
        leftFlower.visibility = View.GONE
        rightFlower.visibility = View.GONE
        blockText.visibility = View.GONE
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

        // Show the appropriate image (heart or flower)
        showImage()

        // Hide image after 1200ms
        handler.postDelayed({
            if (currentScreen == "task") {  // Only hide if still in task screen
                hideImage()
            }
        }, 1200)

        // Auto-advance after 4000ms
        handler.postDelayed({
            if (currentScreen == "task") {  // Only timeout if still in task screen
                handleTimeout()
            }
        }, 4000)
    }

    private fun showImage() {
        // Hide all images first
        hideImage()

        // Show the appropriate image in the correct column
        if (currentImageType == "heart") {
            if (imagePosition == "left") {
                leftHeart.visibility = View.VISIBLE
            } else {
                rightHeart.visibility = View.VISIBLE
            }
        } else { // flower
            if (imagePosition == "left") {
                leftFlower.visibility = View.VISIBLE
            } else {
                rightFlower.visibility = View.VISIBLE
            }
        }
    }

    private fun hideImage() {
        leftHeart.visibility = View.GONE
        rightHeart.visibility = View.GONE
        leftFlower.visibility = View.GONE
        rightFlower.visibility = View.GONE
    }

    private fun handleButtonPress(buttonSide: String) {
        if (currentScreen != "task") return

        // Clear all pending handlers to prevent conflicts
        handler.removeCallbacksAndMessages(null)

        val responseTime = System.currentTimeMillis() - taskStartTime

        // Determine if response is correct based on image type
        val isCorrect = if (currentImageType == "heart") {
            // For hearts: correct button is same side as image
            buttonSide == imagePosition
        } else {
            // For flowers: correct button is opposite side of image
            (buttonSide == "left" && imagePosition == "right") ||
                    (buttonSide == "right" && imagePosition == "left")
        }

        // Update button appearance
        updateButtonAppearance(buttonSide, isCorrect)

        // Save result
        val result = TaskResult(
            slideNumber = slideNumber,
            responseTime = responseTime,
            buttonPressed = buttonSide,
            result = if (isCorrect) "Checkmark" else "Cross",
            correctPosition = imagePosition,
            imageType = currentImageType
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
            correctPosition = imagePosition,
            imageType = currentImageType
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
        leftFlower.visibility = View.GONE
        rightFlower.visibility = View.GONE
        buttonContainer.visibility = View.GONE
        blockText.visibility = View.GONE

        // Show blank screen for 500ms then proceed to next trial or block transition
        handler.postDelayed({
            if (blockTransitions.containsKey(currentTrial)) {
                showBlockTransition()
            } else {
                startNextTrial()
            }
        }, 500)
    }

    private fun showBlockTransition() {
        currentScreen = "block_transition"

        // Hide all elements except block text
        fixationCross.visibility = View.GONE
        leftColumn.visibility = View.GONE
        rightColumn.visibility = View.GONE
        leftHeart.visibility = View.GONE
        rightHeart.visibility = View.GONE
        leftFlower.visibility = View.GONE
        rightFlower.visibility = View.GONE
        buttonContainer.visibility = View.GONE

        // Show appropriate block text
        val blockName = blockTransitions[currentTrial] ?: "Block"
        blockText.text = blockName
        blockText.visibility = View.VISIBLE

        // Show block transition for 2000ms then continue or finish
        handler.postDelayed({
            blockText.visibility = View.GONE
            if (currentTrial >= totalTrials) {
                showFinalBlankScreen()
            } else {
                startNextTrial()
            }
        }, 2000)
    }

    private fun showFinalBlankScreen() {
        currentScreen = "blank"

        // Hide all elements
        fixationCross.visibility = View.GONE
        leftColumn.visibility = View.GONE
        rightColumn.visibility = View.GONE
        leftHeart.visibility = View.GONE
        rightHeart.visibility = View.GONE
        leftFlower.visibility = View.GONE
        rightFlower.visibility = View.GONE
        buttonContainer.visibility = View.GONE
        blockText.visibility = View.GONE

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