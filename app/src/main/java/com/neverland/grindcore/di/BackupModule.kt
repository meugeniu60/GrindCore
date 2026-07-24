package com.neverland.grindcore.di

import com.neverland.grindcore.backup.BackupRepository
import com.neverland.grindcore.backup.OfflineBackupRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BackupModule {
    @Binds
    @Singleton
    abstract fun bindBackupRepository(repository: OfflineBackupRepository): BackupRepository
}
