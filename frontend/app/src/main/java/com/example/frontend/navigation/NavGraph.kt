    package com.example.frontend.navigation

    import android.app.Application
    import androidx.compose.runtime.Composable
    import androidx.compose.ui.platform.LocalContext
    import androidx.lifecycle.viewmodel.compose.viewModel
    import androidx.navigation.NavType
    import androidx.navigation.compose.NavHost
    import androidx.navigation.compose.composable
    import androidx.navigation.compose.rememberNavController
    import androidx.navigation.navArgument
    import com.example.frontend.screens.ChatScreen
    import com.example.frontend.screens.LoginScreen
    import com.example.frontend.screens.RegisterScreen
    import com.example.frontend.screens.UserListScreen
    import com.example.frontend.viewModel.AuthViewModel
    import com.example.frontend.viewModel.ChatViewModel
    import com.example.frontend.viewModel.UserListViewModel
    import com.example.frontend.viewModel.UserListViewModelFactory




    @Composable
    fun NavGraph() {
        val navController = rememberNavController()
        val authViewModel: AuthViewModel = viewModel()
        val chatViewModel: ChatViewModel = viewModel()
        val startDestination = if (authViewModel.getSavedToken() != null) Routes.USERS else Routes.LOGIN

        NavHost(navController = navController, startDestination = startDestination) {
            composable(Routes.LOGIN) {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = {
                        authViewModel.getSavedToken()?.let { token ->
                            authViewModel.getSavedUserId()?.let { userId ->
                                chatViewModel.refreshSession(token, userId)
                            }
                        }
                        navController.navigate(Routes.USERS) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
                )
            }

            composable(Routes.REGISTER) {
                RegisterScreen(
                    viewModel = authViewModel,
                    onRegisterSuccess = {
                        authViewModel.getSavedToken()?.let { token ->
                            authViewModel.getSavedUserId()?.let { userId ->
                                chatViewModel.refreshSession(token, userId)
                            }
                        }
                        navController.navigate(Routes.USERS) {
                            popUpTo(Routes.REGISTER) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.REGISTER) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.USERS) {
                val appContext = LocalContext.current.applicationContext as Application
                val userListViewModel: UserListViewModel = viewModel(
                    factory = UserListViewModelFactory(appContext, authViewModel)
                )
                UserListScreen(
                    viewModel = userListViewModel,
                    onUserClick = { user ->
                        navController.navigate(Routes.chat(user.id))
                    },
                    onLogout = {
                        chatViewModel.onLogout()
                        authViewModel.logout()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.USERS) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = Routes.CHAT,
                arguments = listOf(navArgument("userId") { type = NavType.StringType })
            ) { backStackEntry ->
                val otherUserId = backStackEntry.arguments?.getString("userId") ?: ""
                ChatScreen(
                    viewModel = chatViewModel,
                    currentUserId = authViewModel.getSavedUserId() ?: "",
                    otherUserId = otherUserId,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }