package com.example.a23iteb030.Screen.Reusing

import java.text.NumberFormat
import java.util.Locale


fun FormatMoney(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
    return formatter.format(amount)
}