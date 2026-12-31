package com.colossalgrupo.studioflow.pro.di

import android.content.Context
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify

class AppModuleTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `every dependency in the module can be resolved`() {
        AppModule.module.verify(extraTypes = listOf(Context::class))
    }
}
