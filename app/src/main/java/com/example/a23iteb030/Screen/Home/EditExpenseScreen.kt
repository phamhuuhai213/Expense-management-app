package com.example.a23iteb030.Screen.Home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.navigation.NavHostController
import com.example.a23iteb030.Model.Expense
import com.example.a23iteb030.ViewModel.ExpenseViewModel
import com.google.firebase.auth.FirebaseAuth

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.TextField
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a23iteb030.Screen.Reusing.DatePickerField
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditExpenseScreen(
    navController: NavHostController,
    viewModel: ExpenseViewModel,
    expenseId: String
) {
    var currentExpense by remember { mutableStateOf<Expense?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    // Lấy dữ liệu từ Firebase
    LaunchedEffect(expenseId) {
        viewModel.getExpenseById(expenseId) { expense ->
            currentExpense = expense
            isLoading = false
        }
    }

    if (isLoading) {
        // Loading UI
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val expense = currentExpense ?: run {
        Text("Không tìm thấy dữ liệu!")
        return
    }

    // Các biến trạng thái UI
    var ten by remember { mutableStateOf(expense.ten) }
    var soTien by remember { mutableStateOf(expense.soTien.toString()) }
    var ngay by remember { mutableStateOf(expense.ngay) }
    var ghiChu by remember { mutableStateOf(expense.ghiChu ?: "") }

    val danhMucChi = listOf("Ăn uống", "Di chuyển", "Mua sắm", "Học tập", "Giải trí")
    val danhMucThu = listOf("Lương", "Thưởng", "Tiền phụ huynh", "Bán đồ", "Khác")

    val loaiOptions = listOf("Chi", "Thu")

    var loai by remember { mutableStateOf(expense.loai) }
    var expandedLoai by remember { mutableStateOf(false) }

    var danhMuc by remember { mutableStateOf(expense.danhMuc) }
    var expandedDanhMuc by remember { mutableStateOf(false) }

    val danhMucOptions = if (loai == "Chi") danhMucChi else danhMucThu


    val iconChiMap = mapOf(
        "Ăn uống" to "🍽️",
        "Di chuyển" to "🚗",
        "Mua sắm" to "🛍️",
        "Học tập" to "📚",
        "Giải trí" to "🎮"
    )

    val iconThuMap = mapOf(
        "Lương" to "💰",
        "Thưởng" to "🎉",
        "Tiền phụ huynh" to "👪",
        "Bán đồ" to "🛒",
        "Khác" to "❓"
    )

    val colorChiMap = mapOf(
        "Ăn uống" to "#FF7043",      // cam đỏ
        "Di chuyển" to "#42A5F5",    // xanh dương
        "Mua sắm" to "#AB47BC",      // tím
        "Học tập" to "#26A69A",      // xanh ngọc
        "Giải trí" to "#FFCA28"      // vàng
    )

    val colorThuMap = mapOf(
        "Lương" to "#4CAF50",        // xanh lá
        "Thưởng" to "#FFC107",       // vàng
        "Tiền phụ huynh" to "#29B6F6", // xanh dương sáng
        "Bán đồ" to "#8D6E63",       // nâu
        "Khác" to "#9E9E9E"          // xám
    )

    var icon by remember { mutableStateOf(expense.icon) }
    var mauSac by remember { mutableStateOf(colorChiMap[danhMuc] ?: "#000000") }

    var errorMessage by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            IconButton(
                onClick = {
                    navController.popBackStack()
                },
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Đóng")
            }

            Text(
                text = "Chỉnh sửa Chi Tiêu",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.align(Alignment.Center),
                textAlign = TextAlign.Center
            )

            TextButton(
                onClick = {
                    if (loai.isNotEmpty() && ten.isNotEmpty() && soTien.isNotEmpty() && ngay.isNotEmpty()) {
                        try {
                            val amountInt = soTien.replace(".", "").toInt()
                            val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

                            val updatedExpense = expense.copy(
                                loai = loai,
                                ten = ten,
                                soTien = amountInt,
                                ngay = ngay,
                                ghiChu = ghiChu,
                                danhMuc = danhMuc,
                                icon = icon,
                                mauSac = mauSac,
                            )

                            viewModel.updateExpense(updatedExpense)
                            navController.popBackStack()

                            // Reset
                            loai = "Chi"
                            ten = ""
                            soTien = ""
                            ngay = ""
                            ghiChu = ""
                            danhMuc = danhMucOptions[0]

                        } catch (e: NumberFormatException) {
                            errorMessage = "Vui lòng nhập số tiền hợp lệ"
                        }
                    } else {
                        errorMessage = "Vui lòng điền đầy đủ thông tin"
                    }
                },
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Text(
                    text = "Lưu",
                    color = Color(0xFF1976D2),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        TextField(
            value = soTien,
            onValueChange = { input ->
                val digits = input.filter { it.isDigit() }
                val parsed = digits.toLongOrNull()
                soTien = if (parsed != null) {
                    NumberFormat.getNumberInstance(Locale("vi", "VN")).format(parsed)
                } else {
                    ""
                }
            },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.textFieldColors(
                containerColor = Color(0xFFF0F0F0),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                cursorColor = Color(0xFF1976D2),
            ),
            trailingIcon = {
                Text(
                    text = "VND",
                    color = Color.Black,
                    modifier = Modifier.padding(end = 12.dp)
                )
            },
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(
                textAlign = TextAlign.Right,
                color = Color.Black
            ),
            placeholder = { Text("Nhập số tiền") }
        )




        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            ExposedDropdownMenuBox(
                expanded = expandedLoai,
                onExpandedChange = { expandedLoai = !expandedLoai }
            ) {
                TextField(
                    value = loai,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Loại") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedLoai)
                    },
                    colors = TextFieldDefaults.textFieldColors(
                        containerColor = Color(0xFFFFFFFF),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedLoai,
                    onDismissRequest = { expandedLoai = false }
                ) {
                    loaiOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                loai = option
                                expandedLoai = false

                                // Cập nhật danh mục mặc định theo loại
                                danhMuc = if (option == "Chi") danhMucChi[0] else danhMucThu[0]

                                // Cập nhật icon theo loại và danh mục vừa chọn
                                icon = if (loai == "Chi") iconChiMap[danhMuc] ?: "❓" else iconThuMap[danhMuc] ?: "❓"
                                mauSac = if (loai == "Chi") colorChiMap[danhMuc] ?: "#FF5722" else colorThuMap[danhMuc] ?: "#4CAF50"
                            }
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(start = 20.dp, end = 20.dp),
                color = Color.LightGray
            )

            ExposedDropdownMenuBox(
                expanded = expandedDanhMuc,
                onExpandedChange = { expandedDanhMuc = !expandedDanhMuc }
            ) {
                TextField(
                    value = danhMuc,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Danh mục") },
                    leadingIcon = {
                        Text(
                            text = icon,  // icon đang chứa emoji tương ứng
                            fontSize = 20.sp
                        )
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDanhMuc)
                    },
                    colors = TextFieldDefaults.textFieldColors(
                        containerColor = Color(0xFFFFFFFF),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedDanhMuc,
                    onDismissRequest = { expandedDanhMuc = false }
                ) {
                    danhMucOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                danhMuc = option
                                expandedDanhMuc = false

                                icon = if (loai == "Chi") iconChiMap[danhMuc] ?: "❓" else iconThuMap[danhMuc] ?: "❓"
                                mauSac = if (loai == "Chi") colorChiMap[danhMuc] ?: "#FF5722" else colorThuMap[danhMuc] ?: "#4CAF50"
                            }
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(start = 20.dp, end = 20.dp),
                color = Color.LightGray
            )

            TextField(
                value = ten,
                onValueChange = { ten = it },
                label = { Text("Tên khoản chi") },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.textFieldColors(
                    containerColor = Color(0xFFFFFFFF),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                )
            )

            HorizontalDivider(
                modifier = Modifier.padding(start = 20.dp, end = 20.dp),
                color = Color.LightGray
            )



            HorizontalDivider(
                modifier = Modifier.padding(start = 20.dp, end = 20.dp),
                color = Color.LightGray
            )

            TextField(
                value = ghiChu,
                onValueChange = { ghiChu = it },
                label = { Text("Ghi chú") },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.textFieldColors(
                    containerColor = Color(0xFFFFFFFF),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                )
            )

            Spacer(modifier = Modifier.height(16.dp))


            DatePickerField(
                label = "Ngày (dd/MM/yyyy)",
                selectedDate = ngay,
                onDateSelected = { ngay = it }
            )


            // Thông báo lỗi (nếu có)
            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = Color.Red,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }


        }

        Box(
            modifier = Modifier
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            TextButton(
                onClick = {
                    showDeleteDialog = true
                },
            ) {
                Text(
                    text = "Xóa",
                    color = Color(0xFF1976D2),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }



    // AlertDialog xác nhận xoá
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Xác nhận xoá") },
            text = { Text("Bạn có chắc chắn muốn xoá khoản thu/chi này không?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteExpense(expenseId)
                        showDeleteDialog = false
                        navController.popBackStack()
                    }
                ) {
                    Text("Xoá", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Huỷ")
                }
            }
        )
    }
}
}





