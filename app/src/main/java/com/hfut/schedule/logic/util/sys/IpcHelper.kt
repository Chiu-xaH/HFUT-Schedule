package com.hfut.schedule.logic.util.sys

import android.graphics.drawable.Drawable
import com.hfut.schedule.application.MyApplication
import com.xah.common.logic.util.LogUtil

fun getAppNameByUid(uid: Int): String? {
    val pm = MyApplication.context.packageManager
    val pkg = getPackageNameByUid(uid) ?: return "uid=$uid"
    return try {
        pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
    } catch (e : Exception) {
        LogUtil.error(e)
        pkg
    }
}

fun getPackageNameByUid(uid: Int): String? {
    val pm = MyApplication.context.packageManager
    return pm.getPackagesForUid(uid)?.firstOrNull() ?: pm.getNameForUid(uid)
}

fun getAppIconByUid(uid: Int): Drawable? {
    val pm = MyApplication.context.packageManager
    val pkg = getPackageNameByUid(uid)
    return try {
        pkg?.let { pm.getApplicationIcon(it) }
    } catch (e : Exception) {
        LogUtil.error(e)
        null
    }
}