package com.example.expense_tracker.data.repository

import com.example.expense_tracker.data.local.ExpenseDao
import com.example.expense_tracker.data.local.ExpenseEntity
import com.example.expense_tracker.model.Expense
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Room-backed implementation. Owns the DAO so the ViewModel never touches Room
 * directly, and maps between the persistence entity and the domain model at this
 * boundary. If currency conversion were added, the Retrofit service would be
 * injected here too and merged into these flows.
 */
class ExpenseRepositoryImpl @Inject constructor(
    private val dao: ExpenseDao,
) : ExpenseRepository {

    override fun observeExpenses(): Flow<List<Expense>> =
        dao.observeExpenses().map { entities -> entities.map(ExpenseEntity::toDomain) }

    override suspend fun addExpense(expense: Expense) = dao.upsert(expense.toEntity())

    // upsert replaces the row with the matching id, so editing reuses the same path.
    override suspend fun updateExpense(expense: Expense) = dao.upsert(expense.toEntity())

    override suspend fun deleteExpense(expense: Expense) = dao.delete(expense.toEntity())
}

private fun ExpenseEntity.toDomain() = Expense(id, amount, category, note, timestamp)

private fun Expense.toEntity() = ExpenseEntity(id, amount, category, note, timestamp)
