package com.hfut.schedule.network.api.util

import com.xah.common.logic.util.EMPTY_STRING
import okhttp3.FormBody
import okhttp3.Interceptor
import okhttp3.Response
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object HuiXinPayInterceptor : Interceptor {
    private const val APP_ID = "56321"
    private const val SECRET_KEY = "0osTIhce7uPvDKHz6aa67bhCukaKoYl4"
    private const val SIGN_TYPE = "SHA256"
    private const val PAY_PATH = "blade-pay/pay"

    override fun intercept(chain : Interceptor.Chain) : Response {
        val request = chain.request()
        if (!request.url.encodedPath.trimEnd('/').endsWith(PAY_PATH)) {
            return chain.proceed(request)
        }
        val body = request.body as? FormBody ?: return chain.proceed(request)

        val params = LinkedHashMap<String, String>()
        for (i in 0 until body.size) {
            params[body.name(i)] = body.value(i)
        }
        params["APP_ID"] = APP_ID
        params["TIMESTAMP"] = generateTimeStamp()
        params["SIGN_TYPE"] = SIGN_TYPE
        params["NONCE"] = nonce()

        val plain = params.entries
            .filter { (key, value) -> key != "SIGN" && key != "SECRET_KEY" && value.isNotEmpty() }
            .sortedBy { it.key }
            .joinToString(EMPTY_STRING) { (key, value) -> "$key=$value&" } + "SECRET_KEY=$SECRET_KEY"

        val signed = FormBody.Builder().apply {
            params.forEach { (key, value) -> add(key, value) }
            add("SIGN", sha256Upper(plain))
        }.build()

        return chain.proceed(request.newBuilder().post(signed).build())
    }

    private fun generateTimeStamp(): String {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"))
    }

    private fun nonce() : String {
        var remainder = Math.random()
        val digits = StringBuilder()
        while (remainder > 0 && digits.length < 11) {
            remainder *= 36
            val digit = remainder.toInt()
            digits.append(Character.forDigit(digit, 36))
            remainder -= digit
        }
        return digits.ifEmpty { "0" }.toString()
    }

    private fun sha256Upper(text : String) : String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(text.toByteArray(Charsets.UTF_8))
        val hex = StringBuilder(digest.size * 2)
        for (byte in digest) hex.append("%02X".format(byte))
        return hex.toString()
    }
}
