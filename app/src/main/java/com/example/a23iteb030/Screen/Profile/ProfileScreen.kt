package com.example.a23iteb030.Screen.Profile

// Compose cơ bản
import android.graphics.Bitmap
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*

// Material 3 + Icons
import androidx.compose.material3.*
import androidx.compose.ui.draw.clip
// Preview
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import com.example.a23iteb030.Navigation.BottomNavigationBar
import com.example.a23iteb030.R
import com.example.a23iteb030.Screen.Reusing.FormatMoney
import com.example.a23iteb030.ViewModel.ProfileViewModel

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import java.io.ByteArrayOutputStream


@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel
) {
    val userState by viewModel.userProfile.collectAsState()
    var showEditDialog by remember { mutableStateOf(false) }

    val avatarState by viewModel.imageUser.collectAsState()
    val context = LocalContext.current
    val defaultBitmap = remember {
        BitmapFactory.decodeResource(context.resources, R.drawable.ic_man)
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent() // mở thư viện chon file
    ) { uri -> // lấy địa chỉ
        uri?.let {
            val inputStream = context.contentResolver.openInputStream(uri) // mở luồng đọc file
            if (inputStream != null) {
                val bitmap = BitmapFactory.decodeStream(inputStream) // từ luồng đó giải mã thành bitmap
                if (bitmap != null) {
                    val outputStream = ByteArrayOutputStream() //tạo luồng để ghi dữ liệu ảnh ra mãng
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream) //Từ bitmap nén ảnh rồi ghi vào outStream
                    val byteArray = outputStream.toByteArray() // chuyển đổi dữ liệu bitmap thành mảng byte
                    val base64Image = Base64.encodeToString(byteArray, Base64.DEFAULT) // mã hóa mãng byte thành chuỗi base64

                    viewModel.updateAvatar(base64Image)
                } else {
                    println("Bitmap decode failed")
                }
            } else {
                println("InputStream is null")
            }
        }
    }

    // Chuyển base64 -> bitmap
    val avatarBitmap = avatarState?.avatarBase64?.let { base64 ->
        val bytes = Base64.decode(base64, Base64.DEFAULT) // giải mã chuối base 64 thành mãng byte
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() // từ byte tạo lại bitmap để hiển thị
    }


    LaunchedEffect(Unit) {
        viewModel.loadUserData()
    }


    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = navController, viewModel = viewModel)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.White)
        ) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("${userState?.hoTen}", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Divider()
                Image(
                    bitmap = avatarBitmap ?: defaultBitmap.asImageBitmap(),
                    contentDescription = "Avatar",
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .clickable {
                            launcher.launch("image/*")
                        }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Tiền hàng tháng", color = Color.Gray)
                Text(
                    "${FormatMoney(userState?.soTienTrongVi ?: 0)} VND",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }



            // Danh sách menu
            val items = listOf(
                ProfileItem("Tài Khoản", Icons.Default.Person),
                ProfileItem("Ngôn Ngữ", Icons.Default.Language),
                ProfileItem("Chế Độ Tối", Icons.Default.DarkMode, isToggle = true),
                ProfileItem("Lịch sử", Icons.Default.History),
                ProfileItem("Đăng Xuất", Icons.Default.Output)
            )

            items.forEach { item ->
                ProfileRow(item = item, onClick = {
                    when (item.title) {
                        "Tài Khoản" -> {
                            showEditDialog = true
                        }
                        "Đăng Xuất" -> {
                            viewModel.signOut()
                            navController.navigate("login") {
                                popUpTo("home") { inclusive = true }
                            }
                        }
                        else -> {
                            println("Clicked ${item.title}")
                        }
                    }
                })
            }

            // Đây là chỗ gọi EditAccountDialog khi showEditDialog = true
            if (showEditDialog && userState != null) {
                EditAccountDialog(
                    userProfile = userState!!,
                    onDismiss = { showEditDialog = false },
                    onConfirm = { updatedProfile ->
                        // Gọi ViewModel update thông tin user
                        viewModel.updateUserProfile(updatedProfile)
                        showEditDialog = false
                    }
                )
            }


        }
    }
}



data class ProfileItem(
    val title: String,
    val icon: ImageVector,
    val isToggle: Boolean = false
)

@Composable
fun ProfileRow(item: ProfileItem, onClick: () -> Unit) {
    var darkMode by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !item.isToggle) { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(item.icon, contentDescription = item.title, tint = Color.Black)
        Spacer(modifier = Modifier.width(16.dp))
        Text(item.title, modifier = Modifier.weight(1f), fontSize = 16.sp)
        if (item.isToggle) {
            Switch(
                checked = darkMode,
                onCheckedChange = { darkMode = it }
            )
        } else {
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Next")
        }
    }
}




