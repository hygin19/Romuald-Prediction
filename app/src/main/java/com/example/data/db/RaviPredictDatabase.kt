package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AviatorRound

@Database(entities = [AviatorRound::class], version = 1, exportSchema = false)
abstract class RaviPredictDatabase : RoomDatabase() {
    abstract fun aviatorRoundDao(): AviatorRoundDao

    companion object {
        @Volatile
        private var INSTANCE: RaviPredictDatabase? = null

        fun getDatabase(context: Context): RaviPredictDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RaviPredictDatabase::class.java,
                    "ravi_predict_database.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
