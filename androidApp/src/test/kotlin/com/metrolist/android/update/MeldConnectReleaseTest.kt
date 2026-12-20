package com.metrolist.android.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MeldConnectReleaseTest {
    private val apk = GitHubReleaseAsset(
        name = "Meld-Connect.apk",
        state = "uploaded",
        size = 123,
        digest = "sha256:" + "a".repeat(64),
        downloadUrl = "https://github.com/renfie/Meld/releases/download/meld-connect-v0.1.0/Meld-Connect.apk",
    )

    @Test
    fun onlyOwnPublishedStableTagIsAccepted() {
        val own = GitHubRelease(tagName = "meld-connect-v0.1.0", htmlUrl = "https://github.com/renfie/Meld/releases", assets = listOf(apk))
        assertTrue(own.isPublishedStable)
        assertEquals("0.1.0", own.version)
        assertEquals(apk, own.apk)
        assertFalse(own.copy(tagName = "v1.0.4").isPublishedStable)
        assertFalse(own.copy(tagName = "meld-connect-v0.1.0-rc.1").isPublishedStable)
        assertFalse(own.copy(draft = true).isPublishedStable)
        assertFalse(own.copy(prerelease = true).isPublishedStable)
        assertFalse(own.copy(tagName = "nightly").isNightly)
    }

    @Test
    fun rejectUpstreamAndDebugAssets() {
        val release = GitHubRelease(
            tagName = "meld-connect-v0.1.0",
            htmlUrl = "https://github.com/renfie/Meld/releases",
            assets = listOf(apk.copy(name = "Meld.apk"), apk.copy(name = "Meld-Connect-debug.apk")),
        )
        assertNull(release.apk)
    }
}
