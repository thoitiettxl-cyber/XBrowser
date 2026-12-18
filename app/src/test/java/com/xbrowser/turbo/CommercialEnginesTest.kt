package com.xbrowser.turbo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CommercialEnginesTest {

    @Test
    fun cleanUrlStripsTrackersWhileKeepingVideoAndSearchParams() {
        val r1 = CleanUrlEngine.clean("https://www.youtube.com/watch?v=dQw4w9WgXcQ&si=abc123&utm_source=fb&fbclid=IwAR999")
        assertEquals("https://www.youtube.com/watch?v=dQw4w9WgXcQ", r1.cleanedUrl)
        assertEquals(3, r1.strippedCount)

        val r2 = CleanUrlEngine.clean("https://vnexpress.net/bai-viet?utm_medium=social&gclid=xyz#section1")
        assertEquals("https://vnexpress.net/bai-viet#section1", r2.cleanedUrl)
        assertEquals(2, r2.strippedCount)

        val r3 = CleanUrlEngine.clean("https://www.google.com/search?q=xbrowser+turbo")
        assertEquals("https://www.google.com/search?q=xbrowser+turbo", r3.cleanedUrl)
        assertEquals(0, r3.strippedCount)
    }

    @Test
    fun antiPhishingBlocksSpoofedBanksAndAllowsOfficialDomains() {
        assertNull(AntiPhishingEngine.inspectUrl("https://www.vietcombank.com.vn/login"))
        assertNull(AntiPhishingEngine.inspectUrl("https://www.facebook.com/"))
        assertNull(AntiPhishingEngine.inspectUrl("https://m.youtube.com/watch?v=123"))

        assertNotNull(AntiPhishingEngine.inspectUrl("https://vietcombank-xacthuc.xyz/login"))
        assertNotNull(AntiPhishingEngine.inspectUrl("https://xn--pypal-4ve.com/signin"))
        assertNotNull(AntiPhishingEngine.inspectUrl("http://45.77.12.34/bank-login"))
    }

    @Test
    fun strongPasswordGeneratorProducesHighEntropyPasswords() {
        val pwd = PasswordVaultManager.generateStrongPassword(16)
        assertEquals(16, pwd.length)
        assertTrue(pwd.any { it.isUpperCase() })
        assertTrue(pwd.any { it.isLowerCase() })
        assertTrue(pwd.any { it.isDigit() })
        assertTrue(pwd.any { !it.isLetterOrDigit() })
    }
}
