package com.example.calendarui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import com.example.a23iteb030.Navigation.BottomNavigationBar
import java.time.LocalDate
import java.time.Month

// ---------- DATA MÔ PHỎNG ----------
data class Transaction(
    val id: Int,
    val name: String,
    val amount: Int,
    val icon: ImageVector,
    val date: LocalDate = LocalDate.now()
)

// ---------- MÀN HÌNH CHÍNH ----------
@Composable
fun CalendarScreen(
    navController: NavController,
    viewModel: ViewModel
) {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var currentMonth by remember { mutableStateOf(LocalDate.now().month) }

    val mockTransactions = listOf(
        Transaction(1, "Lương", 5000000, Icons.Default.AttachMoney),
        Transaction(2, "Ăn trưa", -50000, Icons.Default.Restaurant),
        Transaction(3, "Mua sắm", -120000, Icons.Default.ShoppingCart)
    )

    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = navController, viewModel = viewModel)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            CalendarHeader(currentMonth) { next ->
                currentMonth = if (next) currentMonth.plus(1) else currentMonth.minus(1)
            }

            CalendarMonthView(
                currentMonth = currentMonth,
                selectedDate = selectedDate,
                onDateSelected = { selectedDate = it }
            )

            DailySummary(mockTransactions)

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(mockTransactions.size) { index ->
                    TransactionItem(mockTransactions[index])
                }
            }
        }
    }
}


// ---------- HEADER LỊCH ----------
@Composable
fun CalendarHeader(currentMonth: Month, onMonthChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { onMonthChange(false) }) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Previous")
        }
        Text(
            text = "${currentMonth.name} ${LocalDate.now().year}",
            style = MaterialTheme.typography.headlineSmall
        )
        IconButton(onClick = { onMonthChange(true) }) {
            Icon(Icons.Default.ArrowForward, contentDescription = "Next")
        }
    }
}

// ---------- LƯỚI NGÀY ----------
@Composable
fun CalendarMonthView(
    currentMonth: Month,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit
) {
    val daysInMonth = LocalDate.of(LocalDate.now().year, currentMonth, 1).lengthOfMonth()
    val startDayOfWeek = LocalDate.of(LocalDate.now().year, currentMonth, 1).dayOfWeek.value % 7

    val totalCells = daysInMonth + startDayOfWeek
    val days = (1..daysInMonth).toList()

    Column(modifier = Modifier.padding(horizontal = 8.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN").forEach {
                Text(
                    text = it,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            userScrollEnabled = false
        ) {
            items(totalCells) { index ->
                if (index < startDayOfWeek) {
                    Box(modifier = Modifier
                        .aspectRatio(1f)
                        .padding(4.dp))
                } else {
                    val day = days[index - startDayOfWeek]
                    val date = LocalDate.of(LocalDate.now().year, currentMonth, day)
                    val isSelected = selectedDate == date

                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .padding(4.dp)
                            .background(
                                if (isSelected) Color(0xFF4CAF50) else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { onDateSelected(date) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$day",
                            color = if (isSelected) Color.White else Color.Black,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

// ---------- TỔNG KẾT NGÀY ----------
@Composable
fun DailySummary(transactions: List<Transaction>) {
    val income = transactions.filter { it.amount > 0 }.sumOf { it.amount }
    val expense = transactions.filter { it.amount < 0 }.sumOf { it.amount }
    val total = income + expense

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        SummaryBox("Thu Nhập", income, Color.Blue)
        SummaryBox("Chi Tiêu", expense, Color.Red)
        SummaryBox("Tổng", total, Color.Green)
    }
}

@Composable
fun SummaryBox(label: String, amount: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 12.sp)
        Text(
            text = "${amount} VND",
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

// ---------- ITEM GIAO DỊCH ----------
@Composable
fun TransactionItem(transaction: Transaction) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .background(Color.White, RoundedCornerShape(10.dp))
            .border(1.dp, Color.LightGray, RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Icon(
            imageVector = transaction.icon,
            contentDescription = null,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = transaction.name, fontWeight = FontWeight.Bold)
        }
        Text(
            text = "${if (transaction.amount > 0) "+" else ""}${transaction.amount} VND",
            color = if (transaction.amount >= 0) Color.Blue else Color.Red,
            fontWeight = FontWeight.Medium
        )
    }
}

// ---------- NÚT THÊM ----------
@Composable
fun AddButton(onClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        FloatingActionButton(
            onClick = onClick,
            containerColor = Color(0xFF4CAF50)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Thêm")
        }
    }
}

