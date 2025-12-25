package dcs.todoapp

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dcs.todoapp.screens.AddTodoScreen
import dcs.todoapp.screens.HomeScreen
import dcs.todoapp.screens.SignInScreen
import dcs.todoapp.screens.SignUpScreen
import dcs.todoapp.screens.SplashScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {

        composable("splash") {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate("home") {
                        popUpTo("splash") { inclusive = true }
                    }
                },
                onNavigateToSignIn = {
                    navController.navigate("signin") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }

        composable("signin") {
            SignInScreen(
                onNavigateToHome = {
                    navController.navigate("home") {
                        popUpTo("signin") { inclusive = true }
                    }
                },
                onNavigateToSignUp = {
                    navController.navigate("signup")
                }
            )
        }

        composable("signup") {
            SignUpScreen(
                onNavigateToHome = {
                    navController.navigate("home") {
                        popUpTo("signup") { inclusive = true }
                    }
                },
                onNavigateToSignIn = {
                    navController.navigate("signin")
                }
            )
        }

        composable("home") {
            HomeScreen(
                onNavigateToAddTodo = {
                    navController.navigate("addTodo")
                },
                onNavigateToSignIn = {
                    navController.navigate("signin") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }

        composable("addTodo") {
            AddTodoScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToSignIn = {
                    navController.navigate("signin") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
    }
}