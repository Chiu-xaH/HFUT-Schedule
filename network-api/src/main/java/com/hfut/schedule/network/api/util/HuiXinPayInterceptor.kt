package com.hfut.schedule.network.api.util

import okhttp3.FormBody
import okhttp3.Interceptor
import okhttp3.Response

//慧新易校 2.3.31 支付表单签名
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
        params["TIMESTAMP"] = timestamp()
        params["SIGN_TYPE"] = SIGN_TYPE
        params["NONCE"] = nonce()

        val plain = params.entries
            .filter { (key, value) -> key != "SIGN" && key != "SECRET_KEY" && value.isNotEmpty() }
            .sortedBy { it.key }
            .joinToString("") { (key, value) -> "$key=$value&" } + "SECRET_KEY=$SECRET_KEY"

        val signed = FormBody.Builder().apply {
            params.forEach { (key, value) -> add(key, value) }
            add("SIGN", sha256Upper(plain))
        }.build()

        return chain.proceed(request.newBuilder().post(signed).build())
    }

    private fun timestamp() : String {
        val calendar = java.util.Calendar.getInstance()
        val year = calendar.get(java.util.Calendar.YEAR)
        val month = calendar.get(java.util.Calendar.MONTH) + 1
        val day = calendar.get(java.util.Calendar.DAY_OF_MONTH)
        val hour = calendar.get(java.util.Calendar.HOUR_OF_DAY)
        val minute = calendar.get(java.util.Calendar.MINUTE)
        val second = calendar.get(java.util.Calendar.SECOND)
        val millisecond = calendar.get(java.util.Calendar.MILLISECOND)
        val last = if (millisecond < 10) "0$millisecond" else if (second < 10) "0$second" else "$second"
        return buildString {
            append(year)
            append(if (month < 10) "0$month" else "$month")
            append(if (day < 10) "0$day" else "$day")
            append(if (hour < 10) "0$hour" else "$hour")
            append(if (minute < 10) "0$minute" else "$minute")
            append(last)
        }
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
