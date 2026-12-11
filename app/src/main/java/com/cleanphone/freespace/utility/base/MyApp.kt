package com.cleanphone.freespace.utility.base

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.util.Log
import com.cleanphone.freespace.utility.BuildConfig
import com.cleanphone.freespace.utility.utils.MyShortcutManager
import com.cleanphone.freespace.utility.utils.SafeChecker
import com.cleanphone.freespace.utility.utils.SdkInitUtils
import com.mar2sdk.core.AppMod
import com.mar2sdk.impl.Mar2Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class MyApp : Mar2Application() {
    override val appMod: AppMod = if (BuildConfig.DEBUG) AppMod.DEBUG else AppMod.RELEASE

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
//        applicationScope.launch {
//            val isChek = SafeChecker.performEssentialCheck(this@MyApp)
//            if (!isChek) {
//                withContext(Dispatchers.Main) {
//                    SafeChecker.forceExit()
//                }
//            }
//        }
    }

    fun isInitialized(): Boolean = SdkInitUtils.isInitialized()

    companion object {
        @SuppressLint("StaticFieldLeak")
        private var _instance: MyApp? = null
        val instance: MyApp
            get() = _instance ?: throw IllegalStateException("Application not initialized")
    }


    override fun onCreate() {
        _instance = this
        try {
            super.onCreate()
            SdkInitUtils.configureHost(this)
        } catch (exception: Exception) {
            Log.e("SdkInit", "Mar2SDK initialization failed", exception)
        }
        initShortcutsSafe(this)
        launchSecurityChecks()
    }
    private fun initShortcutsSafe(context: Application) {
        try {
            MyShortcutManager.initDynamicShortcuts(context)
        } catch (e: Exception) {
        }
    }


    private fun launchSecurityChecks() {
        applicationScope.launch {
            delay(1000) // 延迟1秒，让应用先启动
            SafeChecker.performAuxiliaryChecks()
        }
    }

    override fun onTerminate() {
        // 清理资源
        cleanup()
        super.onTerminate()
    }

    private fun cleanup() {
        _instance = null
        SdkInitUtils.cleanup()
        applicationScope.cancel()
    }

}
