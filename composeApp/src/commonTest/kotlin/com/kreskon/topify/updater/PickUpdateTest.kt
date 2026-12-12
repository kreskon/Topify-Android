package com.kreskon.topify.updater

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PickUpdateTest {
    private fun release(
        tag: String,
        prerelease: Boolean = '-' in tag,
    ) = Release(
        tag = tag,
        prerelease = prerelease,
        assets =
            listOf(
                Asset("topify-${tag.removePrefix("v")}-arm64-v8a.apk", "https://example.com/$tag.apk", "sha256:ABC"),
            ),
    )

    @Test
    fun betaInstallMovesToTheStableReleaseOfItsVersion() {
        // The beta channel lists every release: 0.5.0 shipped after 0.5.0-rc.2 and passes it.
        val releases = listOf(release("v0.5.0"), release("v0.5.0-rc.2"), release("v0.4.2"))

        val update = pickUpdate(releases, abi = "arm64-v8a", current = "0.5.0-rc.2")

        assertEquals("0.5.0", update?.version)
    }

    @Test
    fun betaInstallMovesToALaterStableHotfixWhenNoNewerRcExists() {
        val releases = listOf(release("v0.5.1"), release("v0.5.0"), release("v0.5.0-rc.2"))

        val update = pickUpdate(releases, abi = "arm64-v8a", current = "0.5.0-rc.2")

        assertEquals("0.5.1", update?.version)
    }

    @Test
    fun betaInstallKeepsANewerRcOverAStableHotfixPublishedAfterIt() {
        // 0.4.2 was published after 0.5.0-rc.2, but installing it would be a downgrade.
        val releases = listOf(release("v0.4.2"), release("v0.5.0-rc.2"), release("v0.4.1"))

        assertNull(pickUpdate(releases, abi = "arm64-v8a", current = "0.5.0-rc.2"))
    }

    @Test
    fun skipsDraftsAndReleasesWithoutADigest() {
        val noDigest = release("v0.6.0").let { it.copy(assets = it.assets.map { a -> a.copy(digest = null) }) }
        val releases = listOf(release("v0.7.0").copy(draft = true), noDigest, release("v0.5.0"))

        assertEquals("0.5.0", pickUpdate(releases, abi = "arm64-v8a", current = "0.5.0-rc.2")?.version)
    }
}
