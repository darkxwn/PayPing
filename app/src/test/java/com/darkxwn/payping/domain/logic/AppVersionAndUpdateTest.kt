package com.darkxwn.payping.domain.logic

import com.darkxwn.payping.domain.update.ApkAssetInfo
import com.darkxwn.payping.domain.update.AppReleaseInfo
import com.darkxwn.payping.domain.update.AppVersion
import com.darkxwn.payping.domain.update.ReleaseSelector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppVersionAndUpdateTest {

    @Test
    fun appVersion_ordersStableAbovePreReleaseCorrectly() {
        val v125 = requireNotNull(AppVersion.parse("1.2.5"))
        val v126Pre1 = requireNotNull(AppVersion.parse("v1.2.6-pre.1"))
        val v126Pre2 = requireNotNull(AppVersion.parse("1.2.6-pre.2"))
        val v126Pre10 = requireNotNull(AppVersion.parse("1.2.6-pre.10"))
        val v126 = requireNotNull(AppVersion.parse("v1.2.6"))

        assertTrue(v126 > v126Pre1)
        assertTrue(v126Pre1 > v125)
        assertTrue(v126 > v125)
        assertTrue(v126Pre2 > v126Pre1)
        assertTrue(v126Pre10 > v126Pre2)
        assertTrue(v126 > v126Pre10)
        assertEquals(0, v126.compareTo(requireNotNull(AppVersion.parse("1.2.6"))))
        assertNull(AppVersion.parse("invalid-version"))
    }

    @Test
    fun releaseSelector_respectsPreReleaseChannelAndOrder() {
        val current125 = requireNotNull(AppVersion.parse("1.2.5"))
        val current126Pre1 = requireNotNull(AppVersion.parse("1.2.6-pre.1"))
        val releases = listOf(
            release("v1.2.5", isPre = false),
            release("v1.2.6-pre.1", isPre = true),
            release("v1.2.6-pre.2", isPre = true),
            release("v1.2.6", isPre = false)
        )

        val stableOnlyFrom125 = ReleaseSelector.filterNewerReleases(releases, current125, includePreReleases = false)
        assertEquals(listOf("v1.2.6"), stableOnlyFrom125.map { it.tagName })

        val withPreFrom125 = ReleaseSelector.filterNewerReleases(releases, current125, includePreReleases = true)
        assertEquals(listOf("v1.2.6", "v1.2.6-pre.2", "v1.2.6-pre.1"), withPreFrom125.map { it.tagName })

        val stableOnlyFromPre1 = ReleaseSelector.filterNewerReleases(releases, current126Pre1, includePreReleases = false)
        assertEquals(listOf("v1.2.6"), stableOnlyFromPre1.map { it.tagName })
    }

    @Test
    fun releaseSelector_picksMatchingAbiOrUniversalApk() {
        val assets = listOf(
            ApkAssetInfo("payping-universal.apk", "https://example/u.apk", 100),
            ApkAssetInfo("payping-arm64-v8a.apk", "https://example/arm64.apk", 80),
            ApkAssetInfo("payping-armeabi-v7a.apk", "https://example/armv7.apk", 70)
        )

        assertEquals(
            "payping-arm64-v8a.apk",
            ReleaseSelector.selectApkAsset(assets, arrayOf("arm64-v8a", "armeabi-v7a"))?.name
        )
        assertEquals(
            "payping-universal.apk",
            ReleaseSelector.selectApkAsset(assets, arrayOf("riscv64"))?.name
        )
    }

    private fun release(tag: String, isPre: Boolean): AppReleaseInfo {
        val parsed = requireNotNull(AppVersion.parse(tag))
        return AppReleaseInfo(
            tagName = tag,
            version = parsed,
            isPreRelease = isPre || parsed.isPreRelease,
            releaseNotes = "",
            publishedAt = "",
            apkAsset = ApkAssetInfo("payping-universal.apk", "https://example/$tag.apk", 1024L)
        )
    }
}
