package com.cleanphone.freespace.utility.base.activity

import android.content.Context
import android.os.Bundle
import com.cleanphone.freespace.utility.advertise.AdvertisePageMediator
import com.cleanphone.freespace.utility.advertise.AdvertiseUserAttributes
import com.cleanphone.freespace.utility.base.command.checkNotificationPermission
import com.cleanphone.freespace.utility.base.command.hasStoragePermission
import com.cleanphone.freespace.utility.utils.ActivityManagerUtils
import com.cleanphone.freespace.utility.view.ProgressDialog
import com.mar2sdk.impl.AppOpenAdManager


open class BaseActivity : com.mar2sdk.impl.BaseActivity() {


    var progressDialog: ProgressDialog? = null

    fun handleLoadingState(showLoading: Boolean) {
        if (progressDialog == null) {
            progressDialog = ProgressDialog(this)
        }
        if (showLoading) {
            progressDialog?.showProgress()
        } else {
            progressDialog?.hideProgress()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ActivityManagerUtils.addActivity(this)
    }

    override fun onResume() {
        super.onResume()
        AdvertisePageMediator.updateForegroundHostState(this, isResumed = true)
        AppOpenAdManager.updateHostState(
            activity = this,
            isResumed = true,
            currentRoute = javaClass.name,
            pageAllowsAd = this !is com.cleanphone.freespace.utility.ui.SplashActivity,
            operationPending = AdvertisePageMediator.isForegroundAdOperationPending(),
        )
    }

    override fun onPause() {
        AdvertisePageMediator.updateForegroundHostState(this, isResumed = false)
        AppOpenAdManager.updateHostState(
            activity = this,
            isResumed = false,
            currentRoute = javaClass.name,
            pageAllowsAd = false,
            operationPending = AdvertisePageMediator.isForegroundAdOperationPending(),
        )
        super.onPause()
    }

    override fun onDestroy() {
        progressDialog?.hideProgress()
        progressDialog = null
        AdvertiseUserAttributes.setUser(
            mapOf("has_notification_permission" to checkNotificationPermission(this)),
            "user_set",
        )
        AdvertiseUserAttributes.setUser(
            mapOf("has_allfile_permission" to hasStoragePermission()),
            "user_set",
        )
        ActivityManagerUtils.removeActivity(this)
        super.onDestroy()
    }

}
