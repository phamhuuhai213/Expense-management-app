package com.example.a23iteb030

// Compose cơ bản
import android.R
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign

// Preview
import androidx.compose.ui.tooling.preview.Preview


@Composable
fun ForgotPasswordScreen() {
    var email by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F1F1))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(50.dp)) // khoảng cách
        Text("Quên mật khẩu?", fontSize = 28.sp, fontWeight = FontWeight.Bold,) // tiêu đề
        Spacer(modifier = Modifier.height(15.dp)) // khoảng cách
        Text(
            "Đừng lo nó xảy ra. Vui lòng nhập địa chỉ email với tài khoản của bạn",
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        ) // mô tả phụ

        Spacer(modifier = Modifier.height(50.dp)) // khoảng cách

        @OptIn(ExperimentalMaterial3Api::class)
        TextField( // ô nhập email
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.textFieldColors(
                containerColor = Color.White // nền trắng
            )
        )

        Spacer(modifier = Modifier.height(25.dp)) // khoảng cách

        Button(
            onClick = { /* Xử lý dữ liệu */ },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFB5F5F)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Gửi", color = Color.White)
        }
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ForgotPasswordPreview() {
    ForgotPasswordScreen()
}