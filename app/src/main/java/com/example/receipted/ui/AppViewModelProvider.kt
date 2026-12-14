package com.example.receipted.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.receipted.ReceiptedApplication
import com.example.receipted.ui.expenses.AddEditExpenseViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            val app = this[AndroidViewModelFactory.APPLICATION_KEY] as ReceiptedApplication
            AddEditExpenseViewModel(
                this.createSavedStateHandle(),
                app.container.repository
            )
        }
    }
}
