package com.colossalgrupo.studioflow.pro.di

import com.colossalgrupo.studioflow.pro.BuildConfig
import com.colossalgrupo.studioflow.pro.data.ProRepository
import com.colossalgrupo.studioflow.pro.data.RemoteProRepository
import com.colossalgrupo.studioflow.pro.data.local.SecureSessionStorage
import com.colossalgrupo.studioflow.pro.data.local.SessionStorage
import com.colossalgrupo.studioflow.pro.data.remote.AuthInterceptor
import com.colossalgrupo.studioflow.pro.data.remote.Network
import com.colossalgrupo.studioflow.pro.data.remote.ProApi
import com.colossalgrupo.studioflow.pro.data.remote.ProAuthApi
import com.colossalgrupo.studioflow.pro.data.remote.SessionEvents
import com.colossalgrupo.studioflow.pro.data.remote.TokenAuthenticator
import com.colossalgrupo.studioflow.pro.ui.auth.CreatePasswordViewModel
import com.colossalgrupo.studioflow.pro.ui.auth.FirstAccessViewModel
import com.colossalgrupo.studioflow.pro.ui.auth.ForgotPasswordViewModel
import com.colossalgrupo.studioflow.pro.ui.auth.LoginViewModel
import com.colossalgrupo.studioflow.pro.ui.auth.NewPasswordViewModel
import com.colossalgrupo.studioflow.pro.ui.home.HomeViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

/** Todas as injeções de dependência do app. Carregado em ProApplication. */
object AppModule {

    val module = module {
        single { SecureSessionStorage(androidContext()) } bind SessionStorage::class
        singleOf(::SessionEvents)

        single<ProAuthApi> {
            Network.retrofit(Network.clientBuilder().build(), BuildConfig.API_BASE_URL).create(ProAuthApi::class.java)
        }
        single<ProApi> {
            val client = Network.clientBuilder()
                .addInterceptor(AuthInterceptor(get()))
                .authenticator(TokenAuthenticator(get(), get(), get()))
                .build()
            Network.retrofit(client, BuildConfig.API_BASE_URL).create(ProApi::class.java)
        }

        singleOf(::RemoteProRepository) bind ProRepository::class

        viewModelOf(::FirstAccessViewModel)
        viewModelOf(::CreatePasswordViewModel)
        viewModelOf(::LoginViewModel)
        viewModelOf(::ForgotPasswordViewModel)
        viewModelOf(::NewPasswordViewModel)
        viewModelOf(::HomeViewModel)
    }
}
