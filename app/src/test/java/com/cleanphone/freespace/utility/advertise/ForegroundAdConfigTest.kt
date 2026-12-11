package com.cleanphone.freespace.utility.advertise

import com.google.gson.JsonParser
import com.mar2sdk.impl.AreaKeys
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import java.io.File

@RunWith(Parameterized::class)
class ForegroundAdConfigTest(configPath: String, private val foregroundEnabled: Boolean) {
    private val config = JsonParser.parseString(File(configPath).readText()).asJsonObject

    @Test
    fun coldStartAndForegroundReturnUseSeparatePlacements() {
        val units = config.getAsJsonObject("ad_units")
        val coldStart = units.getAsJsonObject(AdAreaKeys.Open.OPEN_PAGE)
        val foreground = units.getAsJsonObject(AreaKeys.KEY_APP_FOREGROUND_OPEN)

        assertFalse(units.has("foreGroundAdv"))
        assertEquals("OPEN", coldStart["format"].asString)
        assertEquals(1.0, coldStart["rate"].asDouble, 0.0)
        assertEquals(0, coldStart["interval"].asInt)
        assertEquals("OPEN", foreground["format"].asString)
        assertEquals(if (foregroundEnabled) 1.0 else 0.0, foreground["rate"].asDouble, 0.0)
        assertEquals(if (foregroundEnabled) 5 else 30, foreground["interval"].asInt)
    }

    @Test
    fun onlyEnabledPlacementsReplaceAdsOnDesktopAndNotificationReturns() {
        val rules = config.getAsJsonArray("playNewAd").map { it.asJsonObject }
        if (foregroundEnabled) {
            val enabled = rules.filter { it["enable"].asBoolean }
            assertEquals(listOf("desktop", "notification"), enabled.map { it["from"].asString }.sorted())
            enabled.forEach { assertEquals(0, it["duration"].asInt) }
        } else {
            assertEquals(0, rules.size)
        }
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun configurations(): List<Array<Any>> = listOf(
            arrayOf("src/main/res/raw/ad_config.json", false),
            arrayOf("../docs/config/ad_config_RISK.json", false),
            arrayOf("../docs/config/ad_config_UNKNOW.json", false),
            arrayOf("../docs/config/ad_config_COMMON.json", true),
            arrayOf("../docs/config/ad_config_HIGH_VALUE.json", true),
            arrayOf("../docs/config/ad_config_NATURE.json", true),
        )
    }
}
