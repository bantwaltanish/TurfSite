package com.example.myapplication.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE phoneNumber = :phone LIMIT 1")
    suspend fun getUserByPhone(phone: String): User?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: User)
}

@Dao
interface TurfDao {
    @Query("SELECT * FROM turfs")
    suspend fun getAllTurfs(): List<TurfEntity>

    @Query("SELECT * FROM turfs WHERE state = :state AND district = :district")
    suspend fun getTurfsByLocation(state: String, district: String): List<TurfEntity>

    @Insert
    suspend fun insertTurf(turf: TurfEntity)
}

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings")
    suspend fun getAllBookings(): List<Booking>

    @Insert
    suspend fun insertBooking(booking: Booking)
}

@Database(entities = [User::class, TurfEntity::class, Booking::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun turfDao(): TurfDao
    abstract fun bookingDao(): BookingDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "turf_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
