package com.example.attentionalnetworktask

import android.content.Intent
import android.media.MediaPlayer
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

    private lateinit var continueContainer: LinearLayout
    private lateinit var continueText: TextView
    private lateinit var continueConfirmButton: Button
    private lateinit var stopTestButton: Button
    private lateinit var readyContainer: LinearLayout
    private lateinit var readyText: TextView
    private lateinit var continueButton: Button
    private lateinit var repeatButton: Button

    private val handler = Handler(Looper.getMainLooper())
    private var taskStartTime: Long = 0
    private var imageDisappearTime: Long = 0
    private var imagePosition: String = ""
    private var currentImageType: String = "" // "heart" or "flower"
    private var slideNumber = 0
    private var currentTrial = 0
    private var actualTrialNumber = 0 // Número real del ensayo (1-132)
    private var currentScreen = "fixation"
    private var currentBlock = ""
    private var aplicador = ""
    private var tablet = ""
    private var escuela = ""
    private var participante = ""
    private var grado = ""
    private var grupo = ""
    private var subjectNumber = ""
    private var testNumber = ""
    private var isPaused = false
    private var pauseStartTime: Long = 0
    private var totalPausedTime: Long = 0
    private var imageShowTime: Long = 0  // When image was shown
    private var isImageVisible = false   // Track if image should be visible
    private var currentPhase = 0 // Track which phase we're in (0-12)
    private var isRepeatingPractice = false // Track if we're repeating practice

    private var correctPlayer: MediaPlayer? = null
    private var incorrectPlayer: MediaPlayer? = null
    private var instructionsPlayer: MediaPlayer? = null
    private var instructions2Player: MediaPlayer? = null
    private var instructions3Player: MediaPlayer? = null
    private var ready3Player: MediaPlayer? = null

    private val sessionData = mutableListOf<TaskResult>()
    private val practiceSessionData = mutableListOf<TaskResult>() // Store practice data separately

    private var buttonsEnabled = false
    private var buttonResponseTime: Long = 0
    private var firstButtonPress = true

    // Trial configurations: position and type (unchanged)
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

    // Define the new flow structure
    private data class PhaseInfo(
        val blockText: String,
        val trialRange: IntRange,
        val blockName: String,
        val showReadyScreen: Boolean = false,
        val showContinueScreen: Boolean = false
    )

    private val phases = listOf(
        PhaseInfo("Bloque de Prueba 1", 1..4, "Bloque de Prueba 1", showReadyScreen = true),
        PhaseInfo("Bloque 1", 13..36, "Bloque 1"),
        PhaseInfo("Continuar", 0..0, "Continuar", showContinueScreen = true), // ← Fase de continuar
        PhaseInfo("Bloque de Prueba 2", 5..8, "Bloque de Prueba 2", showReadyScreen = true),
        PhaseInfo("Bloque 2", 37..72, "Bloque 2"),                        // Fase 4
        PhaseInfo("Continuar 2", 0..0, "Continuar 2", showContinueScreen = true), // ← Fase 5 NUEVA
        PhaseInfo("Bloque de Prueba 3", 9..12, "Bloque de Prueba 3", showReadyScreen = true), // Fase 6
        PhaseInfo("Bloque 3", 73..132, "Bloque 3")                        // Fase 7
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task)

        // Get all form data from intent
        aplicador = intent.getStringExtra("APLICADOR") ?: ""
        tablet = intent.getStringExtra("TABLET") ?: ""
        escuela = intent.getStringExtra("ESCUELA") ?: ""
        participante = intent.getStringExtra("PARTICIPANTE") ?: ""
        grado = intent.getStringExtra("GRADO") ?: ""
        grupo = intent.getStringExtra("GRUPO") ?: "GC"
        subjectNumber = intent.getStringExtra("SUBJECT_NUMBER") ?: "000"
        testNumber = intent.getStringExtra("TEST_NUMBER") ?: "0"

        // ← AÑADIR: Obtener la fase inicial
        val startingPhase = intent.getIntExtra("STARTING_PHASE", 0)

        initViews()
        startTestSequence(startingPhase) // ← MODIFICAR: Pasar la fase inicial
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

        // Initialize ready screen elements
        readyContainer = findViewById(R.id.readyContainer)
        readyText = findViewById(R.id.readyText)
        continueButton = findViewById(R.id.continueButton)
        repeatButton = findViewById(R.id.repeatButton)

        // ← AÑADIR: Initialize continue screen elements
        continueContainer = findViewById(R.id.continueContainer)
        continueText = findViewById(R.id.continueText)
        continueConfirmButton = findViewById(R.id.continueConfirmButton)
        stopTestButton = findViewById(R.id.stopTestButton)

        // Force button colors programmatically
        leftButton.backgroundTintList = null
        rightButton.backgroundTintList = null
        leftButton.setBackgroundResource(R.drawable.gray_button)
        rightButton.setBackgroundResource(R.drawable.gray_button)

        setupButtonListeners()
        setupControlButtons()
        setupReadyButtons()
        setupContinueButtons()
        setupAudioPlayers()
    }

    private fun setupAudioPlayers() {
        try {
            // Initialize audio players
            correctPlayer = MediaPlayer.create(this, R.raw.correcto)
            incorrectPlayer = MediaPlayer.create(this, R.raw.incorrecto)
            instructionsPlayer = MediaPlayer.create(this, R.raw.instrucciones_1)
            instructions2Player = MediaPlayer.create(this, R.raw.instrucciones_2)
            instructions3Player = MediaPlayer.create(this, R.raw.instrucciones_3)
            ready3Player = MediaPlayer.create(this, R.raw.ready_3)

            // Set volume (optional - adjust as needed)
            correctPlayer?.setVolume(0.8f, 0.8f)
            incorrectPlayer?.setVolume(0.8f, 0.8f)
            instructionsPlayer?.setVolume(0.9f, 0.9f)
            instructions2Player?.setVolume(0.9f, 0.9f)
            instructions3Player?.setVolume(0.9f, 0.9f)
            ready3Player?.setVolume(0.9f, 0.9f)
        } catch (e: Exception) {
            // Handle case where audio files don't exist or can't be loaded
            e.printStackTrace()
        }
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

    private fun setupReadyButtons() {
        continueButton.setOnClickListener {
            // Hide ready screen
            readyContainer.visibility = View.GONE

            // Clear practice data if we're continuing (not repeating)
            if (isRepeatingPractice) {
                // Add practice data to main session data only when continuing
                sessionData.addAll(practiceSessionData)
                practiceSessionData.clear()
                isRepeatingPractice = false
            }

            // Move to next phase
            currentPhase++
            if (currentPhase < phases.size) {
                showBlockTransition(phases[currentPhase].blockText)
            }
        }

        repeatButton.setOnClickListener {
            // Hide ready screen
            readyContainer.visibility = View.GONE

            // Clear practice data for new attempt
            practiceSessionData.clear()

            // Mark that we're repeating practice
            isRepeatingPractice = true

            // MODIFICAR ESTA LÓGICA para manejar todos los bloques de prueba
            when (currentPhase) {
                0 -> {
                    // Repetir Bloque de Prueba 1
                    currentPhase = 0
                    showBlockTransition(phases[currentPhase].blockText)
                }
                2 -> {
                    // Repetir Bloque de Prueba 2
                    currentPhase = 2
                    showBlockTransition(phases[currentPhase].blockText)
                }
                4 -> {
                    // Repetir Bloque de Prueba 3
                    currentPhase = 4
                    showBlockTransition(phases[currentPhase].blockText)
                }
                else -> {
                    // Fallback - repetir bloque actual
                    showBlockTransition(phases[currentPhase].blockText)
                }
            }
        }
    }

    private fun setupContinueButtons() {
        continueConfirmButton.setOnClickListener {
            // Hide continue screen
            continueContainer.visibility = View.GONE

            // Move to next phase (Bloque de Prueba 2)
            currentPhase++
            if (currentPhase < phases.size) {
                showBlockTransition(phases[currentPhase].blockText)
            }
        }

        stopTestButton.setOnClickListener {
            // Stop test and go to results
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

            // ← AÑADIR: Pausar audio de instrucciones si está sonando
            pauseInstructionsAudio()
        }
    }

    private fun pauseInstructionsAudio() {
        try {
            instructionsPlayer?.let { player ->
                if (player.isPlaying) {
                    player.pause()
                }
            }
            instructions2Player?.let { player ->
                if (player.isPlaying) {
                    player.pause()
                }
            }
            instructions3Player?.let { player ->
                if (player.isPlaying) {
                    player.pause()
                }
            }
            ready3Player?.let { player ->
                if (player.isPlaying) {
                    player.pause()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    private fun resumeInstructionsAudio() {
        try {
            instructionsPlayer?.let { player ->
                if (!player.isPlaying) {
                    player.start()
                }
            }
            instructions2Player?.let { player ->
                if (!player.isPlaying) {
                    player.start()
                }
            }
            instructions3Player?.let { player ->
                if (!player.isPlaying) {
                    player.start()
                }
            }
            ready3Player?.let { player ->
                if (!player.isPlaying) {
                    player.start()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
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

                // Handle image visibility and button state
                val remainingImageTime = 1200 - elapsedSinceImageShow
                if (remainingImageTime > 0 && isImageVisible && imageDisappearTime == 0L) {
                    // Image should still be visible - make sure it's shown and buttons disabled
                    showImage()
                    disableButtons() // ← AÑADIR: Ensure buttons are disabled while image is visible

                    // Schedule image disappearance and button enabling
                    handler.postDelayed({
                        if (currentScreen == "task" && !isPaused) {
                            imageDisappearTime = System.currentTimeMillis()
                            isImageVisible = false
                            hideImage()

                            // ← AÑADIR: Enable buttons when image disappears
                            enableButtons()
                            buttonResponseTime = System.currentTimeMillis()
                        }
                    }, remainingImageTime)
                } else if (remainingImageTime <= 0 && isImageVisible) {
                    // Image time has passed - hide it immediately and enable buttons
                    if (imageDisappearTime == 0L) {
                        imageDisappearTime = System.currentTimeMillis()
                        buttonResponseTime = System.currentTimeMillis() // ← AÑADIR
                    }
                    isImageVisible = false
                    hideImage()
                    enableButtons() // ← AÑADIR: Enable buttons when image is hidden
                } else if (!isImageVisible && buttonsEnabled) {
                    // Image already hidden, ensure buttons are enabled
                    enableButtons()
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
                // Reanudar audio para cualquier bloque con audio
                when (blockText.text.toString()) {
                    "Bloque de Prueba 1", "Bloque de Prueba 2", "Bloque de Prueba 3", "Bloque 3" -> {
                        resumeInstructionsAudio()
                    }
                    else -> {
                        // Continue block transition for other blocks
                        handler.postDelayed({
                            if (!isPaused) {
                                blockText.visibility = View.GONE
                                proceedToNextPhase()
                            }
                        }, 100)
                    }
                }
            }
            "blank" -> {
                // Continue blank screen
                handler.postDelayed({
                    if (!isPaused) {
                        startNextTrial()
                    }
                }, 100)
            }
            "ready" -> {
                // Ready screen doesn't auto-advance, wait for user input
            }
            "continue" -> {
                // Continue screen doesn't auto-advance, wait for user input
            }
        }
    }


    private fun stopTest() {
        // Stop all handlers
        handler.removeCallbacksAndMessages(null)

        // Hide control buttons
        pauseButton.visibility = View.GONE
        stopButton.visibility = View.GONE

        // Combine all data
        val allData = mutableListOf<TaskResult>()
        allData.addAll(sessionData)
        if (isRepeatingPractice) {
            allData.addAll(practiceSessionData)
        }

        // Go directly to results with current data
        TaskDataManager.saveResults(this, allData, subjectNumber, testNumber)
        val intent = Intent(this, ResultsActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        finish()
    }

    private fun startTestSequence(startingPhase: Int = 0) {
        // Clear any existing handlers
        handler.removeCallbacksAndMessages(null)

        // Initialize counters
        currentPhase = startingPhase // ← MODIFICAR: Usar la fase inicial pasada
        currentTrial = 0
        actualTrialNumber = 0
        slideNumber = 0
        isRepeatingPractice = false

        // Start with the specified phase
        showBlockTransition(phases[currentPhase].blockText)
    }

    private fun proceedToNextPhase() {
        if (currentPhase < phases.size) {
            val phase = phases[currentPhase]
            // Set up the trial range for this phase
            val trialList = phase.trialRange.toList()
            currentTrial = 0
            currentBlock = phase.blockName
            startTrialsForPhase(trialList)
        } else {
            // All phases completed
            showFinalScreen()
        }
    }

    private fun startTrialsForPhase(trialList: List<Int>) {
        // ← AÑADIR: Verificar si es la fase de "¿Continuar?" que no tiene ensayos
        val currentPhaseInfo = phases[currentPhase]
        if (currentPhaseInfo.showContinueScreen) {
            // Para la pantalla de continuar, mostrarla directamente sin procesar ensayos
            showContinueScreen()
            return
        }

        if (currentTrial < trialList.size && trialList.isNotEmpty()) {
            actualTrialNumber = trialList[currentTrial]
            slideNumber = actualTrialNumber

            // Set image position and type for this trial
            val (position, imageType) = trialConfigs[actualTrialNumber - 1]
            imagePosition = position
            currentImageType = imageType

            // Screen 1: Fixation cross for 300ms
            showFixationScreen()

            handler.postDelayed({
                showTaskScreen()
            }, 300)
        } else {
            // Phase completed, check what type of screen to show next
            when {
                currentPhaseInfo.showReadyScreen -> {
                    // Show ready screen after practice blocks
                    showReadyScreen()
                }
                currentPhaseInfo.showContinueScreen -> {
                    // Show continue screen
                    showContinueScreen()
                }
                else -> {
                    // Move to next phase
                    currentPhase++
                    if (currentPhase < phases.size) {
                        // Show next block transition
                        showBlockTransition(phases[currentPhase].blockText)
                    } else {
                        // All phases completed
                        showFinalScreen()
                    }
                }
            }
        }
    }



    private fun showReadyScreen() {
        currentScreen = "ready"

        // Hide all other elements
        fixationCross.visibility = View.GONE
        leftColumn.visibility = View.GONE
        rightColumn.visibility = View.GONE
        buttonContainer.visibility = View.GONE
        leftHeart.visibility = View.GONE
        rightHeart.visibility = View.GONE
        leftFlower.visibility = View.GONE
        rightFlower.visibility = View.GONE
        blockText.visibility = View.GONE

        // Show ready screen elements
        readyContainer.visibility = View.VISIBLE
        readyText.text = "¿Listo?"
        continueButton.text = "Continuar"
        repeatButton.text = "Repetir instrucciones"

        // Ready screen waits for user input, no auto-advance
    }

    private fun showContinueScreen() {
        currentScreen = "continue"

        // ← IMPORTANTE: Limpiar todos los handlers pendientes para evitar auto-avance
        handler.removeCallbacksAndMessages(null)

        // Hide all other elements
        fixationCross.visibility = View.GONE
        leftColumn.visibility = View.GONE
        rightColumn.visibility = View.GONE
        buttonContainer.visibility = View.GONE
        leftHeart.visibility = View.GONE
        rightHeart.visibility = View.GONE
        leftFlower.visibility = View.GONE
        rightFlower.visibility = View.GONE
        blockText.visibility = View.GONE
        readyContainer.visibility = View.GONE

        // Show continue screen elements
        continueContainer.visibility = View.VISIBLE
        continueText.text = "¿Continuar?"
        continueConfirmButton.text = "Continuar"
        stopTestButton.text = "Parar"

    }

    private fun startNextTrial() {
        val phase = phases[currentPhase]
        val trialList = phase.trialRange.toList()
        currentTrial++
        startTrialsForPhase(trialList)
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
        readyContainer.visibility = View.GONE
    }

    private fun showTaskScreen() {
        currentScreen = "task"
        taskStartTime = System.currentTimeMillis()
        imageShowTime = taskStartTime
        imageDisappearTime = 0 // Reset for new trial
        isImageVisible = true

        // ← AÑADIR: Reset button state for new trial
        buttonsEnabled = false
        firstButtonPress = true
        buttonResponseTime = 0

        // Keep fixation cross visible during task
        fixationCross.visibility = View.VISIBLE

        // Show columns and buttons
        leftColumn.visibility = View.VISIBLE
        rightColumn.visibility = View.VISIBLE
        buttonContainer.visibility = View.VISIBLE

        // Reset buttons and disable them initially
        resetButtons()
        disableButtons() // ← AÑADIR: Deshabilitar botones al inicio

        // Show the appropriate image (heart or flower)
        showImage()

        // Hide image after 1200ms, enable buttons, and start response timer
        handler.postDelayed({
            if (currentScreen == "task" && !isPaused) {
                imageDisappearTime = System.currentTimeMillis()
                isImageVisible = false
                hideImage()

                // ← AÑADIR: Enable buttons and start response timer when image disappears
                enableButtons()
                buttonResponseTime = System.currentTimeMillis()
            }
        }, 1200)

        // Auto-advance after 4000ms (total trial time)
        handler.postDelayed({
            if (currentScreen == "task" && !isPaused) {
                handleTimeout()
            }
        }, 4000)
    }

    private fun enableButtons() {
        buttonsEnabled = true
        leftButton.isEnabled = true
        rightButton.isEnabled = true

        // Optional: Change button appearance when enabled
        leftButton.alpha = 1.0f
        rightButton.alpha = 1.0f
    }

    private fun disableButtons() {
        buttonsEnabled = false
        leftButton.isEnabled = false
        rightButton.isEnabled = false

        // Optional: Change button appearance when disabled
        leftButton.alpha = 0.6f
        rightButton.alpha = 0.6f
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

        // ← AÑADIR: Check if buttons are enabled and if this is the first press
        if (!buttonsEnabled || !firstButtonPress) return

        // Mark that first button press has occurred
        firstButtonPress = false

        // Clear all pending handlers to prevent conflicts
        handler.removeCallbacksAndMessages(null)

        // ← MODIFICAR: Calculate response time from when buttons were enabled
        val responseTime = if (buttonResponseTime > 0) {
            System.currentTimeMillis() - buttonResponseTime - totalPausedTime
        } else {
            // Fallback: calculate from image disappearance if buttonResponseTime not set
            if (imageDisappearTime > 0) {
                System.currentTimeMillis() - imageDisappearTime - totalPausedTime
            } else {
                System.currentTimeMillis() - taskStartTime - totalPausedTime
            }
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

        // ← AÑADIR: Disable buttons after first press
        disableButtons()

        // Save result
        val result = TaskResult(
            aplicador = aplicador,
            tablet = tablet,
            escuela = escuela,
            participante = participante,
            grado = grado,
            grupo = grupo,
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

        // Add to appropriate data list
        if (isRepeatingPractice && (currentPhase == 0 || currentPhase == 3 || currentPhase == 6)) {
            // Solo agregar a practice data si estamos repitiendo cualquier Bloque de Prueba (1, 2, o 3)
            practiceSessionData.add(result)
        } else {
            sessionData.add(result)
        }

        // Brief delay to let audio play, then proceed to next trial or end
        handler.postDelayed({
            showBlankScreen()
        }, 1000)
    }

    private fun handleTimeout() {
        if (currentScreen != "task") return

        // ← MODIFICAR: Calculate response time from button enable time for timeout
        val responseTime = if (buttonResponseTime > 0) {
            // Time from when buttons were enabled to timeout
            4000 - (buttonResponseTime - taskStartTime)
        } else {
            // Fallback calculation
            if (imageDisappearTime > 0) {
                4000 - (imageDisappearTime - taskStartTime)
            } else {
                4000
            }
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
            aplicador = aplicador,
            tablet = tablet,
            escuela = escuela,
            participante = participante,
            grado = grado,
            grupo = grupo,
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

        // Add to appropriate data list
        if (isRepeatingPractice && (currentPhase == 0 || currentPhase == 3 || currentPhase == 6)) {
            // Solo agregar a practice data si estamos repitiendo cualquier Bloque de Prueba (1, 2, o 3)
            practiceSessionData.add(result)
        } else {
            sessionData.add(result)
        }

        showBlankScreen()
    }

    private fun updateButtonAppearance(pressedButton: String, isCorrect: Boolean) {
        // Play appropriate audio instead of showing text
        if (isCorrect) {
            playCorrectSound()
        } else {
            playIncorrectSound()
        }

        // Keep buttons in their normal state (no text changes)
        // The audio provides the feedback instead of visual symbols
    }

    private fun playCorrectSound() {
        try {
            correctPlayer?.let { player ->
                if (player.isPlaying) {
                    player.stop()
                    player.prepare()
                }
                player.start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback: could show visual feedback if audio fails
        }
    }

    private fun playIncorrectSound() {
        try {
            incorrectPlayer?.let { player ->
                if (player.isPlaying) {
                    player.stop()
                    player.prepare()
                }
                player.start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback: could show visual feedback if audio fails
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

        // ← AÑADIR: Reset alpha to normal
        leftButton.alpha = 1.0f
        rightButton.alpha = 1.0f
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
        readyContainer.visibility = View.GONE

        // Show blank screen for 500ms then proceed to next trial
        handler.postDelayed({
            startNextTrial()
        }, 500)
    }

    private fun showBlockTransition(text: String) {
        currentScreen = "block_transition"

        // ← MODIFICAR: Si es cualquiera de las pantallas de continuar, ir directo sin mostrar texto
        if (text == "Continuar" || text == "Continuar 2") {
            // Para las pantallas de continuar, ir directo a showContinueScreen sin mostrar texto
            showContinueScreen()
            return
        }

        // Hide all elements except block text
        fixationCross.visibility = View.GONE
        leftColumn.visibility = View.GONE
        rightColumn.visibility = View.GONE
        leftHeart.visibility = View.GONE
        rightHeart.visibility = View.GONE
        leftFlower.visibility = View.GONE
        rightFlower.visibility = View.GONE
        buttonContainer.visibility = View.GONE
        readyContainer.visibility = View.GONE
        continueContainer.visibility = View.GONE

        // Show block text
        blockText.text = text
        blockText.visibility = View.VISIBLE

        // Manejo específico para bloques con audio
        when (text) {
            "Bloque de Prueba 1" -> {
                playInstructionsAudioWithCallback(instructionsPlayer)
            }
            "Bloque de Prueba 2" -> {
                playInstructionsAudioWithCallback(instructions2Player)
            }
            "Bloque de Prueba 3" -> {
                playInstructionsAudioWithCallback(instructions3Player)
            }
            "Bloque 3" -> {
                playInstructionsAudioWithCallback(ready3Player)
            }
            else -> {
                // Para otros bloques, usar el timing normal de 2000ms
                handler.postDelayed({
                    if (!isPaused && currentScreen == "block_transition") {
                        blockText.visibility = View.GONE
                        proceedToNextPhase()
                    }
                }, 2000)
            }
        }
    }

    private fun playInstructionsAudioWithCallback(player: MediaPlayer?) {
        try {
            player?.let { audioPlayer ->
                if (audioPlayer.isPlaying) {
                    audioPlayer.stop()
                    audioPlayer.prepare()
                }

                // Configurar listener para cuando termine el audio
                audioPlayer.setOnCompletionListener {
                    // Una vez que termina el audio, esperar 2000ms adicionales y continuar
                    handler.postDelayed({
                        if (!isPaused && currentScreen == "block_transition") {
                            blockText.visibility = View.GONE
                            proceedToNextPhase()
                        }
                    }, 2000)
                }

                // Iniciar reproducción
                audioPlayer.start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // En caso de error, usar timing normal como fallback
            handler.postDelayed({
                if (!isPaused && currentScreen == "block_transition") {
                    blockText.visibility = View.GONE
                    proceedToNextPhase()
                }
            }, 2000)
        }
    }

    private fun playInstructionsAudio() {
        try {
            instructionsPlayer?.let { player ->
                if (player.isPlaying) {
                    player.stop()
                    player.prepare()
                }
                player.start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // En caso de error, continuar sin audio
        }
    }

    private fun showFinalScreen() {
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
        readyContainer.visibility = View.GONE

        // Show final message
        blockText.text = "Gracias por su participación"
        blockText.visibility = View.VISIBLE

        // Show final message for 2000ms then show blank and return to menu
        handler.postDelayed({
            blockText.visibility = View.GONE
            showFinalBlankScreen()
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
        readyContainer.visibility = View.GONE

        // Show final blank screen for 500ms then return to main menu
        handler.postDelayed({
            returnToMainMenu()
        }, 500)
    }

    private fun returnToMainMenu() {
        // Combine all data before saving
        val allData = mutableListOf<TaskResult>()
        allData.addAll(sessionData)
        if (isRepeatingPractice) {
            allData.addAll(practiceSessionData)
        }

        // Save results to shared preferences
        TaskDataManager.saveResults(this, allData, subjectNumber, testNumber)

        // Go directly to results screen instead of main menu
        val intent = Intent(this, ResultsActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
        correctPlayer?.release()
        incorrectPlayer?.release()
        instructionsPlayer?.release()
        instructions2Player?.release()
        instructions3Player?.release()
        ready3Player?.release()
    }
}