package com.example.receipted.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.receipted.ReceiptedScreen

private data class BottomTab(
    val screen: ReceiptedScreen,
    val label: String,
    val icon: ImageVector
)

private val tabs = listOf(
    BottomTab(ReceiptedScreen.Home, "Home", Icons.Filled.Home),
    BottomTab(ReceiptedScreen.Expenses, "Expenses", Icons.AutoMirrored.Filled.List),
    BottomTab(ReceiptedScreen.Recurring, "Bills", Icons.Filled.DateRange)
)

@Composable
fun ReceiptedBottomBar(
    currentRoute: String?,
    onTabClick: (ReceiptedScreen) -> Unit
) {
    NavigationBar { //mat 3 bottom bar
        // Make one tab for each entry in the tabs list above
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = currentRoute == tab.screen.name, //highlight if selected
                onClick = { onTabClick(tab.screen) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(tab.label) },
                modifier = Modifier.testTag("tab_${tab.label}")   // so ui tests can find each tab
            )
        }
    }
}

// the same three tabs as a rail down the left side, used in landscape where height is short
@Composable
fun ReceiptedNavRail(
    currentRoute: String?,
    onTabClick: (ReceiptedScreen) -> Unit
) {
    // 64dp wide instead of the default 80dp, so the icons sit a little further left and the screen gets more room.
    NavigationRail(
        modifier = Modifier.width(64.dp),
        windowInsets = WindowInsets(0, 0, 0, 0)
    ) {
        // small gap so the first tab isn't right up against the top bar
        Spacer(modifier = Modifier.height(8.dp))
        tabs.forEach { tab ->
            NavigationRailItem(
                selected = currentRoute == tab.screen.name,
                onClick = { onTabClick(tab.screen) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(tab.label) }
            )
        }
    }
}