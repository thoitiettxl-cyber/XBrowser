package com.xbrowser.turbo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SmartLinkRepairEngineTest {

    @Test
    fun repairsObfuscatedSocialMediaLinks() {
        val cases = listOf(
            "hxxps://xvideos[.]com/video123" to "https://xvideos.com/video123",
            "htps;//www(.)youtube(.)com/watch?v=abc" to "https://www.youtube.com/watch?v=abc",
            "ttps://bit[dot]ly/demo99" to "https://bit.ly/demo99",
            "h t t p s : / / vnexpress . net / tin-tuc" to "https://vnexpress.net/tin-tuc",
            "youtube chấm com/watch?v=12345" to "https://youtube.com/watch?v=12345",
            "m chấm youtube chấm com" to "https://m.youtube.com",
            "xvideos,com/video99" to "https://xvideos.com/video99",
            "www,google,com" to "https://www.google.com",
            "example.c0m/full" to "https://example.com/full",
            "example。com／watch" to "https://example.com/watch",
            "https://x\u200Bvideos.com/v/1" to "https://xvideos.com/v/1",
            "Link full đây ae: hxxps://abc[.]com/v/123 (bỏ dấu ngoặc)" to "https://abc.com/v/123",
            "Vào xem ở bit[.]ly/abc123 nhé mọi người" to "https://bit.ly/abc123",
            "Link mã hóa: aHR0cHM6Ly95b3V0dWJlLmNvbS93YXRjaD92PTEyMw==" to "https://youtube.com/watch?v=123",
            "https%3A%2F%2Fexample.com%2Fclip%2F1" to "https://example.com/clip/1",
            "https://l.facebook.com/l.php?u=https%3A%2F%2Fvnexpress.net%2Fbai-viet&h=xyz" to "https://vnexpress.net/bai-viet",
            "https://www.google.com/url?q=https%3A%2F%2Fgithub.com%2Fnguyenthanhmrt%2FXBrowser&sa=D" to "https://github.com/nguyenthanhmrt/XBrowser",
            "https://yоutube.com/watch?v=1" to "https://youtube.com/watch?v=1" // Cyrillic 'о'
        )
        for ((input, expected) in cases) {
            val res = SmartLinkRepairEngine.tryRepair(input)
            assertNotNull("Expected repair for: $input", res)
            assertEquals("Mismatch for: $input", expected, res?.repairedUrl)
        }
    }

    @Test
    fun doesNotFalsePositiveOnNormalVietnameseSearches() {
        val queries = listOf(
            "thời tiết hôm nay",
            "chấm công nhân viên tháng 12",
            "cách nấu phở bò ngon",
            "review điện thoại vivo x200 pro",
            "bóng đá ngoại hạng anh tối nay"
        )
        for (q in queries) {
            assertNull("Should stay Google search, not URL: $q", SmartLinkRepairEngine.tryRepair(q))
        }
    }
}
