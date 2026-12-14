package com.example.receipted.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.receipted.ReceiptedApplication
import com.example.receipted.ui.expenses.AddEditExpenseViewModel
import com.example.receipted.ui.expenses.ExpenseDetailsViewModel
import com.example.receipted.ui.expenses.ExpensesViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            val app = this[AndroidViewModelFactory.APPLICATION_KEY] as ReceiptedApplication
            AddEditExpenseViewModel(
                this.createSavedStateHandle(),
                app.container.repository
            )
        }
        initializer {
            val app = this[AndroidViewModelFactory.APPLICATION_KEY] as ReceiptedApplication
            ExpensesViewModel(app.container.repository)
        }
        initializer {
            val app = this[AndroidViewModelFactory.APPLICATION_KEY] as ReceiptedApplication
            ExpenseDetailsViewModel(
                this.createSavedStateHandle(),
                app.container.repository
            )
        }
    }
}
