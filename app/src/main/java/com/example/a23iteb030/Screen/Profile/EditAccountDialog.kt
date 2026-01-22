package com.example.a23iteb030.Screen.Profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.example.a23iteb030.Model.UserProfile
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a23iteb030.Screen.Login_Register.GenderOption
import com.example.a23iteb030.Screen.Login_Register.PasswordField
import com.example.a23iteb030.Screen.Reusing.DatePickerField
import com.example.a23iteb030.Screen.Reusing.FormatMoney


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditAccountDialog(
    userProfile: UserProfile,
    onDismiss: () -> Unit,
    onConfirm: (UserProfile) -> Unit
) {
    var hoTen by remember { mutableStateOf(userProfile.hoTen ?: "") }
    var email by remember { mutableStateOf(userProfile.email ?: "") }
    var matKhau by remember { mutableStateOf(userProfile.matKhau ?: "") }
    var gioiTinh by remember { mutableStateOf(userProfile.gioiTinh ?: "Nam") }
    var ngaySinh by remember { mutableStateOf(userProfile.ngaySinh ?: "") }
    var soTienTrongVi by remember { mutableStateOf(userProfile.soTienTrongVi?.toString() ?: "0") }

    var hoTenError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var matKhauError by remember { mutableStateOf<String?>(null) }
    var soTienError by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Chỉnh sửa tài khoản", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        },
        text = {
            Column(modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                // --- Họ tên ---
                OutlinedTextField(
                    value = hoTen,
                    onValueChange = {
                        hoTen = it
                        hoTenError = null
                    },
                    label = { Text("Họ tên") },
                    isError = hoTenError != null,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        containerColor = Color.White
                    ),
                )
                if (hoTenError != null) Text(hoTenError!!, color = Color.Red, fontSize = 12.sp)

                Spacer(modifier = Modifier.height(8.dp))

                // --- Email ---
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailError = null
                    },
                    label = { Text("Email") },
                    isError = emailError != null,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        containerColor = Color.White
                    ),
                )
                if (emailError != null) Text(emailError!!, color = Color.Red, fontSize = 12.sp)

                Spacer(modifier = Modifier.height(8.dp))

                // --- Giới tính ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    GenderOption("Nam", gioiTinh == "Nam") { gioiTinh = "Nam" }
                    GenderOption("Nữ", gioiTinh == "Nữ") { gioiTinh = "Nữ" }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // --- Ngày sinh ---
                DatePickerField(
                    label = "Ngày sinh",
                    selectedDate = ngaySinh,
                    onDateSelected = { ngaySinh = it }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // --- Mật khẩu ---
                PasswordField(
                    label = "Mật khẩu",
                    value = matKhau,
                    onValueChange = {
                        matKhau = it
                        matKhauError = null
                    },
                    isError = matKhauError != null,
                    modifier = Modifier.fillMaxWidth()
                )
                if (matKhauError != null) Text(matKhauError!!, color = Color.Red, fontSize = 12.sp)

                Spacer(modifier = Modifier.height(8.dp))

                // --- Số tiền trong ví ---
                OutlinedTextField(
                    value = FormatMoney(soTienTrongVi.toIntOrNull() ?: 0),
                    onValueChange = {
                        soTienTrongVi = it.replace(Regex("[^\\d]"), "") // chỉ lấy số
                        soTienError = null
                    },
                    label = { Text("Số tiền trong ví") },
                    isError = soTienError != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        containerColor = Color.White
                    ),
                )
                if (soTienError != null) Text(soTienError!!, color = Color.Red, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                // Validation
                var isValid = true
                if (hoTen.length < 3) {
                    hoTenError = "Họ tên ít nhất 3 ký tự"
                    isValid = false
                }
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    emailError = "Email không hợp lệ"
                    isValid = false
                }
                if (matKhau.length < 6) {
                    matKhauError = "Mật khẩu ít nhất 6 ký tự"
                    isValid = false
                }
                val soTien = soTienTrongVi.toDoubleOrNull()
                if (soTien == null || soTien < 0) {
                    soTienError = "Số tiền không hợp lệ"
                    isValid = false
                }

                if (isValid) {
                    val updatedUser = userProfile.copy(
                        hoTen = hoTen,
                        email = email,
                        matKhau = matKhau,
                        gioiTinh = gioiTinh,
                        ngaySinh = ngaySinh,
                        soTienTrongVi = soTien?.toInt() ?: 0
                    )
                    onConfirm(updatedUser)
                    onDismiss()
                }
            }) {
                Text("Lưu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        },
        containerColor = Color(0xFFF8F1F1),
    )
}
