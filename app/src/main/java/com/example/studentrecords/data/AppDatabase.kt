package com.example.studentrecords.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Student::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studentDao(): StudentDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "student_records.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Runs only once, when the database file is first created
                            CoroutineScope(Dispatchers.IO).launch {
                                val dao = INSTANCE?.studentDao() ?: return@launch
                                dao.insert(Student(name = "Maria Santos", course = "BSIT", yearLevel = 1))
                                dao.insert(Student(name = "Juan Dela Cruz", course = "BSIT", yearLevel = 2))
                                dao.insert(Student(name = "Ana Reyes", course = "BSCS", yearLevel = 3))
                                dao.insert(Student(name = "Pedro Garcia", course = "BSED", yearLevel = 4))
                                dao.insert(Student(name = "Liza Mendoza", course = "BSBA", yearLevel = 2))
                            }
                        }
                    })
                    .build().also { INSTANCE = it }
            }
    }
}