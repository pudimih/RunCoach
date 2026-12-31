package com.runcoach.app.data.local

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.runcoach.app.data.local.dao.WorkoutDao
import com.runcoach.app.data.local.entity.WorkoutEntity
import com.runcoach.app.data.local.entity.WorkoutStepEntity

@Database(
    entities = [WorkoutEntity::class, WorkoutStepEntity::class],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
    exportSchema = true,
)
abstract class RunCoachDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao

    companion object {
        fun create(context: Context): RunCoachDatabase =
            Room.databaseBuilder(context, RunCoachDatabase::class.java, "runcoach.db").build()
    }
}
