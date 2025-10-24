package com.example.leafyandroid.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.leafyandroid.ui.theme.LeafyAndroidTheme
// NOTA: O resto das classes (ViewModel, Screens) não precisam de imports, pois estão no mesmo pacote 'ui'.

// Classe de Rotas (Definida para compilação)
sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Welcome : Screen("welcome")
    object Login : Screen("login")
    object Cadastro : Screen("cadastro")
    object MandatoryModules : Screen("mandatory_modules")
    object MainEstudante : Screen("main_estudante")
    object MainEducador : Screen("main_educador")
}


class MainActivity : ComponentActivity() {

    // Injeta o ViewModel
    private val appViewModel: AppDataStoreViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LeafyAndroidTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppHost(viewModel = appViewModel)
                }
            }
        }
    }
}

// O Composável principal que gerencia as telas
@Composable
fun AppHost(viewModel: AppDataStoreViewModel) {
    val navController = rememberNavController()
    val isAuthenticated by viewModel.auth.currentUser.collectAsState(initial = null)
    val userRole by viewModel.userRole.collectAsState(initial = null)

    NavHost(
        navController = navController,
        startDestination = Screen.Welcome.route
    ) {
        composable(Screen.Welcome.route) {
            // A TELA DE WELCOME ESTÁ NO AuthScreens.kt
            WelcomeScreenCompose(navController = navController, viewModel = viewModel)
        }
        composable(Screen.Login.route) { Text("Login Screen Placeholder") }
        composable(Screen.Cadastro.route) { Text("Cadastro Screen Placeholder") }
        composable(Screen.MandatoryModules.route) { Text("Módulos Obrigatórios Placeholder") }
        composable(Screen.MainEstudante.route) { Text("Estudante Main Screen Placeholder") }
        composable(Screen.MainEducador.route) { Text("Educador Main Screen Placeholder") }
    }
}

// Composável de placeholder
@Composable
fun Text(text: String) {
    androidx.compose.material3.Text(
        text = text,
        modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center)
    )
}