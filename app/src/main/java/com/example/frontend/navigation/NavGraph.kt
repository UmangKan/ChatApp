    package com.example.frontend.navigation

    import androidx.compose.runtime.Composable
    import androidx.lifecycle.viewmodel.compose.viewModel
    import androidx.navigation.compose.NavHost
    import androidx.navigation.compose.composable
    import androidx.navigation.compose.rememberNavController
    import com.example.frontend.screens.ChatScreen
    import com.example.frontend.screens.LoginScreen
    import com.example.frontend.screens.RegisterScreen
    import com.example.frontend.viewModel.AuthViewModel
    import com.example.frontend.viewModel.ChatViewModel


    @Composable
    fun NavGraph() {
        val navController = rememberNavController()
        val authViewModel: AuthViewModel = viewModel()
        val chatViewModel: ChatViewModel = viewModel()

        NavHost(
            navController = navController,
            startDestination = "login"
        ) {
            composable("login") {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate("chat") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {  // <-- ADD THIS
                        navController.navigate("register")
                    }
                )
            }

            composable("chat") {
                ChatScreen(
                    viewModel = chatViewModel,
                    currentUserId = authViewModel.getSavedUserId() ?: "",
                    otherUserId = "other_user_id" // Replace with actual user selection
                )
            }
            composable("register") {
                RegisterScreen(
                    viewModel = authViewModel,
                    onRegisterSuccess = {
                        navController.navigate("chat") {
                            popUpTo("register") { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.navigate("login") {
                            popUpTo("register") { inclusive = true }
                        }
                    }
                )
            }
        }
    }