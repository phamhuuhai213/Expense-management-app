package com.example.a23iteb030.Navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.a23iteb030.Screen.Home.AddExpenseScreen
import com.example.a23iteb030.Screen.Home.HomeScreen
import com.example.a23iteb030.Screen.Login_Register.LoginScreen
import com.example.a23iteb030.ViewModel.AuthViewModel
import com.example.a23iteb030.ViewModel.ExpenseViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a23iteb030.Screen.Analysis.AnalysisScreen
import com.example.a23iteb030.Screen.ChangepPasswordScreen
import com.example.a23iteb030.Screen.Home.EditExpenseScreen
import com.example.a23iteb030.Screen.Profile.ProfileScreen
import com.example.a23iteb030.Screen.Login_Register.RegisterScreen
import com.example.a23iteb030.ViewModel.AnalysisViewModel
import com.example.a23iteb030.ViewModel.ProfileViewModel
import com.example.calendarui.CalendarScreen


@Composable
fun NavHostConfig(
    navController: NavHostController,
    viewModel: ExpenseViewModel
) {

    val authViewModel: AuthViewModel = viewModel()
    val profileViewModel: ProfileViewModel = viewModel()
    val analysisViewModel: AnalysisViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(navController = navController, viewModel = authViewModel)
        }
        composable("register") {
            RegisterScreen(navController = navController, viewModel = authViewModel)
        }
        composable("home") {
            HomeScreen(navController = navController, viewModel = viewModel)
        }
        composable("calendar") {
            CalendarScreen(navController = navController, viewModel =viewModel)
        }
        composable("analysis") {
            AnalysisScreen(navController = navController, viewModel = analysisViewModel)
        }
        composable("profile") {
            ProfileScreen(navController = navController, viewModel =  profileViewModel)
        }
        composable("changepassword"){
            ChangepPasswordScreen(navController = navController, viewModel =  viewModel())
        }
        composable("add_expense") {
            AddExpenseScreen(navController = navController, viewModel = viewModel)
        }
        composable("edit_expense/{expenseId}") { backStackEntry ->
            val expenseId = backStackEntry.arguments?.getString("expenseId") ?: return@composable
            EditExpenseScreen(
                navController = navController,
                viewModel = viewModel,
                expenseId = expenseId
            )
        }
    }
}


