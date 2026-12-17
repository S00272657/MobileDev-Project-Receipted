package com.example.receipted.ui.recurring

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.receipted.data.RecurringPayment
import com.example.receipted.data.RecurringType
import com.example.receipted.logic.ExpenseValidator
import com.example.receipted.logic.StatusCalculator
import com.example.receipted.ui.AppViewModelProvider
import java.time.LocalDate
import com.example.receipted.ui.theme.dueColour

@Composable
fun RecurringScreen(
    onAddClick: () -> Unit,
    onItemClick: (Int) -> Unit,
    viewModel: RecurringViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val today = LocalDate.now()
    val billsTabSelected = uiState.selectedType == RecurringType.Bill

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Total cost per month, across bills and subscriptions
            Card(modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Recurring costs", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "€" + ExpenseValidator.centsToText(uiState.monthlyTotalCents),
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.alignByBaseline()
                        )
                        Text(
                            text = "per month",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.alignByBaseline()
                        )
                    }
                }
            }

            // bills / subscriptions tabs
            PrimaryTabRow(selectedTabIndex = if (billsTabSelected) 0 else 1) {
                Tab(
                    selected = billsTabSelected,
                    onClick = { viewModel.selectType(RecurringType.Bill) },
                    text = { Text("Bills (${uiState.billCount})") }
                )
                Tab(
                    selected = !billsTabSelected,
                    onClick = { viewModel.selectType(RecurringType.Subscription) },
                    text = { Text("Subscriptions (${uiState.subscriptionCount})") }
                )
            }

            if (uiState.items.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (billsTabSelected) "No bills yet. Tap + to add one." else "No subscriptions yet. Tap + to add one.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp)) {
                    items(uiState.items) { payment ->
                        RecurringRow(payment = payment, today = today, onClick = { onItemClick(payment.id) }, onMarkPaid = { viewModel.markAsPaid(payment) })
                        HorizontalDivider()
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add recurring payment")
        }
    }
}

// one bill or subscription: name, "€10.99 · Monthly · Due in 5 days", and a trial chip if it's on a free trial
@Composable
private fun RecurringRow(payment: RecurringPayment, today: LocalDate, onClick: () -> Unit, onMarkPaid: () -> Unit) {
    val dueDate = LocalDate.ofEpochDay(payment.nextDueDate)
    val trialEnd = if (payment.trialEndDate != null) LocalDate.ofEpochDay(payment.trialEndDate) else null
    val trialText = StatusCalculator.trialText(trialEnd, today)

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable { onClick() }
        ) {
            Text(payment.name, style = MaterialTheme.typography.bodyLarge)
            // amount and cycle in grey, then when it's due: red if overdue, amber if due in the next 3 days
            Row {
                Text(
                    text = "€${ExpenseValidator.centsToText(payment.amountCents)} · ${payment.cycle.name} · ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = StatusCalculator.dueText(dueDate, today),
                    style = MaterialTheme.typography.bodySmall,
                    color = dueColour(dueDate, today)
                )
            }
            if (trialText != null) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = trialText,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
        OutlinedButton(onClick = { onMarkPaid() }) {
            Text("Mark as paid")
        }
    }
}