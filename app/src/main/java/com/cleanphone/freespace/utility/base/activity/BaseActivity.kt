package com.cleanphone.freespace.utility.base.activity

import android.os.Bundle
import com.cleanphone.freespace.utility.advertise.AdvertiseUserAttributes
import com.cleanphone.freespace.utility.base.command.checkNotificationPermission
import com.cleanphone.freespace.utility.base.command.hasStoragePermission
import com.cleanphone.freespace.utility.utils.ActivityManagerUtils
import com.cleanphone.freespace.utility.view.ProgressDialog
import com.mar2sdk.impl.AppOpenAdManager


open class BaseActivity : com.mar2sdk.impl.BaseActivity() {

    protected open val allowsForegroundOpenAd: Boolean = true
    private var foregroundHostResumed = false
    internal var pendingScreenAdRequests = 0
        set(value) {
            field = value
            if (foregroundHostResumed) reportForegroundHostState()
        }

    private fun reportForegroundHostState() {
        AppOpenAdManager.updateHostState(
            activity = this,
            isResumed = foregroundHostResumed,
            currentRoute = javaClass.name,
            pageAllowsAd = allowsForegroundOpenAd,
            operationPending = pendingScreenAdRequests > 0,
        )
    }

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
        foregroundHostResumed = true
        reportForegroundHostState()
    }

    override fun onPause() {
        foregroundHostResumed = false
        reportForegroundHostState()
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
