package com.example.a23iteb030.Screen.Analysis

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavHostController
import com.example.a23iteb030.ViewModel.AnalysisViewModel
import com.example.a23iteb030.Navigation.BottomNavigationBar
import com.example.a23iteb030.Screen.Reusing.DatePickerField
import com.example.a23iteb030.Screen.Reusing.SelectableTab
import com.github.tehras.charts.piechart.PieChart
import com.github.tehras.charts.piechart.PieChartData
import java.text.SimpleDateFormat
import java.util.*
import com.github.tehras.charts.piechart.renderer.SimpleSliceDrawer
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import com.example.a23iteb030.Model.SliceData

@Composable
fun AnalysisScreen(
    navController: NavHostController,
    viewModel: AnalysisViewModel
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var loai by remember { mutableStateOf("Thu") }

    val slicesData by viewModel.sliceData.collectAsState()

    val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")




    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = navController, viewModel = viewModel)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Row {
                SelectableTab(
                    label = "THỐNG KÊ THU",
                    isSelected = loai == "Thu",
                    onClick = { loai = "Thu" }
                )
                Spacer(Modifier.width(24.dp))
                SelectableTab(
                    label = "THỐNG KÊ CHI",
                    isSelected = loai == "Chi",
                    onClick = { loai = "Chi" }
                )
            }

            Spacer(Modifier.height(16.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(25.dp)) {
                    DatePickerField(
                        label = "Bắt đầu",
                        selectedDate = startDate,
                        onDateSelected = { startDate = it }
                    )
                    Spacer(Modifier.height(12.dp))
                    DatePickerField(
                        label = "Kết thúc",
                        selectedDate = endDate,
                        onDateSelected = { endDate = it }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    if (startDate.isNotEmpty() && endDate.isNotEmpty()) {
                        val start = LocalDate.parse(startDate, formatter)
                        val end = LocalDate.parse(endDate, formatter)

                        if (end.isBefore(start)) {
                            Toast.makeText(context, "Ngày kết thúc phải sau hoặc bằng ngày bắt đầu", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.loadThongKeTheoLoai(start, end, loai)
                        }
                    } else {
                        Toast.makeText(context, "Vui lòng chọn ngày bắt đầu và kết thúc", Toast.LENGTH_SHORT).show()
                    }
                },
                enabled = startDate.isNotEmpty() && endDate.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Thống kê")
            }

            Spacer(Modifier.height(24.dp))

            if (slicesData.isNotEmpty()) {
                AnalysisPieChart(slicesData, loai)
            } else {
                Text(
                    "Chưa có dữ liệu thống kê",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 24.dp)
                )
            }
        }
    }
}

@Composable
fun AnalysisPieChart(sliceData: List<SliceData>, loai: String) {
    if (sliceData.isEmpty()) {
        Text("Chưa có dữ liệu thống kê")
        return
    }

    val tongTien = sliceData.sumOf { it.soTien.toLong() }

    val slices = sliceData.map { slice ->
        PieChartData.Slice(
            value = slice.soTien.toFloat(),
            color = slice.color
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Biểu đồ thống kê $loai theo danh mục",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        PieChart(
            pieChartData = PieChartData(slices),
            modifier = Modifier
                .height(200.dp)
                .fillMaxWidth(0.8f),
            sliceDrawer = SimpleSliceDrawer()
        )
        Spacer(Modifier.height(16.dp))

        sliceData.forEach { slice ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(slice.color, shape = RoundedCornerShape(4.dp))
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "${slice.danhMuc}: ${slice.soTien} (${(slice.phanTram * 100).format()}%)",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(
            text = "Tổng $loai: ${tongTien.formatMoney()}",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

fun Double.format(digits: Int = 2): String = "%.${digits}f".format(this)
fun Float.format(digits: Int = 2): String = this.toDouble().format(digits)

fun Double.safeFormat(digits: Int = 2): String =
    if (this.isFinite()) this.format(digits) else "0.00"

// Định dạng tiền tệ kiểu Việt Nam: 10,000; 1,000,000...
fun Number.formatMoney(): String {
    return "%,d".format(this).replace(',', '.')
}
