package com.rhythm.rhythm

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase


@Database(entities = [RhythmDO::class, Beat::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun rhythmRepository(): RhythmRepository

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "rhythm.db"
                ).addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        db.execSQL("INSERT INTO rhythm (id, name) VALUES (1, '示例节奏')")
                        db.execSQL("INSERT INTO beat (rhythm_id, name, duration) VALUES (?, ?, ?)",
                            arrayOf<Any>(1L, "高强度运动", 60))
                        db.execSQL("INSERT INTO beat (rhythm_id, name, duration) VALUES (?, ?, ?)",
                            arrayOf<Any>(1L, "休息", 30))
                        db.execSQL("INSERT INTO beat (rhythm_id, name, duration) VALUES (?, ?, ?)",
                            arrayOf<Any>(1L, "中等强度运动", 45))
                        db.execSQL("INSERT INTO beat (rhythm_id, name, duration) VALUES (?, ?, ?)",
                            arrayOf<Any>(1L, "休息", 30))
                    }
                }).build().also { INSTANCE = it }
            }

    }
}
