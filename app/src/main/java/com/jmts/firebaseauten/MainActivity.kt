package com.jmts.firebaseauten

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jmts.firebaseauten.data.AuthRepository
import com.jmts.firebaseauten.data.DataStoreManager
import com.jmts.firebaseauten.ui.screens.HomeScreen
import com.jmts.firebaseauten.ui.screens.LoginScreen
import com.jmts.firebaseauten.ui.screens.RegisterScreen
import com.jmts.firebaseauten.viewmodel.AuthViewModel
import com.jmts.firebaseauten.viewmodel.AuthViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Creación manual de dependencias
        val dataStoreManager = DataStoreManager(applicationContext)
        val repository = AuthRepository(dataStoreManager)
        val factory = AuthViewModelFactory(repository)

        setContent {
            MaterialTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    AppNavigation(factory)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(factory: AuthViewModelFactory) {
    val navController = rememberNavController()
    val viewModel: AuthViewModel = viewModel(factory = factory)

    // Obtenemos el estado de sesión (null significa que aún está cargando el dato del DataStore)
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()

    if (isLoggedIn == null) {
        // Pantalla de carga mientras se lee el DataStore
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        val startDestination = if (isLoggedIn == true) "home" else "login"

        NavHost(navController = navController, startDestination = startDestination) {
            composable("login") {
                LoginScreen(
                    viewModel = viewModel,
                    onNavigateToRegister = { navController.navigate("register") },
                    onLoginSuccess = {
                        // Navegamos y limpiamos el backstack para que no pueda volver al login con el botón de atrás
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                )
            }
            composable("register") {
                RegisterScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onRegisterSuccess = {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                )
            }
            composable("home") {
                HomeScreen(
                    viewModel = viewModel,
                    onLogoutSuccess = {
                        navController.navigate("login") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}