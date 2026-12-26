package com.colossalgrupo.studioflow.di

import com.colossalgrupo.studioflow.data.local.SecureSessionStorage
import com.colossalgrupo.studioflow.data.local.SessionStorage
import com.colossalgrupo.studioflow.data.remote.AccountApi
import com.colossalgrupo.studioflow.data.remote.AuthApi
import com.colossalgrupo.studioflow.data.remote.AuthInterceptor
import com.colossalgrupo.studioflow.data.remote.NetworkModule
import com.colossalgrupo.studioflow.data.remote.SessionEvents
import com.colossalgrupo.studioflow.data.remote.TokenAuthenticator
import com.colossalgrupo.studioflow.data.repository.InMemoryEstablishmentRepository
import com.colossalgrupo.studioflow.data.repository.RemoteAuthRepository
import com.colossalgrupo.studioflow.data.social.AppleSignIn
import com.colossalgrupo.studioflow.domain.repository.AuthRepository
import com.colossalgrupo.studioflow.domain.repository.EstablishmentRepository
import com.colossalgrupo.studioflow.ui.auth.CodeViewModel
import com.colossalgrupo.studioflow.ui.auth.ForgotPasswordViewModel
import com.colossalgrupo.studioflow.ui.auth.LoginViewModel
import com.colossalgrupo.studioflow.ui.auth.NewPasswordViewModel
import com.colossalgrupo.studioflow.ui.auth.RegisterViewModel
import com.colossalgrupo.studioflow.ui.auth.SocialLoginViewModel
import com.colossalgrupo.studioflow.ui.client.ClientHomeViewModel
import com.colossalgrupo.studioflow.ui.splash.SplashViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

/** Todas as injeções de dependência do app. Carregado em StudioScheduleApplication. */
object AppModule {

    val module = module {
        // Dados locais e rede
        single { SecureSessionStorage(androidContext()) } bind SessionStorage::class
        singleOf(::SessionEvents)
        singleOf(::AppleSignIn)

        // Sem autenticação: cadastro, login, recuperação e renovação da sessão.
        single<AuthApi> {
            NetworkModule.retrofit(NetworkModule.clientBuilder().build()).create(AuthApi::class.java)
        }
        // Com autenticação: anexa o access token e renova quando ele vence.
        single<AccountApi> {
            val client = NetworkModule.clientBuilder()
                .addInterceptor(AuthInterceptor(get()))
                .authenticator(TokenAuthenticator(get(), get(), get()))
                .build()
            NetworkModule.retrofit(client).create(AccountApi::class.java)
        }

        // Repositórios
        singleOf(::RemoteAuthRepository) bind AuthRepository::class
        singleOf(::InMemoryEstablishmentRepository) bind EstablishmentRepository::class

        // ViewModels
        viewModelOf(::SplashViewModel)
        viewModelOf(::LoginViewModel)
        viewModelOf(::SocialLoginViewModel)
        viewModelOf(::RegisterViewModel)
        viewModelOf(::CodeViewModel)
        viewModelOf(::ForgotPasswordViewModel)
        viewModelOf(::NewPasswordViewModel)
        viewModelOf(::ClientHomeViewModel)
    }
}
