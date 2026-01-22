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
import androidx.compose.ui.text.style.TextOverflow
// Preview
import com.example.a23iteb030.R
import com.example.a23iteb030.ViewModel.AuthViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.a23iteb030.ViewModel.UiState



@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: AuthViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val loginState by viewModel.loginState.collectAsState()


    fun validateEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun validatePassword(password: String): Boolean {
        return password.isNotBlank() && password.length >= 6
    }

    LaunchedEffect(loginState) {
        when (loginState) {
            is UiState.Loading -> {
            }
            is UiState.Success -> {
                Toast.makeText(context, "Đăng nhập thành công", Toast.LENGTH_SHORT).show()
                navController.navigate("home") {
                    popUpTo("login") { inclusive = true }
                }
                viewModel.resetStates() // reset trạng thái
            }
            is UiState.Error -> {
                Toast.makeText(context, "Sai tài khoản gmail hoặc mật khẩu. Vui lòng nhập lại!", Toast.LENGTH_SHORT).show()
                viewModel.resetStates()
            }
            else -> {
            }
        }
    }




    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8F1F1))
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Chào mừng trở lại!", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Chào mừng trở lại bạn đã bị bỏ lỡ!", fontSize = 16.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(24.dp))

        @OptIn(ExperimentalMaterial3Api::class)
        TextField(
            value = email,
            onValueChange = {
                email = it
                emailError = null
            },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.textFieldColors(containerColor = Color.White),
            isError = emailError != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true
        )
        if (emailError != null) {
            Text(emailError!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        @OptIn(ExperimentalMaterial3Api::class)
        TextField(
            value = password,
            onValueChange = {
                password = it
                passwordError = null
            },
            label = { Text("Mật Khẩu") },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(imageVector = image, contentDescription = null)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.textFieldColors(containerColor = Color.White),
            isError = passwordError != null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )
        if (passwordError != null) {
            Text(passwordError!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Quên Mật Khẩu?",
            color = Color(0xFF007BFF),
            modifier = Modifier
                .align(Alignment.End)
                .clickable { /* TODO: xử lý quên mật khẩu */ }
        )

        Spacer(modifier = Modifier.height(24.dp))

        val isLoading = loginState is UiState.Loading

        Button(
            onClick = {
                var valid = true
                if (!validateEmail(email)) {
                    emailError = "Email không hợp lệ"
                    valid = false
                }
                if (!validatePassword(password)) {
                    passwordError = "Mật khẩu không được để trống, quá ngắn"
                    valid = false
                }
                if (valid) {
                    viewModel.login(email, password)
                }
            },
            colors = ButtonDefaults.buttonColors(Color(0xFFFF6B6B)),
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
                Text("Đăng Nhập", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }


        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Divider(Modifier.weight(1f))
            Text("  Hoặc tiếp tục với  ", color = Color.Gray, fontSize = 14.sp)
            Divider(Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

         Row(
             horizontalArrangement = Arrangement.spacedBy(16.dp)
         ) {
             Button(
                 onClick = { },
                 colors = ButtonDefaults.buttonColors(Color.White),
                 border = BorderStroke(1.dp, Color.LightGray),
                 shape = RoundedCornerShape(12.dp),
                 modifier = Modifier.weight(1f)
             ) {
                 Icon(
                     painter = painterResource(id = R.drawable.ic_gg),
                     contentDescription = "Google",
                     tint = Color.Unspecified,
                     modifier = Modifier.size(24.dp)
                 )
                 Spacer(modifier = Modifier.width(8.dp))
                 Text("Google", color = Color.Black)
             }

             Button(
                 onClick = {  },
                 colors = ButtonDefaults.buttonColors(Color(0xFF3B5998)),
                 border = BorderStroke(1.dp, Color.LightGray),
                 shape = RoundedCornerShape(12.dp),
                 modifier = Modifier.weight(1f)
             ) {
                 Icon(
                     painter = painterResource(id = R.drawable.ic_fb),
                     contentDescription = "Facebook",
                     tint = Color.White,
                     modifier = Modifier.size(24.dp)
                 )
                 Spacer(modifier = Modifier.width(8.dp))
                 Text(
                     "Facebook",
                     color = Color.White,
                     maxLines = 1,
                     overflow = TextOverflow.Ellipsis
                 )
             }
         }


         Spacer(modifier = Modifier.height(24.dp))

        Row {
            Text("Không có tài khoản? ")
            Text(
                text = "Đăng ký ngay",
                color = Color(0xFF007BFF),
                modifier = Modifier.clickable {
                    navController.navigate("register")
                }
            )
        }
    }
}




