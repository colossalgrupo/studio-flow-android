package com.colossalgrupo.studioflow.data.remote

import com.colossalgrupo.studioflow.data.remote.dto.CardDto
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.KeyFactory
import java.security.spec.MGF1ParameterSpec
import java.security.spec.X509EncodedKeySpec
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.OAEPParameterSpec
import javax.crypto.spec.PSource

/**
 * Cifra os dados do cartão antes de saírem do app, além do HTTPS: um AES-256-GCM novo a
 * cada envio, com a chave dele cifrada pela chave pública do servidor (RSA-OAEP).
 */
object CardCipher {
    fun seal(card: CardDto, publicKey: String, appointmentId: String): String {
        val aesKey = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
        val rsa = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding")
        rsa.init(
            Cipher.ENCRYPT_MODE,
            KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(Base64.getDecoder().decode(publicKey))),
            OAEPParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT)
        )
        val gcm = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.ENCRYPT_MODE, aesKey) }
        gcm.updateAAD(appointmentId.toByteArray())
        val data = gcm.doFinal(Json.encodeToString(card).toByteArray())
        val base64 = Base64.getEncoder()
        return listOf(rsa.doFinal(aesKey.encoded), gcm.iv, data)
            .joinToString(".", prefix = "v1.") { base64.encodeToString(it) }
    }
}
