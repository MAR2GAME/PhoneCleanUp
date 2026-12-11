package com.cleanphone.freespace.utility.ui

import android.os.Bundle
import com.cleanphone.freespace.utility.BuildConfig
import com.cleanphone.freespace.utility.base.activity.BaseViewActivity
import com.cleanphone.freespace.utility.base.command.readyGo
import com.cleanphone.freespace.utility.base.command.safeClick
import com.cleanphone.freespace.utility.base.config.AppConfig
import com.cleanphone.freespace.utility.databinding.ActivityAboutBinding
import com.mar2sdk.core.Core
import com.mar2sdk.core.common.PolicySourceSnapshot
import com.mar2sdk.core.common.RiskUtil
import com.mar2sdk.core.common.status.UserType

class AboutActivity : BaseViewActivity<ActivityAboutBinding>() {
    override fun initializeActivity() {
        super.initializeActivity()
        binding.ivAboutBack.safeClick {
            finish()
        }
        binding.tvTerms.safeClick {
            openTermsOrPrivacyWebView(AppConfig.TERMS_URL)
        }
        binding.tvPrivacy.safeClick {
            openTermsOrPrivacyWebView(AppConfig.PRIVACY_URL)
        }
    }

    override fun onResume() {
        super.onResume()
        binding.tvCode.text = formatVersionLabel(RiskUtil.getPolicySourceSnapshot())
    }

    private fun openTermsOrPrivacyWebView(url: String) {
        val bundle = Bundle().apply {
            putString(WebViewActivity.EXTRA_URL, url)
            putString("tag", "about")
        }
        readyGo(WebViewActivity::class.java, bundle)
    }

}

internal fun formatVersionLabel(snapshot: PolicySourceSnapshot): String {
    val (source, policy) = when {
        snapshot.serverAdPolicyUserType != UserType.UNKNOW -> "S" to snapshot.serverAdPolicyUserType
        snapshot.localAdPolicyUserType != UserType.UNKNOW -> "L" to snapshot.localAdPolicyUserType
        else -> "U" to UserType.UNKNOW
    }
    val group = when (policy) {
        UserType.RISK -> "R"
        UserType.COMMON -> "C"
        UserType.NATURE -> "N"
        UserType.HIGH_VALUE -> "H"
        UserType.UNKNOW -> "U"
    }
    return listOf(BuildConfig.VERSION_NAME, Core.SDK_VERSION, source, group).joinToString("_")
}
