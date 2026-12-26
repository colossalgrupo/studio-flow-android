package com.colossalgrupo.studioflow.ui.navigation

import android.net.Uri
import com.colossalgrupo.studioflow.ui.auth.CodePurpose

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Code : Screen("code/{purpose}/{email}") {
        fun route(purpose: CodePurpose, email: String) = "code/${purpose.name}/${Uri.encode(email)}"
    }
    data object Activated : Screen("activated")
    data object ForgotPassword : Screen("forgot_password")
    data object NewPassword : Screen("new_password/{email}/{code}") {
        fun route(email: String, code: String) = "new_password/${Uri.encode(email)}/$code"
    }
    data object PasswordChanged : Screen("password_changed")
    data object SessionExpired : Screen("session_expired")
    data object ClientHome : Screen("client_home")
}
