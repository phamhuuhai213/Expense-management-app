package com.example.a23iteb030


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.rememberNavController
import com.example.a23iteb030.ui.theme._23ITEB030Theme
import com.example.a23iteb030.Navigation.NavHostConfig
import com.example.a23iteb030.Repository.FirebaseRepository
import com.example.a23iteb030.ViewModel.ExpenseViewModel


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = FirebaseRepository()
        val viewModel = ExpenseViewModel(repository)

        setContent {
            _23ITEB030Theme {
                val navController = rememberNavController()

                NavHostConfig(
                    navController = navController,
                    viewModel = viewModel,
                )
            }
        }
    }
}

