package com.bendahara.pondok.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.bendahara.pondok.data.dao.TransaksiDao
import com.bendahara.pondok.data.entity.Transaksi

@Database(
    entities = [Transaksi::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transaksiDao(): TransaksiDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "bendahara_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
