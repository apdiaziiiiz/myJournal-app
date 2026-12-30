package com.example.myjournal.di

import android.content.Context
import androidx.room.Room
import com.example.myjournal.data.local.AppDatabase
import com.example.myjournal.data.local.dao.JournalDao
import com.example.myjournal.data.local.dao.SpecialMemoryDao
import com.example.myjournal.data.repository.JournalRepositoryImpl
import com.example.myjournal.data.repository.SpecialMemoryRepositoryImpl
import com.example.myjournal.data.repository.UserPreferencesRepositoryImpl
import com.example.myjournal.domain.repository.JournalRepository
import com.example.myjournal.domain.repository.SpecialMemoryRepository
import com.example.myjournal.domain.repository.UserPreferencesRepository
import com.example.myjournal.domain.usecase.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()
    }

    @Provides
    @Singleton
    fun provideJournalDao(db: AppDatabase): JournalDao {
        return db.journalDao
    }

    @Provides
    @Singleton
    fun provideSpecialMemoryDao(db: AppDatabase): SpecialMemoryDao {
        return db.specialMemoryDao
    }

    @Provides
    @Singleton
    fun provideJournalRepository(dao: JournalDao): JournalRepository {
        return JournalRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideSpecialMemoryRepository(dao: SpecialMemoryDao): SpecialMemoryRepository {
        return SpecialMemoryRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideSpecialMemoryUseCases(
        repository: SpecialMemoryRepository
    ): SpecialMemoryUseCases {
        return SpecialMemoryUseCases(
            getMemories = GetSpecialMemoriesUseCase(repository),
            getMemoryById = GetSpecialMemoryByIdUseCase(repository),
            saveMemory = SaveSpecialMemoryUseCase(repository),
            deleteMemory = DeleteSpecialMemoryUseCase(repository),
            toggleFavorite = ToggleSpecialMemoryFavoriteUseCase(repository),
            categories = ManageSpecialMemoryCategoriesUseCase(repository)
        )
    }

    @Provides
    @Singleton
    fun provideUserPreferencesRepository(
        @ApplicationContext context: Context
    ): UserPreferencesRepository {
        return UserPreferencesRepositoryImpl(context)
    }

    @Provides
    @Singleton
    fun provideJournalUseCases(
        repository: JournalRepository,
        getInsightsUseCase: GetInsightsUseCase,
        getHomeDashboardUseCase: GetHomeDashboardUseCase,
        getCalendarMonthUseCase: GetCalendarMonthUseCase,
        getHistoryEntriesUseCase: GetHistoryEntriesUseCase
    ): JournalUseCases {
        return JournalUseCases(
            getEntries = GetEntriesUseCase(repository),
            getEntryById = GetEntryByIdUseCase(repository),
            saveEntry = SaveJournalEntryUseCase(repository),
            deleteEntry = DeleteJournalEntryUseCase(repository),
            toggleFavorite = ToggleFavoriteUseCase(repository),
            getInsights = getInsightsUseCase,
            getHomeDashboard = getHomeDashboardUseCase,
            getCalendarMonth = getCalendarMonthUseCase,
            getHistoryEntries = getHistoryEntriesUseCase
        )
    }
}
