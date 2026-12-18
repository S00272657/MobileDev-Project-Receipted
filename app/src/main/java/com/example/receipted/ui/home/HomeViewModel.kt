package com.example.receipted.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.receipted.data.Category
import com.example.receipted.data.Expense
import com.example.receipted.data.ReceiptPhoto
import com.example.receipted.data.ReceiptedRepository
import com.example.receipted.data.RecurringPayment
import com.example.receipted.data.RecurringType
import com.example.receipted.logic.BudgetCalculator
import com.example.receipted.logic.ExpenseValidator
import com.example.receipted.logic.StatusCalculator
import com.example.receipted.logic.WarrantyStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

// one category's bar on the dashboard
data class CategoryBudget(
    val categoryId: Int,
    val name: String,
    val colourIndex: Int,
    val spentCents: Int,
    val budgetCents: Int
)

// what a "coming up" row is, so the screen can show the right icon
enum class ComingUpKind { Bill, Subscription, Trial, Warranty }

// one row in the "coming up" card
data class ComingUpItem(
    val title: String,           // e.g. "Electricity"
    val detail: String,          // e.g. "Bill · €85.00" or "Warranty ends"
    val date: LocalDate,
    val id: Int,
    val isRecurring: Boolean,    // true = opens the bill, false = opens the expense
    val kind: ComingUpKind
)

data class HomeUiState(
    val month: YearMonth = YearMonth.now(),
    val spentCents: Int = 0,
    val budgetCents: Int = 0,
    val budgets: List<CategoryBudget> = emptyList(),
    val comingUp: List<ComingUpItem> = emptyList(),
    val recentReceipts: List<RecentReceipt> = emptyList()
)
// one thumbnail in the "Recent receipts" row
data class RecentReceipt(
    val expenseId: Int,
    val photoPath: String,
    val amountCents: Int
)

class HomeViewModel(repository: ReceiptedRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // latest copy of each table; the dashboard is worked out from these
    private var allExpenses: List<Expense> = emptyList()
    private var allCategories: List<Category> = emptyList()
    private var allRecurring: List<RecurringPayment> = emptyList()
    private var recentPhotos: List<ReceiptPhoto> = emptyList()

    init {
        viewModelScope.launch {
            repository.getAllExpenses().collect { expenses ->
                allExpenses = expenses
                refresh()
            }
        }
        viewModelScope.launch {
            repository.getAllCategories().collect { categories ->
                allCategories = categories
                refresh()
            }
        }
        viewModelScope.launch {
            repository.getAllRecurring().collect { payments ->
                allRecurring = payments
                refresh()
            }
        }
        viewModelScope.launch {
            repository.getRecentPhotos(5).collect { photos ->
                recentPhotos = photos
                refresh()
            }
        }
    }

    // rebuild everything on the dashboard from the three lists
    private fun refresh() {
        val today = LocalDate.now()
        val thisMonth = YearMonth.from(today)

        // only this months expenses count towards the budgets
        val monthExpenses = allExpenses.filter { YearMonth.from(LocalDate.ofEpochDay(it.date)) == thisMonth }
        val totals = BudgetCalculator.totalsByCategory(monthExpenses)
        // here we map categories into categoryBudget objects. most data copies straight across except spend totals
        val budgets = allCategories.map { category ->
            CategoryBudget(
                categoryId = category.id,
                name = category.name,
                colourIndex = category.colourIndex,
                spentCents = totals[category.id] ?: 0,
                budgetCents = category.monthlyBudgetCents
            )
        }
        // recent receipts: each photo with its expense's amount
        val expensesById = allExpenses.associateBy { it.id }
        val recentReceipts = recentPhotos.map { photo ->
            RecentReceipt(
                expenseId = photo.expenseId,
                photoPath = photo.filePath,
                amountCents = expensesById[photo.expenseId]?.amountCents ?: 0
            )
        }

        _uiState.update {
            it.copy(
                month = thisMonth,
                spentCents = monthExpenses.sumOf { expense -> expense.amountCents },
                budgetCents = allCategories.sumOf { category -> category.monthlyBudgetCents },
                budgets = budgets,
                comingUp = buildComingUp(today),
                recentReceipts = recentReceipts,
            )
        }
    }

    // trials ending this week, the next 3 bills or subscriptions due, and warranties ending this month, soonest first
    private fun buildComingUp(today: LocalDate): List<ComingUpItem> {
        val items = mutableListOf<ComingUpItem>()

        // free trials ending in the next 7 days, remembering which ones so they don't show twice
        val trialIds = mutableListOf<Int>()
        for (payment in allRecurring) {
            if (payment.trialEndDate != null) {
                val trialEnd = LocalDate.ofEpochDay(payment.trialEndDate)
                if (!trialEnd.isBefore(today) && !trialEnd.isAfter(today.plusDays(7))) {
                    items.add(
                        ComingUpItem(payment.name, "Free trial ends", trialEnd, payment.id, isRecurring = true, kind = ComingUpKind.Trial)
                    )
                    trialIds.add(payment.id)
                }
            }
        }

        // the next 3 bills or subscriptions due, skipping any already shown as a trial ending
        val nextThree = allRecurring
            .filter { it.id !in trialIds }
            .sortedBy { it.nextDueDate }
            .take(3)
        for (payment in nextThree) {
            val typeName = if (payment.type == RecurringType.Bill) "Bill" else "Subscription"
            items.add(
                ComingUpItem(
                    title = payment.name,
                    detail = "$typeName · €${ExpenseValidator.centsToText(payment.amountCents)}",
                    date = LocalDate.ofEpochDay(payment.nextDueDate),
                    id = payment.id,
                    isRecurring = true,
                    kind = if (payment.type == RecurringType.Bill) ComingUpKind.Bill else ComingUpKind.Subscription
                )
            )
        }

        // warranties ending in the next 30 days
        for (expense in allExpenses) {
            if (expense.warrantyEndDate != null) {
                val warrantyEnd = LocalDate.ofEpochDay(expense.warrantyEndDate)
                if (StatusCalculator.warrantyStatus(warrantyEnd, today) == WarrantyStatus.EndingSoon) {
                    items.add(
                        ComingUpItem(expense.title, "Warranty ends", warrantyEnd, expense.id, isRecurring = false, kind = ComingUpKind.Warranty)
                    )
                }
            }
        }

        return items.sortedBy { it.date }
    }
}