package com.gymtracker.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.gymtracker.data.dao.RutinaDao
import com.gymtracker.data.dao.UsuarioDao
import com.gymtracker.data.model.Rutina
import com.gymtracker.data.model.Usuario
@Database(
    entities = [Usuario::class, Rutina::class],
    version = 1,
    exportSchema = false
)
abstract class GymDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun rutinaDao(): RutinaDao

    companion object {
        @Volatile
        private var INSTANCE: GymDatabase? = null

        fun getDatabase(context: Context): GymDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GymDatabase::class.java,
                    "gym_tracker_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}