package com.neverland.grindcore.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.neverland.grindcore.data.local.GrindCoreDao
import com.neverland.grindcore.data.local.GrindCoreDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    private val Migration1To2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE skills ADD COLUMN deletedAtEpochMs INTEGER")
        }
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): GrindCoreDatabase {
        return Room.databaseBuilder(context, GrindCoreDatabase::class.java, "grindcore.db")
            .addMigrations(Migration1To2)
            .fallbackToDestructiveMigration(false)
            .build()
    }

    @Provides
    fun provideDao(database: GrindCoreDatabase): GrindCoreDao = database.dao()
}
