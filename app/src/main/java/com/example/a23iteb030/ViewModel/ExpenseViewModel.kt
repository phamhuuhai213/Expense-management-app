package com.example.a23iteb030.ViewModel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a23iteb030.Model.Expense
import kotlinx.coroutines.launch
import com.example.a23iteb030.Repository.FirebaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.time.YearMonth

class ExpenseViewModel(private val repository: FirebaseRepository) : ViewModel() {
    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

    private val _selectedMonth = MutableStateFlow(LocalDate.now().monthValue)
    val selectedMonth: StateFlow<Int> = _selectedMonth.asStateFlow()

    private val _selectedYear = MutableStateFlow(LocalDate.now().year)
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    private val _tongThu = MutableStateFlow(0)
    val tongThu: StateFlow<Int> = _tongThu.asStateFlow()

    private val _tongChi = MutableStateFlow(0)
    val tongChi: StateFlow<Int> = _tongChi.asStateFlow()

    private val _soDuCuoi = MutableStateFlow(0)
    val soDuCuoi: StateFlow<Int> = _soDuCuoi.asStateFlow()

    fun setCurrentMonth() {
        val now = LocalDate.now()
        _selectedMonth.value = now.monthValue
        _selectedYear.value = now.year
    }

    fun loadExpenseByMonth(userId: String) {
        viewModelScope.launch {
            val list = repository.getExpensesByMonth(userId, _selectedMonth.value, _selectedYear.value)
            _expenses.value = list

            val thu = list.filter { it.loai == "Thu" }.sumOf { it.soTien }
            val chi = list.filter { it.loai == "Chi" }.sumOf { it.soTien }
            _tongThu.value = thu
            _tongChi.value = chi
            _soDuCuoi.value = thu - chi
        }
    }


    fun goToPreviousMonth(userId: String) {
        val current = YearMonth.of(_selectedYear.value, _selectedMonth.value).minusMonths(1)
        _selectedMonth.value = current.monthValue
        _selectedYear.value = current.year
        loadExpenseByMonth(userId)
    }


    fun goToNextMonth(userId: String) {
        val current = YearMonth.of(_selectedYear.value, _selectedMonth.value)
        val nextMonth = current.plusMonths(1)

        val now = YearMonth.now()
        if (nextMonth.isAfter(now)) {
            return
        }
        _selectedMonth.value = nextMonth.monthValue
        _selectedYear.value = nextMonth.year

        loadExpenseByMonth(userId)
    }



    fun loadExpense(userID: String) {
        viewModelScope.launch {
            repository.getExpenseByUser(userID) { list ->
                _expenses.value = list

                val thu = list.filter { it.loai == "Thu" }.sumOf { it.soTien }
                val chi = list.filter { it.loai == "Chi" }.sumOf { it.soTien }
                val sodu = thu - chi

                _tongThu.value = thu
                _tongChi.value = chi
                _soDuCuoi.value = thu - chi
            }
        }
    }

    fun getExpenseById(expenseId: String, callback: (Expense?) -> Unit) {
        viewModelScope.launch {
            repository.getExpenseById(expenseId, callback)
        }
    }


    fun addExpense(expense : Expense){
        viewModelScope.launch {
            repository.addExpense(expense)
        }
    }

    fun updateExpense(expense: Expense){
        viewModelScope.launch {
            repository.updateExpense(expense)
        }
    }

    fun deleteExpense(expenseId: String){
        viewModelScope.launch {
            repository.deleteExpense(expenseId)
        }
    }



}
