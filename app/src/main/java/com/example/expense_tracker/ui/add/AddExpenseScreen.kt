package com.example.expense_tracker.ui.add

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.expense_tracker.ui.list.ExpenseViewModel
import com.example.expense_tracker.ui.theme.LocalAppGradient

/**
 * Add/edit-expense form. Local field state is hoisted no further than this screen;
 * the only thing that crosses the layer boundary is the [ExpenseViewModel.addExpense]
 * / [ExpenseViewModel.updateExpense] call, which the screen fires and then navigates
 * back via [onDone].
 *
 * When [editId] is non-null the form is prefilled from the matching expense and saving
 * updates that row instead of creating a new one.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    viewModel: ExpenseViewModel,
    onDone: () -> Unit,
    editId: Long? = null,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val editing = editId?.let { viewModel.expenseById(it) }

    var amount by remember(editing?.id) { mutableStateOf(editing?.amount?.toString() ?: "") }
    var category by remember(editing?.id) { mutableStateOf(editing?.category ?: "") }
    var note by remember(editing?.id) { mutableStateOf(editing?.note ?: "") }

    val parsedAmount = amount.toDoubleOrNull()
    val isValid = parsedAmount != null && parsedAmount > 0 && category.isNotBlank()

    Scaffold(
        modifier = Modifier.background(LocalAppGradient.current),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = {
                    Text(
                        if (editing != null) "Edit expense" else "Add expense",
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Amount") },
                prefix = { Text(state.currency.symbol) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Category") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = {
                    val value = parsedAmount ?: return@Button
                    if (editing != null) {
                        viewModel.updateExpense(
                            id = editing.id,
                            amount = value,
                            category = category.trim(),
                            note = note.trim(),
                        )
                    } else {
                        viewModel.addExpense(
                            amount = value,
                            category = category.trim(),
                            note = note.trim(),
                        )
                    }
                    onDone()
                },
                enabled = isValid,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (editing != null) "Update" else "Save")
            }
        }
    }
}
