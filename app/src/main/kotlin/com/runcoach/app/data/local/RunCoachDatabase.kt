package com.runcoach.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.runcoach.app.data.local.dao.WorkoutDao
import com.runcoach.app.data.local.entity.WorkoutEntity

@Database(entities = [WorkoutEntity::class], version = 1, exportSchema = true)
abstract class RunCoachDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao

    companion object {
        fun create(context: Context): RunCoachDatabase =
            Room.databaseBuilder(context, RunCoachDatabase::class.java, "runcoach.db").build()
    }
}
