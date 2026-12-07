package com.faiz.ternakku.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.faiz.ternakku.data.local.TokenManager
import com.faiz.ternakku.data.remote.RetrofitClient
import com.faiz.ternakku.data.repository.AuthRepository
import com.faiz.ternakku.data.repository.HewanRepository
import com.faiz.ternakku.ui.screen.HewanFormScreen
import com.faiz.ternakku.ui.screen.HewanDetailScreen
import com.faiz.ternakku.ui.screen.HewanListScreen
import com.faiz.ternakku.ui.screen.LoginScreen
import com.faiz.ternakku.ui.screen.RegisterScreen
import com.faiz.ternakku.viewmodel.AuthViewModel
import com.faiz.ternakku.viewmodel.AuthViewModelFactory
import com.faiz.ternakku.viewmodel.HewanViewModel
import com.faiz.ternakku.viewmodel.HewanViewModelFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val FarmGreen = Color(0xFF2E7D32)
private val FarmBackground = Color(0xFFF2F7EF)

@Composable
fun AppNavHost() {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context.applicationContext) }
    val navController = rememberNavController()
    val coroutineScope = rememberCoroutineScope()
    var hewanSuccessMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var loginNotice by rememberSaveable { mutableStateOf<String?>(null) }

    var startDestination by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(tokenManager) {
        startDestination = try {
            if (tokenManager.getToken().first().isNullOrBlank()) {
                Screen.Login.route
            } else {
                Screen.Home.route
            }
        } catch (_: Exception) {
            Screen.Login.route
        }
    }

    val apiService = remember(tokenManager) {
        RetrofitClient.createApiService(tokenManager)
    }
    val authRepository = remember(apiService) { AuthRepository(apiService) }
    val authViewModelFactory = remember(authRepository, tokenManager) {
        AuthViewModelFactory(authRepository, tokenManager)
    }
    val authViewModel: AuthViewModel = viewModel(factory = authViewModelFactory)
    val hewanRepository = remember(apiService) { HewanRepository(apiService) }
    val hewanViewModelFactory = remember(hewanRepository) {
        HewanViewModelFactory(hewanRepository)
    }
    val hewanViewModel: HewanViewModel = viewModel(factory = hewanViewModelFactory)
    val hewanState by hewanViewModel.uiState.collectAsState()

    LaunchedEffect(hewanState.sessionExpired, startDestination) {
        if (hewanState.sessionExpired && startDestination != null) {
            try {
                tokenManager.clearToken()
            } catch (_: Exception) {
                // Continue to login even if local token cleanup fails.
            }
            authViewModel.resetState()
            loginNotice = "Sesi berakhir, silakan login kembali"
            navController.navigate(Screen.Login.route) {
                popUpTo(Screen.RootRoute) { inclusive = true }
                launchSingleTop = true
            }
            hewanViewModel.clearSessionExpired()
        }
    }

    if (startDestination == null) {
        Surface(modifier = Modifier.fillMaxSize(), color = FarmBackground) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(color = FarmGreen)
            }
        }
        return
    }

    NavHost(
        navController = navController,
        startDestination = startDestination!!,
        route = Screen.RootRoute
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                state = authViewModel.uiState,
                onLogin = authViewModel::login,
                onNavigateToRegister = {
                    authViewModel.resetState()
                    navController.navigate(Screen.Register.route)
                },
                onLoginSuccess = {
                    hewanViewModel.clearSessionExpired()
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                noticeMessage = loginNotice,
                onNoticeShown = { loginNotice = null }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                state = authViewModel.uiState,
                onRegister = authViewModel::register,
                onNavigateToLogin = {
                    authViewModel.resetState()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HewanListScreen(
                state = hewanState,
                onSearchQueryChange = hewanViewModel::onSearchQueryChange,
                onLoadHewan = hewanViewModel::loadHewan,
                onRefresh = hewanViewModel::loadHewan,
                onRetry = hewanViewModel::loadHewan,
                onAddHewan = { navController.navigate(Screen.HewanForm.route) },
                onHewanClick = { id -> navController.navigate(Screen.hewanDetail(id)) },
                successMessage = hewanSuccessMessage,
                onSuccessMessageShown = { hewanSuccessMessage = null },
                onLogout = {
                    coroutineScope.launch {
                        tokenManager.clearToken()
                        authViewModel.resetState()
                        hewanViewModel.clearSessionExpired()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.RootRoute) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable(
            route = Screen.HewanDetail.route,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("id") ?: 0
            HewanDetailDestination(
                id = hewanId,
                hewanViewModel = hewanViewModel,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Screen.hewanFormEdit(hewanId)) },
                onDeleteSuccess = { message ->
                    hewanSuccessMessage = message
                    navController.popBackStack()
                },
                onNotFound = { message ->
                    hewanSuccessMessage = message
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.HewanForm.route) {
            HewanFormDestination(
                id = null,
                hewanViewModel = hewanViewModel,
                onBack = { navController.popBackStack() },
                onSaveSuccess = { message ->
                    hewanSuccessMessage = message
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.HewanFormEdit.route,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            HewanFormDestination(
                id = backStackEntry.arguments?.getInt("id"),
                hewanViewModel = hewanViewModel,
                onBack = { navController.popBackStack() },
                onSaveSuccess = { message ->
                    hewanSuccessMessage = message
                    navController.popBackStack()
                }
            )
        }
    }
}

@Composable
private fun HewanFormDestination(
    id: Int?,
    hewanViewModel: HewanViewModel,
    onBack: () -> Unit,
    onSaveSuccess: (String) -> Unit
) {
    val state by hewanViewModel.uiState.collectAsState()
    HewanFormScreen(
        id = id,
        state = state,
        events = hewanViewModel.events,
        onGetById = hewanViewModel::getById,
        onCreateHewan = hewanViewModel::createHewan,
        onUpdateHewan = hewanViewModel::updateHewan,
        onBack = onBack,
        onSaveSuccess = onSaveSuccess
    )
}

@Composable
private fun HewanDetailDestination(
    id: Int,
    hewanViewModel: HewanViewModel,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDeleteSuccess: (String) -> Unit,
    onNotFound: (String) -> Unit
) {
    val state by hewanViewModel.uiState.collectAsState()
    HewanDetailScreen(
        id = id,
        state = state,
        events = hewanViewModel.events,
        onLoad = hewanViewModel::getById,
        onEdit = onEdit,
        onDelete = hewanViewModel::deleteHewan,
        onBack = onBack,
        onDeleteSuccess = onDeleteSuccess,
        onNotFound = onNotFound
    )
}
