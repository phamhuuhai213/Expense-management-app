package com.example.a23iteb030.Repository


import com.example.a23iteb030.Model.Expense
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.suspendCancellableCoroutine

class FirebaseRepository {
    private val db = FirebaseDatabase.getInstance().getReference("expenses")
    private val dbUsers = FirebaseDatabase.getInstance().getReference("users")


    suspend fun getExpensesByMonth(userId: String, month: Int, year: Int): List<Expense> {
        return suspendCancellableCoroutine { continuation ->
            db.orderByChild("userID").equalTo(userId)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val filteredList = mutableListOf<Expense>()
                        for (child in snapshot.children) {
                            val item = child.getValue(Expense::class.java)
                            item?.let {
                                val parts = it.ngay?.split("/") // tach chuoi theo dau "/" tu "23/05/2025" thành ["23", "05", "2025"]
                                if (parts?.size == 3) {
                                    val itemMonth = parts[1].toIntOrNull() //chuyen doi thanh so
                                    val itemYear = parts[2].toIntOrNull()
                                    if (itemMonth == month && itemYear == year) {
                                        filteredList.add(it)
                                    }
                                }
                            }
                        }
                        continuation.resume(filteredList, null)
                    }
                    override fun onCancelled(error: DatabaseError) {
                        continuation.resume(emptyList(), null)
                    }
                })
        }
    }


    // lấy full
    fun getExpenseByUser(userID:String , callback: (List<Expense>) -> Unit){
        db.orderByChild("userID").equalTo(userID)
            .addValueEventListener(object : ValueEventListener{
                override fun onDataChange(snapshot: DataSnapshot){
                    val list = mutableListOf<Expense>()
                    for (child in snapshot.children){
                        val item = child.getValue(Expense::class.java)
                        item?.let {list.add(it)}
                    }
                    callback(list)
                }

                override fun onCancelled(error: DatabaseError) {
                }
            })
    }

    //  lấy id khoản thu chi
    fun getExpenseById(expenseId: String, callback: (Expense?) -> Unit) {
        db.child(expenseId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val expense = snapshot.getValue(Expense::class.java)
                    callback(expense)
                }
                override fun onCancelled(error: DatabaseError) {
                    callback(null)
                }
            })
    }

    fun addExpense(expense: Expense) {
        val id = db.push().key!!
        val newExpense = expense.copy(id = id)
        db.child(id).setValue(newExpense).addOnSuccessListener {
            updateWalletOnAdd(newExpense)
        }
    }

    private fun updateWalletOnAdd(expense: Expense) {
        val userRef = dbUsers.child(expense.userID).child("soTienTrongVi")
        userRef.get().addOnSuccessListener { snapshot ->
            val current = snapshot.getValue(Int::class.java) ?: 0
            val updated = if (expense.loai == "Thu") current + expense.soTien else current - expense.soTien
            userRef.setValue(updated)
        }
    }


    fun updateExpense(expense: Expense) {
        val expenseRef = db.child(expense.id)
        expenseRef.get().addOnSuccessListener { snapshot ->
            val oldExpense = snapshot.getValue(Expense::class.java)
            expenseRef.setValue(expense).addOnSuccessListener {
                if (oldExpense != null) {
                    updateWalletOnEdit(oldExpense, expense)
                }
            }
        }
    }

    private fun updateWalletOnEdit(old: Expense, new: Expense) {
        val userRef = dbUsers.child(new.userID).child("soTienTrongVi")
        userRef.get().addOnSuccessListener { snapshot ->
            val current = snapshot.getValue(Int::class.java) ?: 0

            val amountChange = when {
                old.loai == new.loai -> {
                    if (old.loai == "Thu") new.soTien - old.soTien else old.soTien - new.soTien
                }
                else -> {
                    if (old.loai == "Thu" && new.loai == "Chi") -old.soTien - new.soTien
                    else if (old.loai == "Chi" && new.loai == "Thu") old.soTien + new.soTien
                    else 0
                }
            }

            userRef.setValue(current + amountChange)
        }
    }

    fun deleteExpense(expenseId: String) {
        db.child(expenseId).get().addOnSuccessListener { snapshot ->
            val expense = snapshot.getValue(Expense::class.java)
            db.child(expenseId).removeValue().addOnSuccessListener {
                if (expense != null) {
                    updateWalletOnDelete(expense)
                }
            }
        }
    }

    private fun updateWalletOnDelete(expense: Expense) {
        val userRef = dbUsers.child(expense.userID).child("soTienTrongVi")
        userRef.get().addOnSuccessListener { snapshot ->
            val current = snapshot.getValue(Int::class.java) ?: 0
            val updated = if (expense.loai == "Thu") current - expense.soTien else current + expense.soTien
            userRef.setValue(updated)
        }
    }


}
