package ame.project.kanae.model

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Test

class UpdateDataTest {

    @Test
    fun testJsonParsing() {
        val json = """
            {
              "versionCode": 32,
              "versionName": "12.6.1",
              "forceUpdate": false,
              "updateUrl": "https://example.com/downloads/debug.apk",
              "updateKlukai": "https://example.com/downloads/release.apk"
            }
        """.trimIndent()

        val updateData = Gson().fromJson(json, UpdateData::class.java)

        assertEquals(32, updateData.versionCode)
        assertEquals("12.6.1", updateData.versionName)
        assertEquals(false, updateData.forceUpdate)
        assertEquals("https://example.com/downloads/debug.apk", updateData.updateUrl)
        assertEquals("https://example.com/downloads/release.apk", updateData.updateKlukai)
    }

    @Test
    fun testEffectiveUrlFallback() {
        val updateDataDebugOnly = UpdateData(
            versionCode = 1,
            versionName = "1.0",
            updateUrl = "https://example.com/debug.apk",
            updateKlukai = ""
        )
        // Since test build may compile with BuildConfig.DEBUG = true or false in test context,
        // getEffectiveUpdateUrl() should fall back to non-empty URL if one of them is blank.
        assertEquals("https://example.com/debug.apk", updateDataDebugOnly.getEffectiveUpdateUrl())

        val updateDataReleaseOnly = UpdateData(
            versionCode = 1,
            versionName = "1.0",
            updateUrl = "",
            updateKlukai = "https://example.com/release.apk"
        )
        assertEquals("https://example.com/release.apk", updateDataReleaseOnly.getEffectiveUpdateUrl())
    }
}
