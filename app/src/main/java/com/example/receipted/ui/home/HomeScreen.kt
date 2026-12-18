package com.example.receipted.ui.home

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.receipted.R
import com.example.receipted.logic.BudgetCalculator
import com.example.receipted.logic.ExpenseValidator
import com.example.receipted.logic.StatusCalculator
import com.example.receipted.ui.AppViewModelProvider
import com.example.receipted.ui.components.PhotoThumbnail
import com.example.receipted.ui.theme.amberColour
import com.example.receipted.ui.theme.categoryColor
import com.example.receipted.ui.theme.dueColour
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val monthNameFormat = DateTimeFormatter.ofPattern("MMMM")

@Composable
fun HomeScreen(
    onAddClick: () -> Unit,
    onCategoryClick: (Int) -> Unit,
    onExpenseClick: (Int) -> Unit,
    onRecurringClick: (Int) -> Unit,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val today = LocalDate.now()

    // landscape splits the screen into two columns, like the landscape wireframe
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Box(modifier = Modifier.fillMaxSize()) {
        if (isLandscape) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // left: recent receipts and this month's total
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(top = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    RecentReceiptsSection(uiState.recentReceipts, onAddClick, onExpenseClick)
                    MonthCard(uiState)
                    ComingUpSection(uiState.comingUp, today, onRecurringClick, onExpenseClick)

                }
                // right: budgets and coming up
                Column(
                    modifier = Modifier
                        .weight(1.2f)
                        .verticalScroll(rememberScrollState())
                        .padding(top = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    BudgetsSection(uiState.budgets, onCategoryClick)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),   // top gap so the first item isn't stuck to the top bar
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                RecentReceiptsSection(uiState.recentReceipts, onAddClick, onExpenseClick)
                MonthCard(uiState)
                BudgetsSection(uiState.budgets, onCategoryClick)
                ComingUpSection(uiState.comingUp, today, onRecurringClick, onExpenseClick)
            }
        }

        FloatingActionButton(
            onClick = onAddClick,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add expense")
        }
    }
}

// recent receipt photos (tap one to open its expense), or a card pointing to scanning if there are none
@Composable
private fun RecentReceiptsSection(receipts: List<RecentReceipt>, onAddClick: () -> Unit, onExpenseClick: (Int) -> Unit) {
    Text("Recent receipts", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
    if (receipts.isEmpty()) {
        // no photos yet: a small card that points to the feature, tap it to add an expense
        Card(onClick = onAddClick, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    painterResource(R.drawable.ic_receipt),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    "No receipts yet. Tap to add an expense and scan its receipt.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (receipt in receipts) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    PhotoThumbnail(
                        path = receipt.photoPath,
                        modifier = Modifier.size(width = 72.dp, height = 80.dp),
                        onClick = { onExpenseClick(receipt.expenseId) }
                    )
                    Text(
                        "€" + ExpenseValidator.centsToText(receipt.amountCents),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// this month's spending against the total of all budgets
@Composable
private fun MonthCard(uiState: HomeUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "${uiState.month.format(monthNameFormat)} · spent so far",
                style = MaterialTheme.typography.labelMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "€" + ExpenseValidator.centsToText(uiState.spentCents),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.alignByBaseline()
                )
                Text(
                    text = "of €${uiState.budgetCents / 100} budget",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.alignByBaseline()
                )
            }
        }
    }
}

// heading and one bar per category
@Composable
private fun BudgetsSection(budgets: List<CategoryBudget>, onCategoryClick: (Int) -> Unit) {
    Text("Budgets", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
    for (budget in budgets) {
        BudgetBar(budget = budget, onClick = { onCategoryClick(budget.categoryId) })
    }
}

// heading and the bills, trials and warranties coming up
@Composable
private fun ComingUpSection(items: List<ComingUpItem>, today: LocalDate, onRecurringClick: (Int) -> Unit, onExpenseClick: (Int) -> Unit) {
    Text("Coming up", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
    if (items.isEmpty()) {
        Text(
            "Nothing due soon.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    for (item in items) {
        ComingUpRow(
            item = item,
            today = today,
            onClick = {
                if (item.isRecurring) onRecurringClick(item.id) else onExpenseClick(item.id)
            }
        )
    }
}

// one category: name, "€195 of €250", percentage, and a bar that fills up
@Composable
private fun BudgetBar(budget: CategoryBudget, onClick: () -> Unit) {
    val percent = BudgetCalculator.percentUsed(budget.spentCents, budget.budgetCents)
    val isOver = BudgetCalculator.isOverBudget(budget.spentCents, budget.budgetCents)

    // primary colour normally, amber from 80%, red when over budget
    val barColour = when {
        isOver -> MaterialTheme.colorScheme.error
        percent >= 80 -> amberColour
        else -> MaterialTheme.colorScheme.primary
    }
    val percentText = if (isOver) "$percent% · Over" else "$percent%"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(categoryColor(budget.colourIndex))
            )
            Text(budget.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text(
                text = "€${budget.spentCents / 100} of €${budget.budgetCents / 100}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(percentText, style = MaterialTheme.typography.labelLarge, color = barColour)
        }
        LinearProgressIndicator(
            progress = { minOf(percent, 100) / 100f },     // the bar stops at full, even when over
            color = barColour,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// one "coming up" row: name, what it is, and when
@Composable
private fun ComingUpRow(item: ComingUpItem, today: LocalDate, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ComingUpIcon(item.kind)
        Column(modifier = Modifier.weight(1f)) {
            Text(item.title, style = MaterialTheme.typography.bodyLarge)
            Text(
                item.detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        // red when overdue, amber when due in the next 3 days, grey otherwise
        Text(
            StatusCalculator.inDaysText(item.date, today),
            style = MaterialTheme.typography.labelLarge,
            color = dueColour(item.date, today)
        )
    }
}

// small round icon so you can tell what each coming up row is at a glance
@Composable
private fun ComingUpIcon(kind: ComingUpKind) {
    val icon = when (kind) {
        ComingUpKind.Bill -> Icons.Filled.DateRange
        ComingUpKind.Subscription -> Icons.Filled.Refresh
        ComingUpKind.Trial -> Icons.Filled.Notifications
        ComingUpKind.Warranty -> Icons.Filled.CheckCircle
    }
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(18.dp)
        )
    }
}
