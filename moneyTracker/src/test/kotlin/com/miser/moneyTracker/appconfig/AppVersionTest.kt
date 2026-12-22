package com.miser.moneyTracker.appconfig

import com.miser.moneyTracker.dto.response.AppVersion
import com.miser.moneyTracker.dto.response.ClientConfig
import com.miser.moneyTracker.dto.response.StoreLinks
import com.miser.moneyTracker.service.impl.ClientVersionServiceImpl
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AppVersionTest {
    private fun v(s: String) = AppVersion.parse(s)!!

    @Test
    fun `compares numerically with missing parts as zero`() {
        assertTrue(v("1.10.0") > v("1.9.9"))
        assertEquals(0, v("1.2").compareTo(v("1.2.0")))
        assertTrue(v("2") > v("1.99.99"))
    }

    @Test
    fun `ignores build and pre-release suffixes, rejects garbage`() {
        assertEquals("1.4.2", v("1.4.2+17").toString())
        assertEquals("1.4.2", v("1.4.2-beta").toString())
        assertNull(AppVersion.parse("latest"))
        assertNull(AppVersion.parse(""))
        assertNull(AppVersion.parse(null))
    }

    @Test
    fun `policy only blocks clients that report an older version`() {
        val policy = ClientVersionServiceImpl("1.3.0", "1.5.0", "https://play", "")
        assertTrue(policy.isTooOld("1.2.9"))
        assertFalse(policy.isTooOld("1.3.0"))
        assertFalse(policy.isTooOld("1.3.0+1"))
        assertFalse(policy.isTooOld(null), "web/scripts send no version")
        assertFalse(policy.isTooOld("garbage"))
        assertEquals(ClientConfig("1.3.0", "1.5.0", StoreLinks("https://play", null)), policy.config())
        assertThrows<IllegalStateException> { ClientVersionServiceImpl("x", "", "", "") }
    }
}
