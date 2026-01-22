package com.example.a23iteb030.Model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Expense(
    val id: String = "",
    val loai: String = "",        // "thu" hoặc "chi"
    val ten: String = "",
    val soTien: Int = 0,
    val ngay: String = "",        // VD: "2025/05/16"
    val ghiChu: String = "",
    val danhMuc: String = "",
    val icon: String = "",
    val mauSac: String = "",
    val userID: String = ""      // UID của người dùng
): Parcelable


//val giá trị bất biến, khi đã gán thì không thể đổi lại
//data class đại diện cho bản ghi cụ thể nên dùng val cho ổn định