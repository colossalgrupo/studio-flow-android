package com.colossalgrupo.studioflow.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.colossalgrupo.studioflow.data.location.LocationService
import com.colossalgrupo.studioflow.data.remote.SessionEvents
import com.colossalgrupo.studioflow.data.remote.dto.AppointmentDto
import com.colossalgrupo.studioflow.domain.repository.SessionState
import com.colossalgrupo.studioflow.ui.appointments.DetailScreen
import com.colossalgrupo.studioflow.ui.auth.CodePurpose
import com.colossalgrupo.studioflow.ui.auth.CodeScreen
import com.colossalgrupo.studioflow.ui.auth.ForgotPasswordScreen
import com.colossalgrupo.studioflow.ui.auth.LoginScreen
import com.colossalgrupo.studioflow.ui.auth.NewPasswordScreen
import com.colossalgrupo.studioflow.ui.auth.RegisterScreen
import com.colossalgrupo.studioflow.ui.booking.AppointmentViewModel
import com.colossalgrupo.studioflow.ui.booking.BookingSession
import com.colossalgrupo.studioflow.ui.booking.CardScreen
import com.colossalgrupo.studioflow.ui.booking.DateTimeScreen
import com.colossalgrupo.studioflow.ui.booking.PaymentScreen
import com.colossalgrupo.studioflow.ui.booking.PaymentWaitScreen
import com.colossalgrupo.studioflow.ui.booking.PlaceScreen
import com.colossalgrupo.studioflow.ui.booking.ProfessionalScreen
import com.colossalgrupo.studioflow.ui.booking.ReviewScreen
import com.colossalgrupo.studioflow.ui.booking.SavedCardScreen
import com.colossalgrupo.studioflow.ui.booking.ServiceScreen
import com.colossalgrupo.studioflow.ui.booking.SuccessScreen
import com.colossalgrupo.studioflow.ui.components.AppButton
import com.colossalgrupo.studioflow.ui.components.ResultScreen
import com.colossalgrupo.studioflow.ui.components.money
import com.colossalgrupo.studioflow.ui.home.HomeScreen
import com.colossalgrupo.studioflow.ui.home.LocationScreen
import com.colossalgrupo.studioflow.ui.onboarding.OnboardingScreen
import com.colossalgrupo.studioflow.ui.splash.SplashScreen
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun StudioScheduleNavHost(
    navController: NavHostController = rememberNavController(),
    sessionEvents: SessionEvents = koinInject(),
    location: LocationService = koinInject(),
    booking: BookingSession = koinInject()
) {
    /** Vai para um destino e descarta tudo o que estava na pilha. */
    fun restartAt(route: String) {
        navController.navigate(route) { popUpTo(navController.graph.id) { inclusive = true } }
    }

    /** Reserva perdida: volta para a página do local para escolher outro horário. */
    fun chooseAgain(placeId: String) {
        navController.popBackStack(Screen.Home.route, inclusive = false)
        navController.navigate(Screen.Place.route(placeId))
    }

    /** Cartão aceito: aprovado vai para o sucesso; em análise, para a espera. */
    fun afterCard(appointment: AppointmentDto) {
        if (appointment.pagamento?.status == "APROVADO") {
            navController.popBackStack(Screen.Home.route, inclusive = false)
            navController.navigate(Screen.Success.route(appointment.id))
        } else {
            navController.popBackStack()
            navController.navigate(Screen.PaymentWait.route(appointment.id))
        }
    }

    fun backToPix(id: String) {
        navController.popBackStack(Screen.Payment.route, inclusive = false)
        navController.currentBackStackEntry?.savedStateHandle?.set("method", "PIX")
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
                            SessionState.ACTIVE -> Screen.Home.route
                            SessionState.EXPIRED -> Screen.SessionExpired.route
                            SessionState.NONE ->
                                if (location.onboardingSeen) Screen.Login.route else Screen.Onboarding.route
                        }
                    )
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onSignedIn = { restartAt(Screen.Home.route) },
                onRegister = { navController.navigate(Screen.Register.route) },
                onForgotPassword = { navController.navigate(Screen.ForgotPassword.route) },
                onEmailNotVerified = { navController.navigate(Screen.Code.route(CodePurpose.SIGN_UP, it)) }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onBack = { navController.popBackStack() },
                onCodeSent = { navController.navigate(Screen.Code.route(CodePurpose.SIGN_UP, it)) },
                onSignedIn = { restartAt(Screen.Home.route) }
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
            ResultScreen(
                icon = Icons.Outlined.Check,
                title = "Conta ativada!",
                message = "Agora é só escolher onde e quando quer ser atendido.",
                success = true
            ) {
                AppButton("Encontrar horários") { restartAt(Screen.Home.route) }
            }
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
            ResultScreen(
                icon = Icons.Outlined.Check,
                title = "Senha alterada",
                message = "Use a nova senha para entrar na sua conta.",
                success = true
            ) {
                AppButton("Ir para o login") { restartAt(Screen.Login.route) }
            }
        }

        composable(Screen.SessionExpired.route) {
            ResultScreen(icon = Icons.Outlined.Lock, title = "Sua sessão expirou", message = "Por segurança, entre novamente para continuar de onde parou.") {
                AppButton("Entrar novamente") { restartAt(Screen.Login.route) }
            }
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(onFinish = {
                location.onboardingSeen = true
                restartAt(Screen.Login.route)
            })
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onPlace = { navController.navigate(Screen.Place.route(it)) },
                onAppointment = { navController.navigate(Screen.Detail.route(it)) },
                onChangeLocation = { navController.navigate(Screen.Location.route) },
                onLoggedOut = { restartAt(Screen.Login.route) }
            )
        }

        composable(Screen.Location.route) {
            LocationScreen(onDone = { navController.popBackStack() }, onBack = { navController.popBackStack() })
        }

        composable(Screen.Place.route) { entry ->
            PlaceScreen(
                id = entry.arguments?.getString("id").orEmpty(),
                onBack = { navController.popBackStack() },
                onContinue = { navController.navigate(Screen.Service.route) }
            )
        }

        composable(Screen.Service.route) {
            ServiceScreen(
                onBack = { navController.popBackStack() },
                onContinue = { navController.navigate(Screen.Professional.route) }
            )
        }

        composable(Screen.Professional.route) {
            ProfessionalScreen(
                onBack = { navController.popBackStack() },
                onContinue = { navController.navigate(Screen.DateTime.route) }
            )
        }

        composable(Screen.DateTime.route) {
            DateTimeScreen(
                serviceId = booking.service?.id.orEmpty(),
                professionalId = booking.professional?.id,
                step = true,
                actionText = "Continuar",
                price = booking.service?.let { money(it.preco) },
                onBack = { navController.popBackStack() },
                onChosen = { navController.navigate(Screen.Review.route) }
            )
        }

        composable(Screen.Review.route) {
            ReviewScreen(
                onBack = { navController.popBackStack() },
                onBooked = {
                    // O agendamento já existe: voltar não deve repetir o fluxo.
                    navController.popBackStack(Screen.Home.route, inclusive = false)
                    navController.navigate(Screen.Payment.route(it.id))
                }
            )
        }

        composable(Screen.Payment.route) { entry ->
            val id = entry.arguments?.getString("id").orEmpty()
            PaymentScreen(
                id = id,
                onBack = { navController.popBackStack() },
                onStarted = { navController.navigate(Screen.PaymentWait.route(id)) },
                onCard = { saved ->
                    entry.savedStateHandle.remove<String>("method")
                    navController.navigate(if (saved) Screen.SavedCard.route(id) else Screen.Card.route(id))
                },
                onChooseAgain = ::chooseAgain,
                preferred = entry.savedStateHandle.get<String>("method")
            )
        }

        composable(Screen.Card.route) { entry ->
            val id = entry.arguments?.getString("id").orEmpty()
            CardScreen(
                id = id,
                onBack = { navController.popBackStack() },
                onPaid = { afterCard(it) },
                onPix = { backToPix(id) }
            )
        }

        composable(Screen.SavedCard.route) { entry ->
            val id = entry.arguments?.getString("id").orEmpty()
            SavedCardScreen(
                id = id,
                onBack = { navController.popBackStack() },
                onPaid = { afterCard(it) },
                onPix = { backToPix(id) },
                onOtherCard = {
                    navController.popBackStack()
                    navController.navigate(Screen.Card.route(id))
                }
            )
        }

        composable(Screen.PaymentWait.route) { entry ->
            val id = entry.arguments?.getString("id").orEmpty()
            PaymentWaitScreen(
                id = id,
                onBack = { navController.popBackStack() },
                onApproved = {
                    navController.popBackStack(Screen.Home.route, inclusive = false)
                    navController.navigate(Screen.Success.route(id))
                },
                onRetry = { method ->
                    navController.previousBackStackEntry?.savedStateHandle?.set("method", method)
                    navController.popBackStack()
                },
                onChooseAgain = ::chooseAgain
            )
        }

        composable(Screen.Success.route) { entry ->
            SuccessScreen(
                id = entry.arguments?.getString("id").orEmpty(),
                onAgenda = { navController.popBackStack(Screen.Home.route, inclusive = false) }
            )
        }

        composable(Screen.Detail.route) { entry ->
            DetailScreen(
                id = entry.arguments?.getString("id").orEmpty(),
                onBack = { navController.popBackStack() },
                onReschedule = {
                    navController.navigate(Screen.Reschedule.route(it.id, it.servicoId, it.profissionalId))
                },
                onPay = { navController.navigate(Screen.Payment.route(it)) }
            )
        }

        composable(Screen.Reschedule.route) { entry ->
            val id = entry.arguments?.getString("id").orEmpty()
            val viewModel: AppointmentViewModel = koinViewModel()
            DateTimeScreen(
                serviceId = entry.arguments?.getString("serviceId").orEmpty(),
                professionalId = entry.arguments?.getString("professionalId"),
                step = false,
                actionText = "Remarcar",
                onBack = { navController.popBackStack() },
                onChosen = { viewModel.reschedule(id, it) { navController.popBackStack() } },
                error = viewModel.error,
                loading = viewModel.isLoading
            )
        }
    }
}
