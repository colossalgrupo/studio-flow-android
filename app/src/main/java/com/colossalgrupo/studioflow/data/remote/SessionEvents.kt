package com.colossalgrupo.studioflow.data.remote

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/** Avisa a navegação de que a sessão acabou. */
class SessionEvents {
    private val channel = Channel<Unit>(Channel.CONFLATED)
    val expirations: Flow<Unit> = channel.receiveAsFlow()

    fun expired() {
        channel.trySend(Unit)
    }
}
