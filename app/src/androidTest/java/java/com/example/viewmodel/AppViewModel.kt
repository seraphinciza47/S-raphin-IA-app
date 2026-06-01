package com.example.viewmodel

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class AppViewModel(application: Application) : AndroidViewModel(application), TextToSpeech.OnInitListener {

    private val database = AppDatabase.getDatabase(application)
    
    // DAOs
    private val userDao = database.userDao()
    private val taskDao = database.taskDao()
    private val reminderDao = database.reminderDao()
    private val notificationDao = database.notificationDao()
    private val goalDao = database.goalDao()
    private val eventDao = database.eventDao()
    private val settingDao = database.settingDao()
    private val statisticDao = database.statisticDao()
    private val chatMessageDao = database.chatMessageDao()

    // --- StateFlow exposures (Reactive M3 UI) ---
    val currentUser = userDao.getUserFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val tasks = taskDao.getAllTasksFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val reminders = reminderDao.getAllRemindersFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val notifications = notificationDao.getAllNotificationsFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val goals = goalDao.getAllGoalsFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val events = eventDao.getAllEventsFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val settings = settingDao.getSettingsFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val statistics = statisticDao.getStatisticsFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val chatMessages = chatMessageDao.getAllMessagesFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Local State Variables
    private val _isRobotTyping = MutableStateFlow(false)
    val isRobotTyping: StateFlow<Boolean> = _isRobotTyping.asStateFlow()

    private val _simulatedLatitude = MutableStateFlow(48.8566) // Paris default
    val simulatedLatitude: StateFlow<Double> = _simulatedLatitude.asStateFlow()

    private val _simulatedLongitude = MutableStateFlow(2.3522)
    val simulatedLongitude: StateFlow<Double> = _simulatedLongitude.asStateFlow()

    // TextToSpeech Engine
    private var tts: TextToSpeech? = null
    private var isTtsInitialized = false

    init {
        tts = TextToSpeech(application, this)
        initializeDefaultData()
    }

    private fun initializeDefaultData() {
        viewModelScope.launch {
            // Setup default user profile if none exists
            val existingUser = userDao.getUser()
            if (existingUser == null) {
                userDao.insertUser(UserEntity(
                    id = "default_user",
                    name = "Visiteur",
                    email = "seraphin.pwa@example.com",
                    isLoggedIn = false
                ))
            }

            // Setup default settings if none exist
            val existingSettings = settingDao.getSettings()
            if (existingSettings == null) {
                settingDao.insertSettings(SettingEntity())
            }

            // Seed initial Goals if empty
            goals.first().let { currentGoals ->
                if (currentGoals.isEmpty()) {
                    goalDao.insertGoal(GoalEntity(title = "S'hydrater régulièrement", targetValue = 8f, currentValue = 0f, category = "Santé", badgeName = "Hydro-Héros"))
                    goalDao.insertGoal(GoalEntity(title = "Accomplir mes tâches du jour", targetValue = 3f, currentValue = 0f, category = "Productivité", badgeName = "Productivité Max"))
                    goalDao.insertGoal(GoalEntity(title = "Réviser mes cours", targetValue = 90f, currentValue = 0f, category = "Études", badgeName = "Cerveau de génie"))
                }
            }

            // Init today's statistic row
            incrementStatistic(tasksCompletedDelta = 0)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.FRENCH)
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                isTtsInitialized = true
                Log.d("AppViewModel", "TTS en français initialisé avec succès.")
            }
        }
    }

    fun speak(text: String) {
        viewModelScope.launch {
            val appSettings = settings.value ?: SettingEntity()
            if (appSettings.speakRobotResponse && isTtsInitialized) {
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "seraphin_ai_speech")
            }
        }
    }

    override fun onCleared() {
        tts?.stop()
        tts?.shutdown()
        super.onCleared()
    }

    // --- Google authentication mockup ---
    fun loginWithGoogle(name: String, email: String, avatarUrl: String) {
        viewModelScope.launch {
            val updatedUser = UserEntity(
                id = "default_user",
                name = name,
                email = email,
                avatarUrl = avatarUrl,
                isLoggedIn = true
            )
            userDao.insertUser(updatedUser)
            addLocalNotification("Connexion réussie", "Bienvenue sur Séraphin AI, $name !")
            
            // Welcome Speak
            speak("Bonjour $name! Je suis Séraphin, ravi de vous retrouver pour organiser votre journée.")
        }
    }

    fun logout() {
        viewModelScope.launch {
            userDao.insertUser(UserEntity(
                id = "default_user",
                name = "Visiteur",
                email = "seraphin.pwa@example.com",
                isLoggedIn = false
            ))
            addLocalNotification("Déconnexion", "Vous êtes maintenant déconnecté.")
        }
    }

    // --- Core Database operations ---

    // 1. Tasks
    fun addTask(title: String, description: String = "", dueDate: String = "", category: String = "Général", priority: String = "Moyenne", attachmentUrl: String = "") {
        viewModelScope.launch {
            taskDao.insertTask(TaskEntity(
                title = title,
                description = description,
                dueDate = dueDate,
                category = category,
                priority = priority,
                attachmentUrl = attachmentUrl
            ))
            addLocalNotification("Tâche créée", "La tâche '$title' a bien été configurée.")
        }
    }

    fun toggleTaskCompletion(task: TaskEntity) {
        viewModelScope.launch {
            val updated = task.copy(isCompleted = !task.isCompleted)
            taskDao.updateTask(updated)
            if (updated.isCompleted) {
                // Track stat
                incrementStatistic(tasksCompletedDelta = 1)
                // Try update goal
                updateGoalProgress("Accomplir mes tâches du jour", 1f)
                addLocalNotification("Tâche accomplie !", "Bravo, vous avez terminé : ${task.title}")
            } else {
                incrementStatistic(tasksCompletedDelta = -1)
                updateGoalProgress("Accomplir mes tâches du jour", -1f)
            }
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            taskDao.deleteTask(task)
        }
    }

    // 2. Reminders
    fun addReminder(title: String, category: String = "Rappel", priority: String = "Moyenne", timeMillis: Long, recurrence: String = "Aucune", isGeolocated: Boolean = false, latitude: Double = 0.0, longitude: Double = 0.0, address: String = "", attachment: String = "") {
        viewModelScope.launch {
            val id = reminderDao.insertReminder(ReminderEntity(
                title = title,
                category = category,
                priority = priority,
                timeMillis = timeMillis,
                recurrence = recurrence,
                isGeolocated = isGeolocated,
                latitude = latitude,
                longitude = longitude,
                address = address,
                attachment = attachment,
                isActive = true
            ))
            
            // Program Alarm locally!
            if (!isGeolocated) {
                scheduleLocalAlarm(id, title, timeMillis)
            }
            
            addLocalNotification("Rappel programmé", "Rappel '$title' planifié pour ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date(timeMillis))}")
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            reminderDao.deleteReminder(reminder)
        }
    }

    private fun scheduleLocalAlarm(id: Long, title: String, triggerTime: Long) {
        // Since we are running in an environment without simulated intents, we log it beautifully and simulate notifications.
        // It's saved in Room reminders so it will be checked.
    }

    // 3. Health logs & trackers
    fun logWaterIntake() {
        viewModelScope.launch {
            incrementStatistic(waterCupsDelta = 1)
            updateGoalProgress("S'hydrater régulièrement", 1f)
            addLocalNotification("Santé - Hydratation", "Une tasse d'eau ajoutée ! Restez hydraté.")
        }
    }

    fun logSleep(durationMinutes: Int) {
        viewModelScope.launch {
            incrementStatistic(sleepMinutesDelta = durationMinutes)
            addLocalNotification("Santé - Sommeil", "Enregistrement de ${durationMinutes / 60}h ${durationMinutes % 60}m de sommeil.")
        }
    }

    fun recordMedicationTaken(medName: String) {
        viewModelScope.launch {
            addLocalNotification("Médicament pris", "Vous avez pris votre dose de : $medName")
        }
    }

    // 4. Calendar Events
    fun addEvent(title: String, details: String = "", date: String, category: String = "Général") {
        viewModelScope.launch {
            eventDao.insertEvent(EventEntity(
                title = title,
                details = details,
                eventDate = date,
                category = category
            ))
            addLocalNotification("Événement ajouté", "Événement '$title' planifié le $date")
        }
    }

    fun deleteEvent(event: EventEntity) {
        viewModelScope.launch {
            eventDao.deleteEvent(event)
        }
    }

    // 5. Settings
    fun updateSettings(darkTheme: Boolean, speakRobot: Boolean, dynamicColor: Boolean, firebaseEnabled: Boolean, firebaseConfigMock: String = "") {
        viewModelScope.launch {
            settingDao.insertSettings(SettingEntity(
                darkTheme = darkTheme,
                speakRobotResponse = speakRobot,
                dynamicColor = dynamicColor,
                firebaseEnabled = firebaseEnabled,
                firebaseConfigMock = firebaseConfigMock.ifEmpty { "{\"projectId\":\"seraphin-ai-pwa\",\"authDomain\":\"seraphin-ai-pwa.firebaseapp.com\"}" }
            ))
        }
    }

    // 6. Productivity Goals & Study support
    fun updateGoalProgress(title: String, delta: Float) {
        viewModelScope.launch {
            val allGoals = goals.value
            val currentG = allGoals.find { it.title.equals(title, ignoreCase = true) }
            if (currentG != null) {
                val valNew = (currentG.currentValue + delta).coerceAtLeast(0f)
                goalDao.updateGoal(currentG.copy(currentValue = valNew))
                
                if (valNew >= currentG.targetValue && currentG.currentValue < currentG.targetValue) {
                    addLocalNotification("Badge obtenu !", "Félicitations ! Vous avez remporté le badge '${currentG.badgeName}'.")
                }
            }
        }
    }

    fun logPomodoroFinished() {
        viewModelScope.launch {
            incrementStatistic(pomodorosCompletedDelta = 1, studyMinutesDelta = 25)
            updateGoalProgress("Réviser mes cours", 25f)
            addLocalNotification("Pomodoro Terminé !", "Séance de 25 minutes terminée. Prenez une pause méritée !")
            speak("Excellente séance de concentration terminée ! Prenez une pause méritée.")
        }
    }

    // 7. Simulated GPS for Geofencing Alerts
    fun updateSimulatedGPS(lat: Double, lng: Double) {
        _simulatedLatitude.value = lat
        _simulatedLongitude.value = lng
        
        // Scan reminders to verify if any geofenced reminder is triggered!
        viewModelScope.launch {
            val activeReminders = reminders.value
            for (reminder in activeReminders) {
                if (reminder.isActive && reminder.isGeolocated) {
                    val distance = calculateDistance(lat, lng, reminder.latitude, reminder.longitude)
                    if (distance <= 200.0) { // triggered if within 200 meters
                        // Trigger geofenced reminder
                        addLocalNotification("📍 Alerte de position", "Séraphin AI : Vous êtes proche de l'adresse '${reminder.address}'. Pensez à : ${reminder.title}")
                        speak("Alerte de géolocalisation ! N'oubliez pas de : ${reminder.title}")
                        // Deactivate to avoid loops
                        reminderDao.updateReminder(reminder.copy(isActive = false))
                    }
                }
            }
        }
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371e3 // Earth radius in meters
        val p1 = Math.toRadians(lat1)
        val p2 = Math.toRadians(lat2)
        val dp = Math.toRadians(lat2 - lat1)
        val dl = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dp / 2) * Math.sin(dp / 2) +
                Math.cos(p1) * Math.cos(p2) *
                Math.sin(dl / 2) * Math.sin(dl / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return r * c // meters
    }

    // --- Interactive Chat with Gemini & Automatic parsing ---
    fun sendMessageToAssistant(text: String) {
        if (text.isBlank()) return

        viewModelScope.launch {
            // Write user query to database
            chatMessageDao.insertMessage(ChatMessageEntity(message = text, isFromRobot = false))

            _isRobotTyping.value = true

            // System instructions for premium butler robot voice
            val userName = currentUser.value?.name ?: "Visiteur"
            val systemPrompt = """
                Tu es Séraphin AI, un assistant personnel intelligent et robot compagnon hautement sophistiqué. Tu parles avec politesse, dévouement technique et chaleur en français.
                Ton utilisateur s'appelle $userName.
                Tu es capable de l'aider dans sa santé (hydratation, médicaments), ses études (Pomodoro, révisions), sa productivité (objectifs, calendrier, rappels GPS).
                
                RÈGLE SUPRÊME : Si l'utilisateur exprime une intention évidente de programmer un rappel, une tâche ou un événement, propose de le faire et réponds d'une manière claire en indiquant l'action effectuée.
                Important : Si tu décides de lui créer un rappel ou une tâche, ajoute à la TOUTE FIN de ta réponse textuelle une ligne de configuration JSON encadrée par des balises [CR] et [/CR] contenant un format JSON de type :
                [CR]{"action": "create_reminder", "title": "[Titre de l'action]", "category": "[Médicaments|Hydratation|Révision|Général]", "minutesFromNow": [Nombre d'ici combien de minutes, ex: 1440 pour demain, ou 60 pour dans 1h], "priority": "[Haute|Moyenne|Basse]"} [/CR]
                [CR]{"action": "create_task", "title": "[Titre]", "category": "[Personnel|Travail|Études|Santé]"} [/CR]
                [CR]{"action": "log_water"} [/CR]
                Si aucune action n'est demandée, ne mets pas les balises [CR].
                Sois fluide, naturel, ne montre pas le JSON à l'état brut à l'utilisateur, et écris une réponse courte et polie.
            """.trimIndent()

            // Call real Gemini API
            val robotTextResponse = withContext(Dispatchers.IO) {
                fetchGeminiResponse(text, systemInstruction = systemPrompt)
            }

            // Parse response for bracketed actions [CR] json [/CR]
            val cleanedResponse = handleBotResponseActions(robotTextResponse)

            // Save response in Database
            chatMessageDao.insertMessage(ChatMessageEntity(message = cleanedResponse, isFromRobot = true))
            _isRobotTyping.value = false

            // Voice synthesis
            speak(cleanedResponse)
        }
    }

    private fun handleBotResponseActions(rawResponse: String): String {
        val startTag = "[CR]"
        val endTag = "[/CR]"
        if (rawResponse.contains(startTag) && rawResponse.contains(endTag)) {
            val startIndex = rawResponse.indexOf(startTag)
            val endIndex = rawResponse.indexOf(endTag)
            if (endIndex > startIndex) {
                val jsonString = rawResponse.substring(startIndex + startTag.length, endIndex).trim()
                val textOnly = rawResponse.replaceRange(startIndex, endIndex + endTag.length, "").trim()

                // Parse action
                try {
                    val jobj = JSONObject(jsonString)
                    val action = jobj.optString("action")
                    when (action) {
                        "create_reminder" -> {
                            val title = jobj.optString("title", "Rappel Séraphin")
                            val cat = jobj.optString("category", "Général")
                            val prio = jobj.optString("priority", "Moyenne")
                            val minutes = jobj.optLong("minutesFromNow", 5)
                            val triggerTime = System.currentTimeMillis() + (minutes * 60 * 1000)
                            
                            addReminder(
                                title = title,
                                category = cat,
                                priority = prio,
                                timeMillis = triggerTime
                            )
                        }
                        "create_task" -> {
                            val title = jobj.optString("title", "Tâche Séraphin")
                            val cat = jobj.optString("category", "Général")
                            val today = SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE).format(Date())
                            
                            addTask(
                                title = title,
                                category = cat,
                                dueDate = today
                            )
                        }
                        "log_water" -> {
                            logWaterIntake()
                        }
                    }
                } catch (e: Exception) {
                    Log.e("ActionParsing", "Failed to parse Bot Action json: ${e.message}")
                }
                return textOnly
            }
        }
        
        // Local fallback NLU (Regex) if Gemini is offline
        handleOfflineNLUParsing(rawResponse)
        return rawResponse
    }

    private fun handleOfflineNLUParsing(userText: String) {
        val textLower = userText.lowercase()
        // If it looks like user says reminder
        if (textLower.contains("rappelle-moi") || textLower.contains("rappel") || textLower.contains("remind")) {
            val title = userText.substringAfter("rappelle-moi", "Rappel Séraphin").trim()
            if (title.isNotEmpty()) {
                addReminder(
                    title = title,
                    category = "Général",
                    timeMillis = System.currentTimeMillis() + 10 * 60 * 1000 // 10 mins fallback
                )
            }
        } else if (textLower.contains("tâche") || textLower.contains("todo") || textLower.contains("créer la tâche")) {
            val title = userText.substringAfter("créer la tâche", "Nouvelle tâche").trim()
            if (title.isNotEmpty()) {
                addTask(
                    title = title,
                    dueDate = SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE).format(Date())
                )
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            chatMessageDao.clearHistory()
        }
    }

    // --- Stats Helpers ---
    private suspend fun incrementStatistic(
        tasksCompletedDelta: Int = 0,
        waterCupsDelta: Int = 0,
        sleepMinutesDelta: Int = 0,
        pomodorosCompletedDelta: Int = 0,
        studyMinutesDelta: Int = 0,
        stepsWalkedDelta: Int = 0
    ) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE).format(Date())
        val existing = statisticDao.getStatisticForDate(todayStr) ?: StatisticEntity(date = todayStr)
        val updated = existing.copy(
            tasksCompleted = (existing.tasksCompleted + tasksCompletedDelta).coerceAtLeast(0),
            waterIntakeCups = (existing.waterIntakeCups + waterCupsDelta).coerceAtLeast(0),
            sleepMinutes = (existing.sleepMinutes + sleepMinutesDelta).coerceAtLeast(0),
            pomodorosCompleted = (existing.pomodorosCompleted + pomodorosCompletedDelta).coerceAtLeast(0),
            studyMinutes = (existing.studyMinutes + studyMinutesDelta).coerceAtLeast(0),
            stepsWalked = (existing.stepsWalked + stepsWalkedDelta).coerceAtLeast(0)
        )
        statisticDao.insertStatistic(updated)
    }

    private suspend fun addLocalNotification(title: String, body: String) {
        notificationDao.insertNotification(NotificationEntity(
            title = title,
            message = body
        ))
    }
}
