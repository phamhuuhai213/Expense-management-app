package com.example.a23iteb030.Screen.Home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import com.example.a23iteb030.Screen.Reusing.SelectableTab
import java.time.LocalDate
import com.example.a23iteb030.ViewModel.ExpenseViewModel

@Composable
fun MonthSwitcher(viewModel: ExpenseViewModel, userID: String) {
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    val selectedYear by viewModel.selectedYear.collectAsState()
    val current = LocalDate.now()

    val isCurrentMonth = selectedMonth == current.monthValue && selectedYear == current.year

    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SelectableTab(
            label = "Tháng trước",
            isSelected = false,
            onClick = {
                viewModel.goToPreviousMonth(userID)
                viewModel.loadExpenseByMonth(userID)
            }
        )

        SelectableTab(
            label = "Tháng này",
            isSelected = isCurrentMonth,
            onClick = {
                viewModel.setCurrentMonth()
                viewModel.loadExpenseByMonth(userID)
            }
        )

        SelectableTab(
            label = "Tháng sau",
            isSelected = false,
            onClick = {
                viewModel.goToNextMonth(userID)
                viewModel.loadExpenseByMonth(userID)
            }
        )
    }
}
