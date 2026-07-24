package com.neverland.grindcore.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        SkillEntity::class,
        SubskillEntity::class,
        PracticeSessionEntity::class,
        ReminderEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class GrindCoreDatabase : RoomDatabase() {
    abstract fun dao(): GrindCoreDao
}
