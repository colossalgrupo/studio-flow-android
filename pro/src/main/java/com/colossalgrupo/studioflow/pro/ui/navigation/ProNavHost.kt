package com.colossalgrupo.studioflow.pro.ui.navigation

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockClock
import androidx.compose.material.icons.outlined.LinkOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.colossalgrupo.studioflow.pro.R
import com.colossalgrupo.studioflow.pro.data.ProRepository
import com.colossalgrupo.studioflow.pro.data.remote.SessionEvents
import com.colossalgrupo.studioflow.pro.ui.auth.CreatePasswordScreen
import com.colossalgrupo.studioflow.pro.ui.auth.FirstAccessScreen
import com.colossalgrupo.studioflow.pro.ui.auth.ForgotPasswordScreen
import com.colossalgrupo.studioflow.pro.ui.auth.LoginScreen
import com.colossalgrupo.studioflow.pro.ui.auth.NewPasswordScreen
import com.colossalgrupo.studioflow.pro.ui.components.AppButton
import com.colossalgrupo.studioflow.pro.ui.components.ButtonKind
import com.colossalgrupo.studioflow.pro.ui.components.ResultScreen
import com.colossalgrupo.studioflow.pro.ui.home.HomeScreen
import com.colossalgrupo.studioflow.pro.ui.theme.BrandGradient
import com.colossalgrupo.studioflow.pro.ui.theme.TealDeep
import org.koin.compose.koinInject

private object Route {
    const val WELCOME = "welcome"
    const val FIRST_ACCESS = "first_access"
    const val CREATE_PASSWORD = "create_password/{email}/{code}/{establishment}"
    const val DONE = "done/{name}/{establishment}"
    const val LOGIN = "login"
    const val FORGOT = "forgot_password"
    const val NEW_PASSWORD = "new_password/{email}"
    const val PASSWORD_CHANGED = "password_changed"
    const val INVALID_CODE = "invalid_code"
    const val ACCESS_ENDED = "access_ended"
    const val SESSION_EXPIRED = "session_expired"
    const val HOME = "home"
}

@Composable
fun ProNavHost(
    navController: NavHostController = rememberNavController(),
    sessionEvents: SessionEvents = koinInject(),
    repository: ProRepository = koinInject()
) {
    /** Vai para um destino e descarta tudo o que estava na pilha. */
    fun restartAt(route: String) {
        navController.navigate(route) { popUpTo(navController.graph.id) { inclusive = true } }
    }

    LaunchedEffect(Unit) {
        sessionEvents.expirations.collect { restartAt(Route.SESSION_EXPIRED) }
    }

    NavHost(navController, startDestination = if (repository.hasSession()) Route.HOME else Route.WELCOME) {

        composable(Route.WELCOME) {
            WelcomeScreen(
                onSignIn = { navController.navigate(Route.LOGIN) },
                onFirstAccess = { navController.navigate(Route.FIRST_ACCESS) }
            )
        }

        composable(Route.FIRST_ACCESS) {
            FirstAccessScreen(
                onValid = { email, code, establishment ->
                    navController.navigate("create_password/${Uri.encode(email)}/$code/${Uri.encode(establishment)}")
                },
                onInvalidCode = { navController.navigate(Route.INVALID_CODE) }
            )
        }

        composable(Route.CREATE_PASSWORD) { entry ->
            val establishment = entry.arguments?.getString("establishment").orEmpty()
            CreatePasswordScreen(
                email = entry.arguments?.getString("email").orEmpty(),
                code = entry.arguments?.getString("code").orEmpty(),
                onBack = { navController.popBackStack() },
                onCreated = { name -> restartAt("done/${Uri.encode(name)}/${Uri.encode(establishment)}") },
                onInvalidCode = { navController.navigate(Route.INVALID_CODE) }
            )
        }

        composable(Route.DONE) { entry ->
            val name = entry.arguments?.getString("name").orEmpty().substringBefore(' ')
            val establishment = entry.arguments?.getString("establishment").orEmpty()
            ResultScreen(
                icon = Icons.Outlined.Check,
                title = "Tudo pronto, $name!",
                message = "Sua agenda na $establishment já está disponível.",
                success = true
            ) {
                AppButton("Ver minha agenda") { restartAt(Route.HOME) }
            }
        }

        composable(Route.INVALID_CODE) {
            ResultScreen(
                icon = Icons.Outlined.LinkOff,
                title = "Este código não vale mais",
                message = "Ele já foi usado, passou do prazo ou não confere com o e-mail. " +
                    "Peça ao responsável pelo estabelecimento para reenviar o convite."
            ) {
                AppButton("Tentar outro código") { restartAt(Route.FIRST_ACCESS) }
                AppButton("Já tenho senha", kind = ButtonKind.TEXT) { restartAt(Route.LOGIN) }
            }
        }

        composable(Route.LOGIN) {
            LoginScreen(
                onSignedIn = { restartAt(Route.HOME) },
                onForgotPassword = { navController.navigate(Route.FORGOT) },
                onFirstAccess = { navController.navigate(Route.FIRST_ACCESS) },
                onAccessEnded = { restartAt(Route.ACCESS_ENDED) }
            )
        }

        composable(Route.FORGOT) {
            ForgotPasswordScreen(
                onBack = { navController.popBackStack() },
                onCodeSent = { navController.navigate("new_password/${Uri.encode(it)}") }
            )
        }

        composable(Route.NEW_PASSWORD) { entry ->
            NewPasswordScreen(
                email = entry.arguments?.getString("email").orEmpty(),
                onBack = { navController.popBackStack() },
                onSaved = { restartAt(Route.PASSWORD_CHANGED) }
            )
        }

        composable(Route.PASSWORD_CHANGED) {
            ResultScreen(
                icon = Icons.Outlined.Check,
                title = "Senha alterada",
                message = "Use a nova senha para entrar.",
                success = true
            ) {
                AppButton("Ir para o login") { restartAt(Route.LOGIN) }
            }
        }

        composable(Route.ACCESS_ENDED) {
            ResultScreen(
                icon = Icons.Outlined.Lock,
                title = "Seu acesso foi encerrado",
                message = "O estabelecimento desativou seu cadastro. Em caso de dúvida, fale com o responsável."
            ) {
                AppButton("Voltar ao início") { restartAt(Route.WELCOME) }
            }
        }

        composable(Route.SESSION_EXPIRED) {
            ResultScreen(
                icon = Icons.Outlined.LockClock,
                title = "Sua sessão expirou",
                message = "Por segurança, entre novamente para continuar."
            ) {
                AppButton("Entrar novamente") { restartAt(Route.LOGIN) }
            }
        }

        composable(Route.HOME) {
            HomeScreen(
                onChangePassword = { navController.navigate(Route.FORGOT) },
                onLoggedOut = { restartAt(Route.WELCOME) }
            )
        }
    }
}

@Composable
private fun WelcomeScreen(onSignIn: () -> Unit, onFirstAccess: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(BrandGradient).navigationBarsPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Image(painterResource(R.drawable.ic_logo_mark_white), contentDescription = null, modifier = Modifier.size(140.dp))
            Text("Studio Schedulle", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            Text(
                "PROFISSIONAL",
                modifier = Modifier.clip(CircleShape).background(Color.White).padding(horizontal = 14.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelSmall,
                color = TealDeep
            )
        }
        Spacer(Modifier.weight(1f))
        AppButton("Entrar", kind = ButtonKind.SECONDARY, onClick = onSignIn)
        Text(
            "Primeiro acesso",
            modifier = Modifier.padding(top = 8.dp).clickable(role = Role.Button, onClick = onFirstAccess).padding(14.dp),
            style = MaterialTheme.typography.labelLarge,
            color = Color.White
        )
    }
}
