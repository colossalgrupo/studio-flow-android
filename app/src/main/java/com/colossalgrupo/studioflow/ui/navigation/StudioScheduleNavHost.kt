package com.colossalgrupo.studioflow.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.colossalgrupo.studioflow.data.remote.SessionEvents
import com.colossalgrupo.studioflow.domain.repository.SessionState
import com.colossalgrupo.studioflow.ui.auth.CodePurpose
import com.colossalgrupo.studioflow.ui.auth.CodeScreen
import com.colossalgrupo.studioflow.ui.auth.ForgotPasswordScreen
import com.colossalgrupo.studioflow.ui.auth.LoginScreen
import com.colossalgrupo.studioflow.ui.auth.NewPasswordScreen
import com.colossalgrupo.studioflow.ui.auth.RegisterScreen
import com.colossalgrupo.studioflow.ui.auth.StatusScreen
import com.colossalgrupo.studioflow.ui.client.ClientHomeScreen
import com.colossalgrupo.studioflow.ui.splash.SplashScreen
import org.koin.compose.koinInject

@Composable
fun StudioScheduleNavHost(
    navController: NavHostController = rememberNavController(),
    sessionEvents: SessionEvents = koinInject()
) {
    /** Vai para um destino e descarta tudo o que estava na pilha. */
    fun restartAt(route: String) {
        navController.navigate(route) { popUpTo(navController.graph.id) { inclusive = true } }
    }

    LaunchedEffect(Unit) {
        sessionEvents.expirations.collect { restartAt(Screen.SessionExpired.route) }
    }

    NavHost(navController = navController, startDestination = Screen.Splash.route) {

        composable(Screen.Splash.route) {
            SplashScreen(
                onFinished = { session ->
                    restartAt(
                        when (session) {
                            SessionState.ACTIVE -> Screen.ClientHome.route
                            SessionState.EXPIRED -> Screen.SessionExpired.route
                            SessionState.NONE -> Screen.Login.route
                        }
                    )
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onSignedIn = { restartAt(Screen.ClientHome.route) },
                onRegister = { navController.navigate(Screen.Register.route) },
                onForgotPassword = { navController.navigate(Screen.ForgotPassword.route) },
                onEmailNotVerified = { navController.navigate(Screen.Code.route(CodePurpose.SIGN_UP, it)) }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onBack = { navController.popBackStack() },
                onCodeSent = { navController.navigate(Screen.Code.route(CodePurpose.SIGN_UP, it)) },
                onSignedIn = { restartAt(Screen.ClientHome.route) }
            )
        }

        composable(Screen.Code.route) { entry ->
            val purpose = CodePurpose.valueOf(entry.arguments?.getString("purpose").orEmpty())
            val email = entry.arguments?.getString("email").orEmpty()
            CodeScreen(
                purpose = purpose,
                email = email,
                onBack = { navController.popBackStack() },
                onConfirmed = { code ->
                    when (purpose) {
                        CodePurpose.SIGN_UP -> restartAt(Screen.Activated.route)
                        CodePurpose.PASSWORD -> navController.navigate(Screen.NewPassword.route(email, code))
                    }
                }
            )
        }

        composable(Screen.Activated.route) {
            StatusScreen(
                icon = Icons.Filled.CheckCircle,
                title = "Conta ativada",
                message = "Seu e-mail foi confirmado. Agora é só escolher onde agendar.",
                action = "Começar",
                onAction = { restartAt(Screen.ClientHome.route) }
            )
        }

        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                onBack = { navController.popBackStack() },
                onCodeSent = { navController.navigate(Screen.Code.route(CodePurpose.PASSWORD, it)) }
            )
        }

        composable(Screen.NewPassword.route) { entry ->
            NewPasswordScreen(
                email = entry.arguments?.getString("email").orEmpty(),
                code = entry.arguments?.getString("code").orEmpty(),
                onBack = { navController.popBackStack() },
                onSaved = { restartAt(Screen.PasswordChanged.route) }
            )
        }

        composable(Screen.PasswordChanged.route) {
            StatusScreen(
                icon = Icons.Filled.CheckCircle,
                title = "Senha alterada",
                message = "Entre com a sua nova senha.",
                action = "Ir para o login",
                onAction = { restartAt(Screen.Login.route) }
            )
        }

        composable(Screen.SessionExpired.route) {
            StatusScreen(
                icon = Icons.Filled.Lock,
                title = "Sua sessão expirou",
                message = "Por segurança, entre de novo para continuar.",
                action = "Entrar novamente",
                onAction = { restartAt(Screen.Login.route) }
            )
        }

        composable(Screen.ClientHome.route) {
            ClientHomeScreen(onLoggedOut = { restartAt(Screen.Login.route) })
        }
    }
}
