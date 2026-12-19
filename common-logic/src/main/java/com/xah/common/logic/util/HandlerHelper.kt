package com.xah.common.logic.util

import android.os.Handler
import android.os.Looper
import android.os.Process.killProcess
import android.os.Process.myPid
import kotlin.system.exitProcess

fun MainThreadHandler() = Handler(Looper.getMainLooper())

// 直接调用后，内存内容直接丢失，例如KV存储不会写回到磁盘
fun killAppUnSafely() {
    killProcess(myPid())
    exitProcess(0)
}