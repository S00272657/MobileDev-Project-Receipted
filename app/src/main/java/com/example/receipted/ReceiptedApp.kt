package com.example.receipted

import android.Manifest
import android.content.res.Configuration
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.receipted.ui.components.ReceiptedBottomBar
import com.example.receipted.ui.components.ReceiptedNavRail
import com.example.receipted.ui.components.ReceiptedTopBar
import com.example.receipted.ui.expenses.AddEditExpenseScreen
import com.example.receipted.ui.expenses.ExpenseDetailsScreen
import com.example.receipted.ui.expenses.ExpensesScreen
import com.example.receipted.ui.home.HomeScreen
import com.example.receipted.ui.recurring.AddEditRecurringScreen
import com.example.receipted.ui.recurring.RecurringScreen
import com.example.receipted.ui.scan.ScanScreen
import com.example.receipted.ui.scan.scanBackground
import com.example.receipted.ui.settings.SettingsScreen
import com.example.receipted.work.ReminderNotifications

// Every screen in the app, the title is shown in the top bar.
enum class ReceiptedScreen(val title: String) {
    Home("Receipted"),
    Expenses("Expenses"),
    ExpenseDetails("Expense"),
    AddExpense("Add expense"),
    EditExpense("Edit expense"),
    Recurring("Bills & Subscriptions"),
    AddRecurring("Add recurring payment"),
    EditRecurring("Edit recurring payment"),
    Scan("Scan receipt"),
    Settings("Settings")
}

// the bottom bar only shows on these three screens.
private val bottomBarScreens = setOf(
    ReceiptedScreen.Home, ReceiptedScreen.Expenses, ReceiptedScreen.Recurring
)

@Composable
fun ReceiptedApp(navController: NavHostController = rememberNavController()) {
    // work out which screen is showing. routes with an id look like "ExpenseDetails/{expenseId}"
    // so cut everything after the / to get the enum name back.
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentScreen = ReceiptedScreen.valueOf(
        backStackEntry?.destination?.route?.substringBefore("/") ?: ReceiptedScreen.Home.name
    )
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    // landscape gets a side rail instead of the bottom bar, so the screen isn't squashed top to bottom
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val showTabs = currentScreen in bottomBarScreens
    // what tapping a tab does, used by both the bottom bar and the rail
    fun goToTab(screen: ReceiptedScreen) {
        // go back to home first so tabs don't pile up on the back stack
        navController.popBackStack(ReceiptedScreen.Home.name, inclusive = false)
        // if home wasn't picked, navigate to what was picked
        if (screen != ReceiptedScreen.Home) navController.navigate(screen.name)
    }

    // ask to allow notifications when the app opens (only android 13+ asks, older versions allow them anyway)
    val context = LocalContext.current
    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (!ReminderNotifications.hasPermission(context)) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val onScan = currentScreen == ReceiptedScreen.Scan

    Scaffold(
        // the scan screen is dark all over, including the edges around the camera
        containerColor = if (onScan) scanBackground else MaterialTheme.colorScheme.background,
        contentColor = if (onScan) Color.White else MaterialTheme.colorScheme.onBackground,
        topBar = {
            ReceiptedTopBar(
                title = currentScreen.title,
                canNavigateBack = currentScreen !in bottomBarScreens,
                showSettings = currentScreen == ReceiptedScreen.Home,
                onBack = { backDispatcher?.onBackPressed() },
                onSettingsClick = { navController.navigate(ReceiptedScreen.Settings.name) }
            )
        },
        bottomBar = {
            // bottom bar only in portrait, and only on home/expenses/bills
            if (showTabs && !isLandscape) {
                ReceiptedBottomBar(
                    currentRoute = currentScreen.name,
                    onTabClick = { screen -> goToTab(screen) }
                )
            }
        }
    ) { innerPadding ->
        Row(modifier = Modifier.padding(innerPadding)) {
            // rail on the left in landscape
            if (showTabs && isLandscape) {
                ReceiptedNavRail(
                    currentRoute = currentScreen.name,
                    onTabClick = { screen -> goToTab(screen) }
                )
            }
            NavHost(
                navController = navController,
                startDestination = ReceiptedScreen.Home.name,
                modifier = Modifier.weight(1f)
            ) {
                //HOME
                composable(ReceiptedScreen.Home.name) {
                    HomeScreen(
                        onAddClick = { navController.navigate(ReceiptedScreen.AddExpense.name) },
                        onCategoryClick = { id -> navController.navigate("${ReceiptedScreen.Expenses.name}/$id") },
                        onExpenseClick = { id -> navController.navigate("${ReceiptedScreen.ExpenseDetails.name}/$id") },
                        onRecurringClick = { id -> navController.navigate("${ReceiptedScreen.EditRecurring.name}/$id") }
                    )
                }
                //EXPENSES
                composable(ReceiptedScreen.Expenses.name) {
                    ExpensesScreen(
                        onAddClick = { navController.navigate(ReceiptedScreen.AddExpense.name) },
                        onExpenseClick = { id -> navController.navigate("${ReceiptedScreen.ExpenseDetails.name}/$id") }
                    )
                }
                // EXPENSES: opened from a dashboard bar, filtered to one category
                composable(
                    route = "${ReceiptedScreen.Expenses.name}/{categoryId}",
                    arguments = listOf(navArgument("categoryId") { type = NavType.IntType })
                ) {
                    ExpensesScreen(
                        onAddClick = { navController.navigate(ReceiptedScreen.AddExpense.name) },
                        onExpenseClick = { id -> navController.navigate("${ReceiptedScreen.ExpenseDetails.name}/$id") }
                    )
                }
                // EXPENSE DETAILS
                composable(
                    route = "${ReceiptedScreen.ExpenseDetails.name}/{expenseId}",
                    arguments = listOf(navArgument("expenseId") { type = NavType.IntType })
                ) { entry ->
                    val expenseId = entry.arguments?.getInt("expenseId") ?: 0
                    ExpenseDetailsScreen(
                        onEditClick = { navController.navigate("${ReceiptedScreen.EditExpense.name}/$expenseId") },
                        onDeleted = { navController.navigateUp() }
                    )
                }
                // ADD/EDIT EXPENSE: add and edit use the same screen: no id means "add", an id means "edit".
                composable(ReceiptedScreen.AddExpense.name) { entry ->
                    AddEditExpenseScreen(
                        photoResult = entry.savedStateHandle,
                        onScanClick = { navController.navigate(ReceiptedScreen.Scan.name) },
                        onDone = { navController.navigateUp() }
                    )
                }
                composable(
                    route = "${ReceiptedScreen.EditExpense.name}/{expenseId}",
                    arguments = listOf(navArgument("expenseId") { type = NavType.IntType })
                ) { entry ->
                    AddEditExpenseScreen(
                        photoResult = entry.savedStateHandle,
                        onScanClick = { navController.navigate(ReceiptedScreen.Scan.name) },
                        onDone = { navController.navigateUp() }
                    )
                }
                // RECURRING
                composable(ReceiptedScreen.Recurring.name) {
                    RecurringScreen(
                        onAddClick = { navController.navigate(ReceiptedScreen.AddRecurring.name) },
                        onItemClick = { id -> navController.navigate("${ReceiptedScreen.EditRecurring.name}/$id") }
                    )
                }
                composable(ReceiptedScreen.AddRecurring.name) {
                    AddEditRecurringScreen(onDone = { navController.navigateUp() })
                }
                composable(
                    route = "${ReceiptedScreen.EditRecurring.name}/{recurringId}",
                    arguments = listOf(navArgument("recurringId") { type = NavType.IntType })
                ) {
                    AddEditRecurringScreen(
                        onDone = { navController.navigateUp() }
                    )
                }
                // SCAN RECEIPT
                composable(ReceiptedScreen.Scan.name) {
                    ScanScreen(onPhotoUsed = { path ->
                        // hand the photo's path to the form underneath, then go back to it
                        navController.previousBackStackEntry?.savedStateHandle?.set(
                            "photoPath",
                            path
                        )
                        navController.navigateUp()
                    })
                }
                composable(ReceiptedScreen.Settings.name) {
                    SettingsScreen()
                }
            }
        }
    }
}
