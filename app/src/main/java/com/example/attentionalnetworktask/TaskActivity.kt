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
    private lateinit var pauseButton: Button
    private lateinit var stopButton: Button

    private val handler = Handler(Looper.getMainLooper())
    private var taskStartTime: Long = 0
    private var imageDisappearTime: Long = 0
    private var imagePosition: String = ""
    private var currentImageType: String = "" // "heart" or "flower"
    private var slideNumber = 0
    private var currentTrial = 0
    private var currentScreen = "fixation"
    private var currentBlock = ""
    private var subjectNumber = ""
    private var testNumber = ""
    private var isPaused = false
    private var pauseStartTime: Long = 0
    private var totalPausedTime: Long = 0
    private var imageShowTime: Long = 0  // When image was shown
    private var isImageVisible = false   // Track if image should be visible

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
        Pair("right", "heart"),  // Trial 36
        Pair("right", "flower"), // Trial 37
        Pair("right", "flower"), // Trial 38
        Pair("left", "flower"),  // Trial 39
        Pair("right", "flower"), // Trial 40
        Pair("left", "flower"),  // Trial 41
        Pair("right", "flower"), // Trial 42
        Pair("right", "flower"), // Trial 43
        Pair("left", "flower"),  // Trial 44
        Pair("left", "flower"),  // Trial 45
        Pair("left", "flower"),  // Trial 46
        Pair("right", "flower"), // Trial 47
        Pair("right", "flower"), // Trial 48
        Pair("right", "flower"), // Trial 49
        Pair("right", "flower"), // Trial 50
        Pair("left", "flower"),  // Trial 51
        Pair("right", "flower"), // Trial 52
        Pair("left", "flower"),  // Trial 53
        Pair("left", "flower"),  // Trial 54
        Pair("right", "flower"), // Trial 55
        Pair("right", "flower"), // Trial 56
        Pair("right", "flower"), // Trial 57
        Pair("left", "flower"),  // Trial 58
        Pair("right", "flower"), // Trial 59
        Pair("left", "flower"),  // Trial 60
        Pair("left", "flower"),  // Trial 61
        Pair("left", "flower"),  // Trial 62
        Pair("right", "flower"), // Trial 63
        Pair("right", "flower"), // Trial 64
        Pair("left", "flower"),  // Trial 65
        Pair("left", "flower"),  // Trial 66
        Pair("left", "flower"),  // Trial 67
        Pair("right", "flower"), // Trial 68
        Pair("right", "flower"), // Trial 69
        Pair("left", "flower"),  // Trial 70
        Pair("left", "flower"),  // Trial 71
        Pair("left", "flower"),  // Trial 72
        Pair("left", "heart"),   // Trial 73
        Pair("left", "flower"),  // Trial 74
        Pair("left", "heart"),   // Trial 75
        Pair("right", "heart"),  // Trial 76
        Pair("left", "heart"),   // Trial 77
        Pair("right", "heart"),  // Trial 78
        Pair("right", "heart"),  // Trial 79
        Pair("right", "flower"), // Trial 80
        Pair("right", "heart"),  // Trial 81
        Pair("right", "heart"),  // Trial 82
        Pair("right", "heart"),  // Trial 83
        Pair("left", "heart"),   // Trial 84
        Pair("left", "heart"),   // Trial 85
        Pair("right", "flower"), // Trial 86
        Pair("right", "heart"),  // Trial 87
        Pair("left", "heart"),   // Trial 88
        Pair("left", "heart"),   // Trial 89
        Pair("left", "flower"),  // Trial 90
        Pair("left", "heart"),   // Trial 91
        Pair("right", "heart"),  // Trial 92
        Pair("left", "heart"),   // Trial 93
        Pair("left", "heart"),   // Trial 94
        Pair("right", "heart"),  // Trial 95
        Pair("left", "heart"),   // Trial 96
        Pair("left", "heart"),   // Trial 97
        Pair("left", "heart"),   // Trial 98
        Pair("left", "heart"),   // Trial 99
        Pair("right", "heart"),  // Trial 100
        Pair("left", "heart"),   // Trial 101
        Pair("right", "flower"), // Trial 102
        Pair("right", "heart"),  // Trial 103
        Pair("left", "heart"),   // Trial 104
        Pair("right", "flower"), // Trial 105
        Pair("right", "heart"),  // Trial 106
        Pair("right", "heart"),  // Trial 107
        Pair("left", "flower"),  // Trial 108
        Pair("left", "heart"),   // Trial 109
        Pair("right", "heart"),  // Trial 110
        Pair("right", "flower"), // Trial 111
        Pair("left", "heart"),   // Trial 112
        Pair("right", "heart"),  // Trial 113
        Pair("left", "heart"),   // Trial 114
        Pair("left", "flower"),  // Trial 115
        Pair("right", "heart"),  // Trial 116
        Pair("right", "heart"),  // Trial 117
        Pair("right", "heart"),  // Trial 118
        Pair("right", "heart"),  // Trial 119
        Pair("left", "heart"),   // Trial 120
        Pair("right", "heart"),  // Trial 121
        Pair("left", "heart"),   // Trial 122
        Pair("left", "flower"),  // Trial 123
        Pair("left", "heart"),   // Trial 124
        Pair("left", "heart"),   // Trial 125
        Pair("right", "heart"),  // Trial 126
        Pair("left", "heart"),   // Trial 127
        Pair("right", "heart"),  // Trial 128
        Pair("right", "flower"), // Trial 129
        Pair("right", "heart"),  // Trial 130
        Pair("left", "flower"),  // Trial 131
        Pair("right", "heart")   // Trial 132
    )
    private val totalTrials = 132
    private val blockTransitions = mapOf(12 to "Bloque 1", 36 to "Bloque 2", 72 to "Bloque 3", 132 to "Gracias por su participación")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task)

        // Get subject and test numbers from intent
        subjectNumber = intent.getStringExtra("SUBJECT_NUMBER") ?: "000"
        testNumber = intent.getStringExtra("TEST_NUMBER") ?: "0"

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
        pauseButton = findViewById(R.id.pauseButton)
        stopButton = findViewById(R.id.stopButton)

        // Force button colors programmatically
        leftButton.backgroundTintList = null
        rightButton.backgroundTintList = null
        leftButton.setBackgroundResource(R.drawable.gray_button)
        rightButton.setBackgroundResource(R.drawable.gray_button)

        setupButtonListeners()
        setupControlButtons()
    }

    private fun setupButtonListeners() {
        leftButton.setOnClickListener { handleButtonPress("left") }
        rightButton.setOnClickListener { handleButtonPress("right") }
    }

    private fun setupControlButtons() {
        // Show control buttons during tasks
        pauseButton.visibility = View.VISIBLE
        stopButton.visibility = View.VISIBLE

        // Force white background colors programmatically
        pauseButton.backgroundTintList = null
        stopButton.backgroundTintList = null
        pauseButton.setBackgroundResource(R.drawable.hidden_button)
        stopButton.setBackgroundResource(R.drawable.hidden_button)

        pauseButton.setOnClickListener {
            togglePause()
        }

        stopButton.setOnClickListener {
            stopTest()
        }
    }

    private fun togglePause() {
        if (isPaused) {
            // Resume
            isPaused = false
            totalPausedTime += System.currentTimeMillis() - pauseStartTime
            pauseButton.text = "Pausa"

            // Continue with current screen logic
            continueCurrentScreen()
        } else {
            // Pause
            isPaused = true
            pauseStartTime = System.currentTimeMillis()
            pauseButton.text = "Continuar"

            // Remove all pending callbacks
            handler.removeCallbacksAndMessages(null)
        }
    }

    private fun continueCurrentScreen() {
        when (currentScreen) {
            "fixation" -> {
                // Continue fixation screen - small delay to continue
                handler.postDelayed({
                    if (!isPaused) showTaskScreen()
                }, 50)
            }
            "task" -> {
                // Continue task screen - calculate remaining times accounting for pauses
                val currentTime = System.currentTimeMillis()
                val elapsedSinceTaskStart = currentTime - taskStartTime - totalPausedTime
                val elapsedSinceImageShow = currentTime - imageShowTime - totalPausedTime

                // Handle image visibility
                val remainingImageTime = 1200 - elapsedSinceImageShow
                if (remainingImageTime > 0 && isImageVisible && imageDisappearTime == 0L) {
                    // Image should still be visible - make sure it's shown
                    showImage()

                    // Schedule image disappearance
                    handler.postDelayed({
                        if (currentScreen == "task" && !isPaused) {
                            imageDisappearTime = System.currentTimeMillis()
                            isImageVisible = false
                            hideImage()
                        }
                    }, remainingImageTime)
                } else if (remainingImageTime <= 0 && isImageVisible) {
                    // Image time has passed - hide it immediately
                    if (imageDisappearTime == 0L) {
                        imageDisappearTime = System.currentTimeMillis()
                    }
                    isImageVisible = false
                    hideImage()
                }

                // Handle total trial timeout
                val remainingTotalTime = 4000 - elapsedSinceTaskStart
                if (remainingTotalTime > 0) {
                    handler.postDelayed({
                        if (currentScreen == "task" && !isPaused) {
                            handleTimeout()
                        }
                    }, remainingTotalTime)
                } else {
                    // Time has already passed - timeout immediately
                    handleTimeout()
                }
            }
            "block_transition" -> {
                // Continue block transition
                handler.postDelayed({
                    if (!isPaused) {
                        blockText.visibility = View.GONE
                        if (currentTrial >= totalTrials) {
                            showFinalBlankScreen()
                        } else {
                            startNextTrial()
                        }
                    }
                }, 100)
            }
            "blank" -> {
                // Continue blank screen
                handler.postDelayed({
                    if (!isPaused) {
                        if (blockTransitions.containsKey(currentTrial)) {
                            showBlockTransition()
                        } else {
                            startNextTrial()
                        }
                    }
                }, 100)
            }
        }
    }

    private fun stopTest() {
        // Stop all handlers
        handler.removeCallbacksAndMessages(null)

        // Hide control buttons
        pauseButton.visibility = View.GONE
        stopButton.visibility = View.GONE

        // Go directly to results with current data
        TaskDataManager.saveResults(this, sessionData, subjectNumber, testNumber)
        val intent = Intent(this, ResultsActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        finish()
    }

    private fun startTestSequence() {
        // Clear any existing handlers
        handler.removeCallbacksAndMessages(null)

        // Initialize trial counter
        currentTrial = 0
        slideNumber = 0

        // Show "Bloque de prueba" screen first
        showBlockTransition()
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

        // Determine current block in Spanish
        currentBlock = when {
            currentTrial <= 12 -> "Bloque de Prueba"
            currentTrial <= 36 -> "Bloque 1"
            currentTrial <= 72 -> "Bloque 2"
            else -> "Bloque 3"
        }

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

        // Reset pause variables and image state for new trial
        totalPausedTime = 0
        isImageVisible = false
        imageDisappearTime = 0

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
        imageShowTime = taskStartTime
        imageDisappearTime = 0 // Reset for new trial
        isImageVisible = true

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

        // Hide image after 1200ms and record the time
        handler.postDelayed({
            if (currentScreen == "task" && !isPaused) {
                imageDisappearTime = System.currentTimeMillis()
                isImageVisible = false
                hideImage()
            }
        }, 1200)

        // Auto-advance after 4000ms
        handler.postDelayed({
            if (currentScreen == "task" && !isPaused) {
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
        if (currentScreen != "task" || isPaused) return

        // Clear all pending handlers to prevent conflicts
        handler.removeCallbacksAndMessages(null)

        // Calculate response time from image disappearance, accounting for pauses
        val responseTime = if (imageDisappearTime > 0) {
            System.currentTimeMillis() - imageDisappearTime - totalPausedTime
        } else {
            // If button pressed before image disappeared, calculate from task start
            System.currentTimeMillis() - taskStartTime - totalPausedTime
        }

        // Determine condition and correct response in Spanish
        val condition = if (currentImageType == "heart") "congruente" else "incongruente"
        val imageTypeSpanish = if (currentImageType == "heart") "corazón" else "flor"
        val stimuliLocationSpanish = if (imagePosition == "left") "izquierda" else "derecha"
        val buttonPressedSpanish = if (buttonSide == "left") "izquierda" else "derecha"

        val correctPosition = if (currentImageType == "heart") {
            // For hearts: correct button is same side as image
            imagePosition
        } else {
            // For flowers: correct button is opposite side of image
            if (imagePosition == "left") "right" else "left"
        }
        val correctPositionSpanish = if (correctPosition == "left") "izquierda" else "derecha"

        val isCorrect = buttonSide == correctPosition

        // Update button appearance
        updateButtonAppearance(buttonSide, isCorrect)

        // Save result
        val result = TaskResult(
            trialNumber = slideNumber,
            block = currentBlock,
            imageType = imageTypeSpanish,
            condition = condition,
            stimuliLocation = stimuliLocationSpanish,
            correctPosition = correctPositionSpanish,
            buttonPressed = buttonPressedSpanish,
            result = if (isCorrect) "Correcto" else "Incorrecto",
            responseTime = responseTime
        )
        sessionData.add(result)

        // Brief delay to show result, then proceed to next trial or end
        handler.postDelayed({
            showBlankScreen()
        }, 500)
    }

    private fun handleTimeout() {
        if (currentScreen != "task") return

        // Calculate response time from image disappearance for timeout
        val responseTime = if (imageDisappearTime > 0) {
            4000 - (imageDisappearTime - taskStartTime)
        } else {
            4000
        }

        // Determine condition and correct response in Spanish
        val condition = if (currentImageType == "heart") "congruente" else "incongruente"
        val imageTypeSpanish = if (currentImageType == "heart") "corazón" else "flor"
        val stimuliLocationSpanish = if (imagePosition == "left") "izquierda" else "derecha"

        val correctPosition = if (currentImageType == "heart") {
            imagePosition
        } else {
            if (imagePosition == "left") "right" else "left"
        }
        val correctPositionSpanish = if (correctPosition == "left") "izquierda" else "derecha"

        val result = TaskResult(
            trialNumber = slideNumber,
            block = currentBlock,
            imageType = imageTypeSpanish,
            condition = condition,
            stimuliLocation = stimuliLocationSpanish,
            correctPosition = correctPositionSpanish,
            buttonPressed = "NA",
            result = "Tiempo agotado",
            responseTime = responseTime
        )
        sessionData.add(result)

        showBlankScreen()
    }

    private fun updateButtonAppearance(pressedButton: String, isCorrect: Boolean) {
        if (pressedButton == "left") {
            if (isCorrect) {
                leftButton.text = "✓"
                leftButton.setTextColor(ContextCompat.getColor(this, android.R.color.black))
                // Set checkmark color to green
                leftButton.setTextColor(android.graphics.Color.parseColor("#82E495"))
            } else {
                leftButton.text = "✗"
                leftButton.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark))
            }
        } else {
            if (isCorrect) {
                rightButton.text = "✓"
                rightButton.setTextColor(ContextCompat.getColor(this, android.R.color.black))
                // Set checkmark color to green
                rightButton.setTextColor(android.graphics.Color.parseColor("#82E495"))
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

        // Force the gray background color
        leftButton.backgroundTintList = null
        rightButton.backgroundTintList = null
        leftButton.setBackgroundResource(R.drawable.gray_button)
        rightButton.setBackgroundResource(R.drawable.gray_button)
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
        val blockName = blockTransitions[currentTrial] ?: "Bloque de Prueba"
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
        // Save results to shared preferences
        TaskDataManager.saveResults(this, sessionData, subjectNumber, testNumber)

        // Go directly to results screen instead of main menu
        val intent = Intent(this, ResultsActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}