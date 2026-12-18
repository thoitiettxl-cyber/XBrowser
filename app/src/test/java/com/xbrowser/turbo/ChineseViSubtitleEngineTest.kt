package com.xbrowser.turbo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChineseViSubtitleEngineTest {

    @Test
    fun detectsChineseSimplifiedTraditionalAndVietnamese() {
        assertTrue(ChineseViTranslator.containsChinese("你好世界"))
        assertEquals("zh-CN", ChineseViTranslator.detectSourceLang("你好，欢迎来到中国"))
        assertEquals("zh-TW", ChineseViTranslator.detectSourceLang("我們來到這裡學習繁體中文"))
        assertFalse(ChineseViTranslator.containsChinese("Xin chào thế giới"))
        assertTrue(ChineseViTranslator.isLikelyAlreadyVietnamese("Xin chào, tôi đang xem phim"))
        assertFalse(ChineseViTranslator.isLikelyAlreadyVietnamese("Hello world"))
    }

    @Test
    fun parsesGoogleTranslateJsonWithVietnameseAndPinyin() {
        val sampleJson = """
            [
              [
                ["Xin chào, ", "你好，", null, null, 10],
                ["rất vui được gặp bạn", "很高兴认识你", null, null, 10],
                [null, null, null, "Nǐ hǎo, hěn gāoxìng rènshí nǐ"]
              ],
              null,
              "zh-CN"
            ]
        """.trimIndent()
        val parsed = ChineseViTranslator.parseGoogleTranslateJson(sampleJson, "你好，很高兴认识你", isChinese = true)
        assertEquals("Xin chào, rất vui được gặp bạn", parsed.vietnamese)
        assertEquals("Nǐ hǎo, hěn gāoxìng rènshí nǐ", parsed.pinyin)
        assertTrue(parsed.isChinese)
    }

    @Test
    fun parsesSrtVttAndAssSubtitleFiles() {
        val srt = """
            1
            00:00:01,500 --> 00:00:04,200
            <i>你好吗？</i>
            我很好

            2
            00:00:05,000 --> 00:00:08,500
            谢谢你！
        """.trimIndent()
        val srtCues = SubtitleFileParser.parse(srt)
        assertEquals(2, srtCues.size)
        assertEquals(1500L, srtCues[0].startMs)
        assertEquals(4200L, srtCues[0].endMs)
        assertEquals("你好吗？ 我很好", srtCues[0].originalText)

        val vtt = """
            WEBVTT

            00:10.000 --> 00:13.500 align:center
            欢迎回来
        """.trimIndent()
        val vttCues = SubtitleFileParser.parse(vtt)
        assertEquals(1, vttCues.size)
        assertEquals(10_000L, vttCues[0].startMs)
        assertEquals("欢迎回来", vttCues[0].originalText)

        val ass = """
            [Events]
            Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text
            Dialogue: 0,0:00:02.50,0:00:06.00,Default,,0,0,0,,{\an8}早上好\N朋友
        """.trimIndent()
        val assCues = SubtitleFileParser.parse(ass)
        assertEquals(1, assCues.size)
        assertEquals(2500L, assCues[0].startMs)
        assertEquals(6000L, assCues[0].endMs)
        assertEquals("早上好 朋友", assCues[0].originalText)
    }

    @Test
    fun findsActiveCueWithTimingOffset() {
        val cues = listOf(
            SubtitleCue(1000L, 3000L, "第一句"),
            SubtitleCue(4000L, 7000L, "第二句")
        )
        assertEquals("第一句", SubtitleFileParser.findActiveCue(cues, 2000L, 0L)?.originalText)
        assertNull(SubtitleFileParser.findActiveCue(cues, 3500L, 0L))
        // With +1000ms offset, playback at 3500ms reads cue at 2500ms -> 第一句
        assertEquals("第一句", SubtitleFileParser.findActiveCue(cues, 3500L, 1000L)?.originalText)
        assertNotNull(SubtitleFileParser.findActiveCue(cues, 5500L, 0L))
    }

    @Test
    fun injectedChineseViScriptIsTrustedHtmlCompliant() {
        val js = ChineseViWebScript.buildInjectScript(
            enabled = true,
            mode = SubtitleDisplayMode.ZH_VI_PINYIN,
            fontSizePx = 16,
            offsetMs = 0L
        )
        assertFalse(js.contains(".innerHTML"))
        assertFalse(js.contains(".outerHTML"))
        assertFalse(js.contains("document.write("))
        assertTrue(js.contains("__xbSetSubtitleZhVi"))
        assertTrue(js.contains("fullscreenElement"))
        assertTrue(js.contains(".bpx-player-subtitle-panel-text"))
    }
}
