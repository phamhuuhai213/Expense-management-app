package com.example.a23iteb030.Repository

import com.example.a23iteb030.Model.Expense
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class AnalysisRepository {

    private val db = FirebaseDatabase.getInstance().getReference("expenses")
    private val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")


    suspend fun getKhoanThuChiTrongKhoangNgay(
        startDate: LocalDate,
        endDate: LocalDate,
        loai: String // thêm tham số này: "Thu" hoặc "Chi"
    ): List<Expense> {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return emptyList()

        return suspendCoroutine { cont ->
            db.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = snapshot.children.mapNotNull {
                        it.getValue(Expense::class.java)
                    }.filter {
                        it.userID == userId && it.loai == loai && try {
                            val date = LocalDate.parse(it.ngay, formatter)
                            !date.isBefore(startDate) && !date.isAfter(endDate)
                        } catch (e: Exception) {
                            false
                        }
                    }
                    cont.resume(list)
                }

                override fun onCancelled(error: DatabaseError) {
                    cont.resume(emptyList())
                }
            })
        }
    }
}
