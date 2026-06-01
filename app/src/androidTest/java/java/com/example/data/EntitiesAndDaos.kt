package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- 1. USERS ---
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String = "default_user",
    val name: String = "Utilisateur",
    val email: String = "seraphin.user@example.com",
    val avatarUrl: String = "",
    val token: String = "",
    val isLoggedIn: Boolean = false
)

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun getUserFlow(id: String = "default_user"): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUser(id: String = "default_user"): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)
}

// --- 2. TASKS ---
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val dueDate: String = "", // YYYY-MM-DD
    val category: String = "Général", // Général, Travail, Études, Santé, Personnel
    val priority: String = "Moyenne", // Haute, Moyenne, Basse
    val isCompleted: Boolean = false,
    val attachmentUrl: String = ""
)

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, dueDate ASC")
    fun getAllTasksFlow(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE dueDate = :date")
    fun getTasksForDateFlow(date: String): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)
}

// --- 3. REMINDERS ---
@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String = "Rappel", // Médicaments, Hydratation, Sommeil, Position, Révision, Pomodoro
    val priority: String = "Moyenne", // Haute, Moyenne, Basse
    val timeMillis: Long, // Alarm trigger time
    val recurrence: String = "Aucune", // Aucune, Quotidienne, Hebdomadaire, Mensuelle
    val attachment: String = "",
    val isActive: Boolean = true,
    // Geolocated parameters
    val isGeolocated: Boolean = false,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = ""
)

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY timeMillis ASC")
    fun getAllRemindersFlow(): Flow<List<ReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Update
    suspend fun updateReminder(reminder: ReminderEntity)

    @Delete
    suspend fun deleteReminder(reminder: ReminderEntity)
}

// --- 4. NOTIFICATIONS ---
@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotificationsFlow(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllAsRead()
}

// --- 5. GOALS ---
@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetValue: Float = 100f,
    val currentValue: Float = 0f,
    val category: String = "Productivité", // Productivité, Santé, Études
    val badgeName: String = ""
)

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals")
    fun getAllGoalsFlow(): Flow<List<GoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity)

    @Update
    suspend fun updateGoal(goal: GoalEntity)

    @Delete
    suspend fun deleteGoal(goal: GoalEntity)
}

// --- 6. EVENTS ---
@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val details: String = "",
    val eventDate: String = "", // YYYY-MM-DD
    val category: String = "Général", // Révision, Examen, Personnel
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface EventDao {
    @Query("SELECT * FROM events ORDER BY eventDate ASC")
    fun getAllEventsFlow(): Flow<List<EventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: EventEntity)

    @Delete
    suspend fun deleteEvent(event: EventEntity)
}

// --- 7. SETTINGS ---
@Entity(tableName = "settings")
data class SettingEntity(
    @PrimaryKey val id: String = "global_settings",
    val darkTheme: Boolean = true,
    val speakRobotResponse: Boolean = true,
    val dynamicColor: Boolean = false,
    val firebaseEnabled: Boolean = false,
    val firebaseConfigMock: String = "{\"projectId\":\"seraphin-ai-pwa\",\"authDomain\":\"seraphin-ai-pwa.firebaseapp.com\"}"
)

@Dao
interface SettingDao {
    @Query("SELECT * FROM settings WHERE id = :id LIMIT 1")
    fun getSettingsFlow(id: String = "global_settings"): Flow<SettingEntity?>

    @Query("SELECT * FROM settings WHERE id = :id LIMIT 1")
    suspend fun getSettings(id: String = "global_settings"): SettingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettings(settings: SettingEntity)
}

// --- 8. STATISTICS ---
@Entity(tableName = "statistics")
data class StatisticEntity(
    @PrimaryKey val date: String, // YYYY-MM-DD
    val tasksCompleted: Int = 0,
    val waterIntakeCups: Int = 0,
    val sleepMinutes: Int = 0,
    val pomodorosCompleted: Int = 0,
    val studyMinutes: Int = 0,
    val stepsWalked: Int = 0
)

@Dao
interface StatisticDao {
    @Query("SELECT * FROM statistics ORDER BY date DESC")
    fun getStatisticsFlow(): Flow<List<StatisticEntity>>

    @Query("SELECT * FROM statistics WHERE date = :date LIMIT 1")
    suspend fun getStatisticForDate(date: String): StatisticEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatistic(stat: StatisticEntity)
}

// --- 9. CHAT MESSAGES ---
@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val message: String,
    val isFromRobot: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val tag: String = "" // can group messages
)

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessagesFlow(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(msg: ChatMessageEntity)

    @Query("DELETE FROM chat_messages")
    suspend fun clearHistory()
}
