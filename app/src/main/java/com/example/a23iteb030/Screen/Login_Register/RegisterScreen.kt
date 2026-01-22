@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.a23iteb030.Screen.Login_Register


// Compose cơ bản
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*

// Material 3 + Icons
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.platform.LocalContext

// Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.a23iteb030.Model.UserProfile
import com.example.a23iteb030.R
import com.example.a23iteb030.Screen.Reusing.DatePickerField
import com.example.a23iteb030.ViewModel.AuthViewModel
import com.example.a23iteb030.ViewModel.UiState


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    navController: NavController,
    viewModel: AuthViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Nam") }
    var birthDate by remember { mutableStateOf("") } // để trống cho nhập
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var genderError by remember { mutableStateOf<String?>(null) }
    var birthDateError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val registerState by viewModel.registerState.collectAsState()

    fun validateEmail(email: String) = android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    fun validatePassword(password: String) = password.length >= 6
    fun validateName(name: String) = name.trim().length >= 3
    fun validateGender(gender: String) = gender == "Nam" || gender == "Nữ"

    LaunchedEffect(registerState) {
        when (registerState) {
            is UiState.Loading -> {}
            is UiState.Success -> {
                Toast.makeText(context, "Đăng ký thành công", Toast.LENGTH_SHORT).show()
                navController.navigate("home") {
                    popUpTo("register") { inclusive = true }
                }
                viewModel.resetStates()
            }
            is UiState.Error -> {
                Toast.makeText(context, "Đăng ký thất bại! Vui lòng thử lại.", Toast.LENGTH_SHORT).show()
                viewModel.resetStates()
            }
            else -> {}
        }
    }

    val isLoading = registerState is UiState.Loading

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8F1F1))
            .padding(horizontal = 30.dp, vertical = 20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Chào người dùng mới!",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF333333)
        )
        Text(
            text = "Chào mừng bạn đến với ứng dụng",
            fontSize = 16.sp,
            color = Color(0xFF666666)
        )

        Spacer(modifier = Modifier.height(30.dp))

        // --- Họ tên ---
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                nameError = null
            },
            label = { Text("Họ tên") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            isError = nameError != null,
            singleLine = true,
            colors = TextFieldDefaults.outlinedTextFieldColors(
                containerColor = Color.White
            ),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
        )
        if (nameError != null) {
            Text(nameError!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(start = 8.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Email ---
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                emailError = null
            },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            isError = emailError != null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.outlinedTextFieldColors(containerColor = Color.White)
        )
        if (emailError != null) {
            Text(emailError!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(start = 8.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Gender ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            GenderOption("Nam", gender == "Nam") { gender = "Nam"; genderError = null }
            GenderOption("Nữ", gender == "Nữ") { gender = "Nữ"; genderError = null }
        }
        if (genderError != null) {
            Text(genderError!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        DatePickerField(
            label = "Ngày sinh",
            selectedDate = birthDate,
            onDateSelected = { birthDate = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- Mật khẩu ---
        PasswordField(
            label = "Mật khẩu",
            value = password,
            onValueChange = {
                password = it
                passwordError = null
            },
            isError = passwordError != null,
            modifier = Modifier.fillMaxWidth()
        )
        if (passwordError != null) {
            Text(passwordError!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(start = 8.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Nhập lại mật khẩu ---
        PasswordField(
            label = "Nhập lại mật khẩu",
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                confirmPasswordError = null
            },
            isError = confirmPasswordError != null,
            modifier = Modifier.fillMaxWidth()
        )
        if (confirmPasswordError != null) {
            Text(confirmPasswordError!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(start = 8.dp))
        }

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = {
                // Validate lại trước khi gọi register
                var valid = true

                if (!validateName(name)) {
                    nameError = "Họ tên ít nhất 3 ký tự"
                    valid = false
                }
                if (!validateEmail(email)) {
                    emailError = "Email không hợp lệ"
                    valid = false
                }
                if (!validateGender(gender)) {
                    genderError = "Giới tính không hợp lệ"
                    valid = false
                }
                if (!validatePassword(password)) {
                    passwordError = "Mật khẩu ít nhất 6 ký tự"
                    valid = false
                }
                if (password != confirmPassword) {
                    confirmPasswordError = "Mật khẩu không khớp"
                    valid = false
                }

                if (valid) {
                    val user = UserProfile(
                        userId = "",
                        hoTen = name,
                        email = email,
                        matKhau = password,
                        gioiTinh = gender,
                        ngaySinh = birthDate,
                        soTienTrongVi = 0
                    )
                    viewModel.register(user, email, password)
                } else {
                    Toast.makeText(context, "Vui lòng kiểm tra lại thông tin nhập", Toast.LENGTH_SHORT).show()
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B6B)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Đăng ký", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row {
            Text("Bạn đã có tài khoản? ", color = Color.Gray)
            Text(
                text = "Đăng nhập ngay",
                color = Color(0xFF007BFF),
                modifier = Modifier.clickable {
                    navController.navigate("login")
                },
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun GenderOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(110.dp)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) Color(0xFFFF6B6B) else Color.LightGray,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(
                if (label == "Nam") R.drawable.ic_man else R.drawable.ic_woman
            ),
            contentDescription = label,
            modifier = Modifier.size(60.dp)
        )
        Text(
            label,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) Color(0xFFFF6B6B) else Color.Gray
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean = false,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier,
        isError = isError,
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    imageVector = if (visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    contentDescription = if (visible) "Ẩn mật khẩu" else "Hiện mật khẩu"
                )
            }
        },
        colors = TextFieldDefaults.outlinedTextFieldColors(containerColor = Color.White)
    )
}

