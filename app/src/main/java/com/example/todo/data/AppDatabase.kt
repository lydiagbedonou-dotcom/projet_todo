package com.example.todo.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.todo.model.Task

/**
 * Base de données Room de l'application.
 * Elle contient une seule table : "tasks".
 */
@Database(entities = [Task::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    /** Point d'accès au DAO des tâches. */
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Retourne l'unique instance de la base (Singleton).
         * On utilise applicationContext pour éviter les fuites mémoire.
         */
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "todo-db"
                )
                    // Pour le TP : autorise les requêtes sur le thread principal
                    // (évite les coroutines/threads pour garder le code simple).
                    .allowMainThreadQueries()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
