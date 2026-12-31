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
    data object Onboarding : Screen("onboarding")
    data object Home : Screen("home")
    data object Location : Screen("location")
    data object Place : Screen("place/{id}") {
        fun route(id: String) = "place/$id"
    }
    data object Service : Screen("service")
    data object Professional : Screen("professional")
    data object DateTime : Screen("date_time")
    data object Review : Screen("review")
    data object Payment : Screen("payment/{id}") {
        fun route(id: String) = "payment/$id"
    }
    data object Card : Screen("card/{id}") {
        fun route(id: String) = "card/$id"
    }

    data object SavedCard : Screen("saved_card/{id}") {
        fun route(id: String) = "saved_card/$id"
    }

    data object PaymentWait : Screen("payment_wait/{id}") {
        fun route(id: String) = "payment_wait/$id"
    }
    data object Success : Screen("success/{id}") {
        fun route(id: String) = "success/$id"
    }
    data object Detail : Screen("appointment/{id}") {
        fun route(id: String) = "appointment/$id"
    }
    data object Reschedule : Screen("reschedule/{id}/{serviceId}/{professionalId}") {
        fun route(id: String, serviceId: String, professionalId: String) = "reschedule/$id/$serviceId/$professionalId"
    }
}
