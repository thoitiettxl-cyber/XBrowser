package com.xbrowser.turbo

import org.junit.Assert.assertEquals
import org.junit.Test

class PrivacyStatsTest {
    @Test
    fun totalBlockedCount_equalsSumOfDashboardTiles() {
        val snapshot = PrivacyStatsSnapshot(
            adsBlocked = 23,
            popupsBlocked = 3,
            trackersStripped = 7,
            linksRepaired = 2,
            phishingBlocked = 1
        )
        assertEquals(36L, snapshot.totalBlockedCount)
        assertEquals(
            snapshot.adsBlocked + snapshot.popupsBlocked + snapshot.trackersStripped +
                snapshot.linksRepaired + snapshot.phishingBlocked,
            snapshot.totalBlockedCount
        )
    }

    @Test
    fun totalBlockedCount_emptySnapshotIsZero() {
        assertEquals(0L, PrivacyStatsSnapshot().totalBlockedCount)
    }
}
