package com.example.movie

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.movie.auth.ForgotPasswordScreen
import com.example.movie.auth.ForgotPasswordUiState
import com.example.movie.auth.Login
import com.example.movie.auth.Register
import com.example.movie.auth.SplashScreen
import com.example.movie.auth.UserDetailScreen
import com.example.movie.screens.resetPassword.EnterOtpScreen
import com.example.movie.screens.resetPassword.NewPasswordScreen

@Composable
fun RootNav(innerPadding: PaddingValues) {
    val rootNavController = rememberNavController()

    val navBackStackEntry by rootNavController.currentBackStackEntryAsState()

    NavHost(
        navController = rootNavController,
        startDestination = Screens.Login.route

    ) {

        composable(Screens.Splash.route){
            SplashScreen(rootNavController)
        }


        composable(Screens.Register.route){
            Register(
                rootNavController,
                onNavigateToLogin = { rootNavController.navigate(Screens.Login.route) }

            )
        }

        composable(Screens.Login.route){
            Login(
                rootNavController
            , onSignupClicked = { rootNavController.navigate(Screens.Register.route) }

            )
        }

        composable("forgot_password"){
            ForgotPasswordScreen(

                rootNavController,
                email = "",
                onEmailChange = {},
                otp = "",
                onOtpChange = {},
                uiState = ForgotPasswordUiState.Idle,
                onSendOtpClick = {},
                onVerifyOtpClick = {},
                onResendOtpClick = {},
                onBackToLoginClick = {},
                onOtpVerifiedNavigate = {}
                )
        }

        composable(Screens.UserDetailScreen.route){
            UserDetailScreen(rootNavController)
        }

        composable("enter_otp") {



            EnterOtpScreen(
                rootNavController = rootNavController,
            )
        }

        composable( "new_pass") {

            NewPasswordScreen(
                rootNavController = rootNavController,
            )
        }

        composable(Screens.MainScreen.route){
            MainScreen(
                rootNavController,
                innerPadding,

                onLogout = {
                    rootNavController.navigate("login") {
                        popUpTo("main") { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onAccountDeleted = {
                    rootNavController.navigate("signup") {
                        popUpTo("main") { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )

        }

    }

}