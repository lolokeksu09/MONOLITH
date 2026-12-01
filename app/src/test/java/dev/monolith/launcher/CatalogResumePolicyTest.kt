package dev.monolith.launcher

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogResumePolicyTest {
    @Test fun initialAndRecoveryOrErrorAlwaysRequestFullScan() {
        assertTrue(shouldRefreshOnResume(false, false, false, null, 100))
        assertTrue(shouldRefreshOnResume(true, false, true, 99, 100))
        assertTrue(shouldRefreshOnResume(false, true, false, 99, 100))
    }

    @Test fun uninterruptedForegroundResumesReuseFreshOrPendingCatalogOnly() {
        assertFalse(shouldRefreshOnResume(false, false, true, null, 100))
        assertFalse(shouldRefreshOnResume(false, false, false, 100, 30_099))
        assertTrue(shouldRefreshOnResume(false, false, false, 100, 30_100))
        assertTrue(shouldRefreshOnResume(false, false, false, 200, 100))
    }
}
