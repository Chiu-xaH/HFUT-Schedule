package com.hfut.schedule.provider

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Binder
import android.os.Bundle

class IpcProvider : ContentProvider() {

    companion object {
        @Volatile
        private var callerUid : Int? = null

        fun consume() : Int? {
            val callerInfo = callerUid
            callerUid = null
            return callerInfo
        }
    }

    override fun onCreate() = true

    override fun call(method: String, arg: String?, extras: Bundle?) = when (method) {
        "whoami" -> whoami()
        else -> super.call(method, arg, extras)
    }

    private fun whoami() : Bundle {
        val uid = Binder.getCallingUid()
        callerUid = uid
        return Bundle().apply {
            putInt("uid", uid)
        }
    }

    override fun getType(uri: Uri): String? = null

    override fun query(uri: Uri, projection: Array<String>?, selection: String?, selectionArgs: Array<String>?, sortOrder: String?): Cursor = MatrixCursor(arrayOf("value"))

    override fun insert(uri: Uri, values: ContentValues?) = throw UnsupportedOperationException("本接口目前没有任何可用的插入操作")

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<String>?) = throw UnsupportedOperationException("本接口目前没有任何可用的更新操作")

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?) = throw UnsupportedOperationException("本接口目前没有任何可用的删除操作")
}
