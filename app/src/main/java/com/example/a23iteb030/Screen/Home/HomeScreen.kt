package com.example.a23iteb030.Screen.Home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.navigation.NavHostController
import com.example.a23iteb030.Model.Expense
import com.example.a23iteb030.Navigation.BottomNavigationBar
import com.example.a23iteb030.ViewModel.ExpenseViewModel
import com.google.firebase.auth.FirebaseAuth
import java.text.NumberFormat
import java.util.Locale

@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: ExpenseViewModel,
) {
    val userID = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                navController.navigate("add_expense")
            }) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        },
        bottomBar = {
            BottomNavigationBar(navController = navController, viewModel = viewModel)
        }
    ) { padding ->
        // Load dữ liệu chỉ 1 lần khi composable được tạo
        LaunchedEffect(Unit) {
            viewModel.loadExpenseByMonth(userID)
        }

        HomeContent(
            modifier = Modifier.padding(padding),
            viewModel = viewModel,
            userID = userID,
            navController = navController
        )
    }
}

@Composable
fun HomeContent(
    modifier: Modifier = Modifier,
    viewModel: ExpenseViewModel,
    userID: String,
    navController: NavHostController
) {
    val expenses by viewModel.expenses.collectAsState()
    val tongThu = expenses.filter { it.loai == "Thu" }.sumOf { it.soTien }
    val tongChi = expenses.filter { it.loai == "Chi" }.sumOf { it.soTien }
    val soDuCuoi =  tongThu - tongChi

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        MonthSwitcher(viewModel = viewModel, userID = userID)

        Spacer(modifier = Modifier.height(16.dp))

        // 👉 Truyền tổng thu - chi
        BalanceCard(tongThu = tongThu, tongChi = tongChi, soDuCuoi = soDuCuoi)
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Danh sách chi tiêu tháng này",
            modifier = Modifier.padding(vertical = 12.dp),
        )

        ExpenseList(
            viewModel = viewModel,
            userID = userID,
            onItemClick = { expense ->
                navController.navigate("edit_expense/${expense.id}")
            }

        )
    }
}

//@Composable
//fun MonthSwitcher() {
//    Row(
//        modifier = Modifier.fillMaxWidth(),
//        horizontalArrangement = Arrangement.SpaceAround,
//        verticalAlignment = Alignment.CenterVertically
//    ) {
//        Text("Tháng trước", color = Color(0xFF00BFA5))
//
//        Text(
//            "Tháng này",
//            fontWeight = FontWeight.Bold,
//            modifier = Modifier
//                .padding(horizontal = 16.dp, vertical = 4.dp)
//                .drawBehind {
//                    drawLine(
//                        color = Color(0xFF4CAF50),
//                        start = Offset(0f, size.height),
//                        end = Offset(size.width, size.height),
//                        strokeWidth = 4f
//                    )
//                }
//        )
//
//        Text("Tháng sau", color = Color(0xFF00BFA5))
//    }
//}

@Composable
fun BalanceCard(tongThu: Int, tongChi: Int, soDuCuoi: Int) {

    fun formatMoney(amount: Int): String {
        val formatter = NumberFormat.getInstance(Locale("vi", "VN"))
        return formatter.format(amount)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Tổng thu")
                Text("${formatMoney(tongThu)} VND")
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Tổng chi")
                Text("${formatMoney(tongChi)} VND")
            }
            Divider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = Color.Black,
                thickness = 1.dp
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Số dư cuối")
                Text("${formatMoney(soDuCuoi)} VND", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ExpenseList(viewModel: ExpenseViewModel, userID: String, onItemClick: (Expense) -> Unit) {
    val expenses by viewModel.expenses.collectAsState(emptyList())

    LaunchedEffect(Unit) {
        viewModel.loadExpenseByMonth(userID)
    }

    LazyColumn {
        items(expenses) { expense ->
            ExpenseItem(expense = expense, onClick = { onItemClick(expense) })
        }
    }
}

@Composable
fun ExpenseItem(expense: Expense, onClick: () -> Unit) {

    fun formatMoney(amount: Int): String {
        val formatter = NumberFormat.getInstance(Locale("vi", "VN"))
        return formatter.format(amount)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = expense.icon,
                fontSize = 24.sp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(expense.danhMuc)
                Text(text = "Ngày: ${expense.ngay}", fontSize = 12.sp, color = Color.Gray)
            }
            Text(
                text = "${if (expense.loai == "Chi") "-" else "+"}${formatMoney(expense.soTien)} VND",
                fontWeight = FontWeight.Bold,
                color = if (expense.loai == "Chi") Color.Red else Color(0xFF4CAF50)
            )
        }
    }
}
