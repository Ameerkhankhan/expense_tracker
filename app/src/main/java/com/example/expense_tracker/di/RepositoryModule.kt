package com.example.expense_tracker.di

import com.example.expense_tracker.data.preferences.SettingsRepository
import com.example.expense_tracker.data.preferences.SettingsRepositoryImpl
import com.example.expense_tracker.data.repository.ExpenseRepository
import com.example.expense_tracker.data.repository.ExpenseRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Binds repository interfaces to their implementations. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindExpenseRepository(impl: ExpenseRepositoryImpl): ExpenseRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
