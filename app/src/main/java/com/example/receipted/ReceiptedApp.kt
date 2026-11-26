package com.example.receipted

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.receipted.ui.expenses.AddEditExpenseScreen
import com.example.receipted.ui.expenses.ExpenseDetailsScreen
import com.example.receipted.ui.expenses.ExpensesScreen
import com.example.receipted.ui.home.HomeScreen
import com.example.receipted.ui.recurring.RecurringScreen
import com.example.receipted.ui.settings.SettingsScreen


enum class ReceiptedScreen {
    Home, Expenses, ExpenseDetails, AddEditExpense, Recurring, Settings
}

@Composable
fun ReceiptedApp(navController: NavHostController = rememberNavController()) {
    Scaffold { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ReceiptedScreen.Home.name,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ReceiptedScreen.Home.name) {
                HomeScreen(
                    onAddClick = { navController.navigate(ReceiptedScreen.AddEditExpense.name) },
                    onExpensesClick = { navController.navigate(ReceiptedScreen.Expenses.name) },
                    onExpenseDetailsClick = { navController.navigate(ReceiptedScreen.ExpenseDetails.name) },
                    onSettingsClick = { navController.navigate(ReceiptedScreen.Settings.name) }
                )
            }
            composable(ReceiptedScreen.Expenses.name) {
                ExpensesScreen(onBack = { navController.navigateUp() })
            }
            composable(ReceiptedScreen.AddEditExpense.name) {
                AddEditExpenseScreen(onCancel = { navController.navigateUp() })
            }
            composable(ReceiptedScreen.ExpenseDetails.name) {
                ExpenseDetailsScreen(
                    onBack = { navController.navigateUp() },
                    onAddEditExpenseClick = { navController.navigate(ReceiptedScreen.AddEditExpense.name) }
                )
            }
            composable(ReceiptedScreen.Recurring.name) {
                RecurringScreen(onBack = { navController.navigateUp() })
            }
            composable(ReceiptedScreen.Settings.name) {
                SettingsScreen(onBack = { navController.navigateUp() })
            }

        }
    }
}