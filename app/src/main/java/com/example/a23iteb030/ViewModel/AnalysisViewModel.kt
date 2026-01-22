package com.example.a23iteb030.ViewModel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a23iteb030.Repository.AnalysisRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Color
import com.example.a23iteb030.Model.SliceData
import java.time.LocalDate


class AnalysisViewModel(
    private val repository: AnalysisRepository = AnalysisRepository()
) : ViewModel() {

    private val _sliceData = MutableStateFlow<List<SliceData>>(emptyList())
    val sliceData: StateFlow<List<SliceData>> get() = _sliceData


    fun loadThongKeTheoLoai(
        startDateStr: LocalDate,
        endDateStr: LocalDate,
        loai: String // "Thu" hoặc "Chi"
    ) {
        viewModelScope.launch {
            try {
                val list = repository.getKhoanThuChiTrongKhoangNgay(startDateStr, endDateStr, loai)
                val tong = list.sumOf { it.soTien }
                if (tong == 0) {
                    _sliceData.value = emptyList()
                    return@launch
                }

                val danhMucMap = list.groupBy { it.danhMuc }.mapValues { entry ->
                    entry.value.sumOf { it.soTien }
                }

                val result = danhMucMap.map { (danhMuc, soTien) ->
                    val phanTram = soTien.toFloat() / tong
                    val color = getColorForCategory(danhMuc)
                    SliceData(danhMuc, soTien, phanTram, color)
                }

                _sliceData.value = result
            } catch (e: Exception) {
                _sliceData.value = emptyList()
            }
        }
    }

    fun getColorForCategory(danhMuc: String): Color {
        return when (danhMuc.lowercase()) {
            "ăn uống" -> Color(0xFFE57373)    // đỏ nhạt
            "giải trí" -> Color(0xFFBA68C8)    // tím
            "mua sắm" -> Color(0xFF64B5F6)     // xanh dương
            "di chuyển" -> Color(0xFFFFD54F)   // vàng
            "học tập" -> Color(0xFF4DB6AC)     // xanh ngọc
            "thu nhập" -> Color(0xFF81C784)    // xanh lá
            else -> Color(
                red = (50..255).random(),
                green = (50..255).random(),
                blue = (50..255).random()
            ) // random màu nếu danh mục chưa được định nghĩa
        }
    }
    }
