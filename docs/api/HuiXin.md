# 慧新易校登录授权

其他应用通过本接口向聚在工大申请慧新易校的登录凭证(Bearer Token)。

## 演示

![img](../../src/img/huixin_api.jpg)

## 接入

### BroadcastReceiver
清单文件
```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.QUERY_ALL_PACKAGES" />

    <queries>
        <package android:name="com.hfut.schedule" />
    </queries>

    <application
        ...
        <receiver
            android:name=".HuiXinAuthByHfutScheduleResultReceiver"
            android:exported="false" />
    </application>

</manifest>
```

Receiver
```Kotlin
class HuiXinAuthByHfutScheduleResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context,intent: Intent) {
        val code = intent.getIntExtra("code", HuiXinAuthByHfutScheduleHelper.ResponseCode.ERROR.code)
        // 处理code和result
        when(code) {
            HuiXinAuthByHfutScheduleHelper.ResponseCode.ALLOW.code -> {
                // 用户同意了授权，可以拿到token
                val result = intent.getStringExtra("result")
                // 发送过来的token一定是可用的，聚在工大已经做了校验，只有还在生效的token才会发送，不发送null或失效的token
                ...
            }
            HuiXinAuthByHfutScheduleHelper.ResponseCode.CANCEL.code -> {
                // 用户取消了授权
            }
            HuiXinAuthByHfutScheduleHelper.ResponseCode.ERROR.code -> {
                // 中间链路出错
            }
        }
    }
}
```
### Logic
```Kotlin
object HuiXinAuthByHfutScheduleHelper {
    
    private const val PKG = "com.hfut.schedule"
    
    enum class ResponseCode(val code : Int) {
        ALLOW(1),CANCEL(0),ERROR(-1)
    }

    /**
     * 发送自己的uid，可选操作，不影响逻辑
     */
    private fun sendIpcInfo(context : Context) {
        context.contentResolver.call(
            "content://$PKG.ipc/".toUri(),
            "whoami",
            null,
            null
        )
    }

    fun canUse(context: Context): Boolean {
        return try {
            // 存在应用且版本号大于280
            val info = context.packageManager.getPackageInfo(PKG, 0) ?: return false
            var versionCode = info.versionCode
            if(versionCode >= 1000) {
                versionCode /= 10
            }
            return versionCode > 280
        } catch (e : Exception) {
            e.printStackTrace()
            false
        }
    }

    fun sendRequest(context: Context) {
        val callback = PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, AuthResultReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
        val launch = Intent(Intent.ACTION_VIEW).apply {
            component = ComponentName(PKG, "$PKG.activity.MainActivity")
            data = "hfut_schedule://huixin_auth_request".toUri()
            putExtra("callback", callback)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            sendIpcInfo(context)
            context.startActivity(launch)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
```

### UI
```Kotlin
val canLoginByHfutSchedule = remember {
    HuiXinAuthByHfutScheduleHelper.canUse(context)
}

if(canLoginByHfutSchedule) {
    // 不显示这个按钮，让用户使用其他方式正常登录
} else {
    // 显示按钮，允许用户使用此方式登录
    Button(
        onClick = {
            HuiXinAuthByHfutScheduleHelper.request(context)
        }
    ) {
        Text("通过聚在工大登录")
    }
}
```