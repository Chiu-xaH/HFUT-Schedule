package com.hfut.schedule.provider

import android.app.Activity
import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.hfut.schedule.application.MyApplication
import com.hfut.schedule.ui.screen.card.bill.main.getHuiXinAuth
import com.xah.common.logic.util.LogUtil
import java.util.concurrent.atomic.AtomicInteger

object HuiXinAuthRequestHandler {

    enum class ResponseCode(val code : Int) {
        ALLOW(1),
        CANCEL(0),
        ERROR(-1)
    }

    data class Request(
        val uid: Int?,
        val callback: PendingIntent
    )

    private val requestCode = AtomicInteger(0)

    var request by mutableStateOf<Request?>(null)
        private set

    private fun request(uid: Int?, callback: PendingIntent): Int {
        request = Request(uid, callback)
        return requestCode.getAndIncrement()
    }

    fun request(activity : Activity) {
        val intent = activity.intent ?: return
        val callback = intent.getParcelableExtra("callback") as? PendingIntent ?: return
        intent.removeExtra("callback")
        request(IpcProvider.consume(), callback)
    }

    fun handle(allowed: Boolean) {
        val request = request ?: return
        HuiXinAuthRequestHandler.request = null
        val result = if (!allowed) {
            Bundle().apply {
                putInt("code", ResponseCode.CANCEL.code)
            }
        } else {
            Bundle().apply {
                putInt("code", ResponseCode.ALLOW.code)
                putString("result", getHuiXinAuth())
            }
        }
        try {
            request.callback.send(
                MyApplication.context,
                0,
                Intent().putExtras(result)
            )
        } catch (e : Exception) {
            LogUtil.error(e)
        }
    }
}
