package com.colossalgrupo.studioflow.di

import com.colossalgrupo.studioflow.data.local.SecureSessionStorage
import com.colossalgrupo.studioflow.data.remote.AuthApi
import com.colossalgrupo.studioflow.data.remote.NetworkModule
import com.colossalgrupo.studioflow.data.repository.InMemoryEstablishmentRepository
import com.colossalgrupo.studioflow.data.repository.RemoteAuthRepository
import com.colossalgrupo.studioflow.domain.repository.AuthRepository
import com.colossalgrupo.studioflow.domain.repository.EstablishmentRepository
import com.colossalgrupo.studioflow.ui.auth.LoginViewModel
import com.colossalgrupo.studioflow.ui.client.ClientHomeViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

/** Todas as injeções de dependência do app. Carregado em StudioScheduleApplication. */
object AppModule {

    val module = module {
        // Dados locais e rede
        single { SecureSessionStorage(androidContext()) }
        single<AuthApi> { NetworkModule.createAuthApi(get()) }

        // Repositórios
        singleOf(::RemoteAuthRepository) bind AuthRepository::class
        singleOf(::InMemoryEstablishmentRepository) bind EstablishmentRepository::class

        // ViewModels
        viewModelOf(::LoginViewModel)
        viewModelOf(::ClientHomeViewModel)
    }
}
