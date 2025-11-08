package com.example.studewise

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.util.*

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_VERSION = 2 // Incremented version for schema update
        private const val DATABASE_NAME = "StudyWise.db"

        private const val TABLE_USERS = "users"
        private const val TABLE_FLASHCARDS = "flashcards"
        private const val TABLE_TASKS = "tasks"

        private const val KEY_ID = "id"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_EMAIL = "email"
        private const val KEY_DISPLAY_NAME = "display_name"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_POINTS = "points"
        private const val KEY_PASSWORD = "password"
        private const val KEY_FLASHCARD_SET_ID = "set_id"
        private const val KEY_FLASHCARD_TITLE = "title"
        private const val KEY_TERM = "term"
        private const val KEY_DEFINITION = "definition"
        private const val KEY_IMAGE_URL = "image_url"
        private const val KEY_TASK_TITLE = "title"
        private const val KEY_TASK_DESCRIPTION = "description"
        private const val KEY_DUE_DATE = "due_date"
        private const val KEY_IS_COMPLETE = "is_complete"
        private const val KEY_PRIORITY = "priority" // Added priority field
    }

    override fun onCreate(db: SQLiteDatabase) {
        val CREATE_USERS_TABLE = """
            CREATE TABLE $TABLE_USERS(
                $KEY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_EMAIL TEXT UNIQUE,
                $KEY_DISPLAY_NAME TEXT,
                $KEY_LANGUAGE TEXT DEFAULT 'en',
                $KEY_POINTS INTEGER DEFAULT 0,
                $KEY_PASSWORD TEXT
            )
        """.trimIndent()

        val CREATE_FLASHCARDS_TABLE = """
            CREATE TABLE $TABLE_FLASHCARDS(
                $KEY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_USER_ID INTEGER,
                $KEY_FLASHCARD_SET_ID TEXT,
                $KEY_FLASHCARD_TITLE TEXT,
                $KEY_TERM TEXT,
                $KEY_DEFINITION TEXT,
                $KEY_IMAGE_URL TEXT,
                FOREIGN KEY($KEY_USER_ID) REFERENCES $TABLE_USERS($KEY_ID)
            )
        """.trimIndent()

        val CREATE_TASKS_TABLE = """
            CREATE TABLE $TABLE_TASKS(
                $KEY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_USER_ID INTEGER,
                $KEY_TASK_TITLE TEXT,
                $KEY_TASK_DESCRIPTION TEXT,
                $KEY_DUE_DATE INTEGER,
                $KEY_IS_COMPLETE INTEGER DEFAULT 0,
                $KEY_PRIORITY TEXT DEFAULT 'Medium',
                FOREIGN KEY($KEY_USER_ID) REFERENCES $TABLE_USERS($KEY_ID)
            )
        """.trimIndent()

        db.execSQL(CREATE_USERS_TABLE)
        db.execSQL(CREATE_FLASHCARDS_TABLE)
        db.execSQL(CREATE_TASKS_TABLE)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            // Add priority column to tasks table
            db.execSQL("ALTER TABLE $TABLE_TASKS ADD COLUMN $KEY_PRIORITY TEXT DEFAULT 'Medium'")
        }
        // Don't drop tables to preserve user data
        // db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        // db.execSQL("DROP TABLE IF EXISTS $TABLE_FLASHCARDS")
        // db.execSQL("DROP TABLE IF EXISTS $TABLE_TASKS")
        // onCreate(db)
    }

    // User operations
    fun addUser(email: String, password: String, displayName: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_EMAIL, email)
            put(KEY_PASSWORD, password)
            put(KEY_DISPLAY_NAME, displayName)
            put(KEY_LANGUAGE, "en")
            put(KEY_POINTS, 0)
        }
        return db.insert(TABLE_USERS, null, values)
    }

    fun getUser(email: String, password: String): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(KEY_ID, KEY_EMAIL, KEY_DISPLAY_NAME, KEY_LANGUAGE, KEY_POINTS),
            "$KEY_EMAIL = ? AND $KEY_PASSWORD = ?",
            arrayOf(email, password),
            null, null, null
        )

        return if (cursor.moveToFirst()) {
            User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(KEY_EMAIL)),
                displayName = cursor.getString(cursor.getColumnIndexOrThrow(KEY_DISPLAY_NAME)),
                language = cursor.getString(cursor.getColumnIndexOrThrow(KEY_LANGUAGE)),
                points = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_POINTS))
            )
        } else {
            null
        }.also { cursor.close() }
    }

    fun getUserById(userId: Int): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(KEY_ID, KEY_EMAIL, KEY_DISPLAY_NAME, KEY_LANGUAGE, KEY_POINTS),
            "$KEY_ID = ?",
            arrayOf(userId.toString()),
            null, null, null
        )

        return if (cursor.moveToFirst()) {
            User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(KEY_EMAIL)),
                displayName = cursor.getString(cursor.getColumnIndexOrThrow(KEY_DISPLAY_NAME)),
                language = cursor.getString(cursor.getColumnIndexOrThrow(KEY_LANGUAGE)),
                points = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_POINTS))
            )
        } else {
            null
        }.also { cursor.close() }
    }

    fun updateUserLanguage(userId: Int, language: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_LANGUAGE, language)
        }
        return db.update(TABLE_USERS, values, "$KEY_ID = ?", arrayOf(userId.toString())) > 0
    }

    fun addPoints(userId: Int, points: Int): Boolean {
        val user = getUserById(userId)
        val newPoints = user?.points?.plus(points) ?: points

        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_POINTS, newPoints)
        }
        return db.update(TABLE_USERS, values, "$KEY_ID = ?", arrayOf(userId.toString())) > 0
    }

    // Flashcard operations
    fun addFlashcard(flashcard: Flashcard): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_USER_ID, flashcard.userId)
            put(KEY_FLASHCARD_SET_ID, flashcard.setId)
            put(KEY_FLASHCARD_TITLE, flashcard.title)
            put(KEY_TERM, flashcard.term)
            put(KEY_DEFINITION, flashcard.definition)
            put(KEY_IMAGE_URL, flashcard.imageUrl)
        }
        return db.insert(TABLE_FLASHCARDS, null, values)
    }

    fun getFlashcardsByUser(userId: Int): List<Flashcard> {
        val flashcards = mutableListOf<Flashcard>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_FLASHCARDS,
            arrayOf(KEY_ID, KEY_USER_ID, KEY_FLASHCARD_SET_ID, KEY_FLASHCARD_TITLE, KEY_TERM, KEY_DEFINITION, KEY_IMAGE_URL),
            "$KEY_USER_ID = ?",
            arrayOf(userId.toString()),
            null, null, "$KEY_FLASHCARD_SET_ID, $KEY_ID"
        )

        if (cursor.moveToFirst()) {
            do {
                flashcards.add(
                    Flashcard(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)),
                        userId = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_USER_ID)),
                        setId = cursor.getString(cursor.getColumnIndexOrThrow(KEY_FLASHCARD_SET_ID)),
                        title = cursor.getString(cursor.getColumnIndexOrThrow(KEY_FLASHCARD_TITLE)),
                        term = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TERM)),
                        definition = cursor.getString(cursor.getColumnIndexOrThrow(KEY_DEFINITION)),
                        imageUrl = cursor.getString(cursor.getColumnIndexOrThrow(KEY_IMAGE_URL))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return flashcards
    }

    fun deleteFlashcard(flashcardId: Int): Boolean {
        val db = writableDatabase
        return db.delete(TABLE_FLASHCARDS, "$KEY_ID = ?", arrayOf(flashcardId.toString())) > 0
    }

    // Task operations - UPDATED WITH PRIORITY SUPPORT
    fun addTask(task: Task): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_USER_ID, task.userId)
            put(KEY_TASK_TITLE, task.title)
            put(KEY_TASK_DESCRIPTION, task.description)
            put(KEY_DUE_DATE, task.dueDate?.time)
            put(KEY_IS_COMPLETE, if (task.isComplete) 1 else 0)
            put(KEY_PRIORITY, task.priority) // Added priority
        }
        return db.insert(TABLE_TASKS, null, values)
    }

    fun getTasksByUser(userId: Int): List<Task> {
        val tasks = mutableListOf<Task>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_TASKS,
            arrayOf(KEY_ID, KEY_USER_ID, KEY_TASK_TITLE, KEY_TASK_DESCRIPTION, KEY_DUE_DATE, KEY_IS_COMPLETE, KEY_PRIORITY),
            "$KEY_USER_ID = ?",
            arrayOf(userId.toString()),
            null, null, "$KEY_DUE_DATE ASC"
        )

        if (cursor.moveToFirst()) {
            do {
                val dueDateMillis = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_DUE_DATE))
                val priority = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PRIORITY)) ?: "Medium"

                tasks.add(
                    Task(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)),
                        userId = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_USER_ID)),
                        title = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TASK_TITLE)),
                        description = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TASK_DESCRIPTION)),
                        dueDate = if (dueDateMillis > 0) Date(dueDateMillis) else null,
                        isComplete = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_IS_COMPLETE)) == 1,
                        priority = priority // Added priority
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return tasks
    }

    fun updateTaskCompletion(taskId: Int, isComplete: Boolean): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_IS_COMPLETE, if (isComplete) 1 else 0)
        }
        return db.update(TABLE_TASKS, values, "$KEY_ID = ?", arrayOf(taskId.toString())) > 0
    }

    fun deleteTask(taskId: Int): Boolean {
        val db = writableDatabase
        return db.delete(TABLE_TASKS, "$KEY_ID = ?", arrayOf(taskId.toString())) > 0
    }

    // New method to update task priority
    fun updateTaskPriority(taskId: Int, priority: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_PRIORITY, priority)
        }
        return db.update(TABLE_TASKS, values, "$KEY_ID = ?", arrayOf(taskId.toString())) > 0
    }
}