package com.example.se.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.se.data.dao.LocationDao
import com.example.se.data.dao.UserDao
import com.example.se.data.model.LocationEntity
import com.example.se.data.model.User

@Database(entities = [LocationEntity::class, User::class], version = 5, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun locationDao(): LocationDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .fallbackToDestructiveMigration()
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE locations ADD COLUMN placeAddress TEXT DEFAULT '' NOT NULL")
                database.execSQL("ALTER TABLE locations ADD COLUMN placeBusinessStatus TEXT DEFAULT 'OPERATIONAL' NOT NULL")
                database.execSQL("ALTER TABLE locations ADD COLUMN placeId TEXT DEFAULT '' NOT NULL")
                database.execSQL("ALTER TABLE locations ADD COLUMN placeTypes TEXT DEFAULT '' NOT NULL")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE locations ADD COLUMN updatedBy TEXT NOT NULL DEFAULT 'System'")
            }
        }

        private val MIGRATION_3_4 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS users (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "username TEXT NOT NULL, " +
                            "email TEXT NOT NULL, " +
                            "password TEXT NOT NULL)"
                )
            }
        }
    }
}