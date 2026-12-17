package com.xbrowser.turbo

import java.net.URI
import java.net.URLDecoder
import java.util.Base64

data class LinkRepairResult(
    val original: String,
    val repairedUrl: String,
    val wasRepaired: Boolean,
    val reason: String
)

/**
 * Bộ nhận dạng & tự động chỉnh sửa link sai / link lách luật (Facebook, TikTok, Zalo, Telegram, diễn đàn).
 * Xử lý:
 * - Ký tự ẩn zero-width, ký tự nhìn giống nhau (Cyrillic/Fullwidth)
 * - Lách dấu chấm: [.], (.), {.}, [dot], [chấm], "chấm com", "cham vn", dấu phẩy ",com", dấu chấm CJK "。"
 * - Lách giao thức: hxxp://, hxxps://, htps://, ttps://, https;//, https//, https:/, h t t p s : / /
 * - Khoảng trắng chèn giữa tên miền/đường dẫn: "youtube . com / watch?v=..."
 * - Mã hóa Base64 (aHR0cHM6Ly...) và URL-encoded (https%3A%2F%2F...)
 * - Bóc tách link ẩn nằm lẫn trong đoạn bình luận văn bản
 * - Gỡ link chuyển tiếp bọc ngoài (l.facebook.com, google.com/url, youtube.com/redirect)
 */
object SmartLinkRepairEngine {

    private val KNOWN_TLDS = setOf(
        "com", "net", "org", "vn", "tv", "io", "me", "co", "info", "biz", "xyz",
        "vip", "live", "club", "top", "site", "online", "pro", "app", "dev", "ai",
        "link", "ly", "be", "gg", "sh", "to", "cc", "sx", "xxx", "tube", "fun",
        "store", "shop", "tech", "cloud", "page", "blog", "news", "edu", "gov",
        "uk", "us", "jp", "kr", "cn", "ru", "de", "fr", "ca", "au", "sg", "tw",
        "hk", "in", "id", "th", "my", "ph", "eu", "la", "ws", "pw", "icu", "cfd",
        "click", "watch", "stream", "video", "media", "one", "world", "today",
        "mobi", "name", "asia", "su", "ch", "se", "nl", "pl", "es", "it", "br"
    )

    private val TLD_ALT = KNOWN_TLDS.sortedByDescending { it.length }.joinToString("|")

    private val ZERO_WIDTH_REGEX = Regex("[\\u200B-\\u200F\\u202A-\\u202E\\u2060\\uFEFF\\u00AD]")
    private val BASE64_URL_REGEX = Regex("(aHR0cHM6Ly|aHR0cDovLw)[A-Za-z0-9+/=_\\s-]{6,}")
    private val PERCENT_URL_REGEX = Regex("https?%3A%2F%2F[^\\s\"'<>&]+", RegexOption.IGNORE_CASE)

    fun tryRepair(rawInput: String): LinkRepairResult? {
        val original = rawInput.trim()
        if (original.isBlank() || original.length > 4000) return null

        // 1. Tách & giải mã link mã hóa Base64 (rất phổ biến trên Facebook/diễn đàn VN: aHR0cHM6Ly...)
        BASE64_URL_REGEX.find(original)?.let { match ->
            val decoded = decodeBase64Url(match.value)
            if (decoded != null) {
                val unwrapped = unwrapRedirectUrl(decoded)
                val validated = validateAndFinalizeUrl(unwrapped)
                if (validated != null) {
                    return LinkRepairResult(
                        original = original,
                        repairedUrl = validated,
                        wasRepaired = true,
                        reason = "Giải mã link Base64"
                    )
                }
            }
        }

        // 2. Nếu đã là URL hợp lệ, kiểm tra gỡ link bọc chuyển tiếp (l.facebook.com, google.com/url...) trước khi giải mã percent-encode
        if (!original.contains(' ') && (original.startsWith("http://", true) || original.startsWith("https://", true))) {
            val cleanedZero = ZERO_WIDTH_REGEX.replace(original, "")
            val unwrapped = unwrapRedirectUrl(cleanedZero)
            val validated = validateAndFinalizeUrl(unwrapped)
            if (validated != null) {
                val changed = !validated.equals(original, ignoreCase = false)
                return LinkRepairResult(
                    original = original,
                    repairedUrl = validated,
                    wasRepaired = changed,
                    reason = if (unwrapped != cleanedZero) "Gỡ link chuyển tiếp bọc ngoài"
                    else if (changed) "Dọn ký tự ẩn trong link"
                    else "Link hợp lệ"
                )
            }
        }

        // 3. Giải mã link bị URL-encode đứng độc lập (https%3A%2F%2F...)
        PERCENT_URL_REGEX.find(original)?.let { match ->
            val decoded = runCatching { URLDecoder.decode(match.value, "UTF-8") }.getOrNull()
            if (!decoded.isNullOrBlank()) {
                val validated = validateAndFinalizeUrl(unwrapRedirectUrl(decoded))
                if (validated != null) {
                    return LinkRepairResult(
                        original = original,
                        repairedUrl = validated,
                        wasRepaired = true,
                        reason = "Giải mã link URL-encoded"
                    )
                }
            }
        }

        // 4. Chuẩn hóa ký tự ẩn, homoglyph, dấu chấm/gạch chéo lách luật trên toàn chuỗi
        val normalized = normalizeObfuscation(original)

        // 5. Thử ghép trực tiếp nếu bản thân chuỗi đầu vào trông giống 1 link (kể cả bị chèn khoảng trắng)
        val directCandidate = tryBuildDirectCandidate(original, normalized)
        if (directCandidate != null) {
            val unwrapped = unwrapRedirectUrl(directCandidate)
            val validated = validateAndFinalizeUrl(unwrapped)
            if (validated != null) {
                val changed = !validated.equals(original, ignoreCase = true)
                return LinkRepairResult(
                    original = original,
                    repairedUrl = validated,
                    wasRepaired = changed,
                    reason = describeRepairReason(original, validated)
                )
            }
        }

        // 6. Trích xuất link bị chôn giữa câu bình luận (ví dụ: "Link đây ae: hxxps://abc[.]com/v/1 (bỏ ngoặc)")
        val extracted = extractEmbeddedUrl(normalized)
        if (extracted != null) {
            val unwrapped = unwrapRedirectUrl(extracted)
            val validated = validateAndFinalizeUrl(unwrapped)
            if (validated != null) {
                return LinkRepairResult(
                    original = original,
                    repairedUrl = validated,
                    wasRepaired = true,
                    reason = "Tách & sửa link lách luật từ văn bản"
                )
            }
        }

        return null
    }

    private fun normalizeObfuscation(input: String): String {
        var s = ZERO_WIDTH_REGEX.replace(input, "")

        // Ký tự dấu câu Unicode / Fullwidth / Lookalike
        s = s
            .replace('\u3002', '.') // 。
            .replace('\uFF0E', '.') // ．
            .replace('\uFF61', '.') // ｡
            .replace('\u00B7', '.') // ·
            .replace('\u2022', '.') // •
            .replace('\u2219', '.') // ∙
            .replace('\uFF0F', '/') // ／
            .replace('\uFF1A', ':') // ：
            .replace('\\', '/')

        // Thay thế dấu ngoặc lách luật phổ biến: [.], (.), {.}, [dot], (dot), [chấm], (chấm), [:], [/]
        s = s
            .replace(Regex("\\s*[\\[({]\\s*(?:\\.|dot|chấm|cham)\\s*[\\])}]\\s*", RegexOption.IGNORE_CASE), ".")
            .replace(Regex("\\s*[\\[({]\\s*:\\s*[\\])}]\\s*"), ":")
            .replace(Regex("\\s*[\\[({]\\s*/\\s*[\\])}]\\s*"), "/")
            .replace(Regex("\\s*[\\[({]\\s*@\\s*[\\])}]\\s*"), "@")

        // Lách bằng chữ "chấm <tld>" / "cham <tld>" / "dot <tld>" (chỉ áp dụng ngay trước TLD thật để tránh nhận nhầm câu tiếng Việt như "chấm công")
        s = s.replace(
            Regex("(?<=[a-zA-Z0-9-])\\s+(?:chấm|cham|dot)\\s+($TLD_ALT)(?=$|[/?#\\s),.;!])", RegexOption.IGNORE_CASE)
        ) { m -> ".${m.groupValues[1].lowercase()}" }

        // Lách dấu chấm ở subdomain: "www chấm abc" / "m chấm youtube"
        s = s.replace(
            Regex("\\b(www|m)\\s+(?:chấm|cham|dot)\\s+(?=[a-zA-Z0-9-])", RegexOption.IGNORE_CASE)
        ) { m -> "${m.groupValues[1].lowercase()}." }

        // Lách bằng dấu phẩy thay dấu chấm trước TLD: "xvideos,com", "youtu,be/abc", "www,google,com"
        s = s.replace(
            Regex("(?<=[a-zA-Z0-9-]),($TLD_ALT)(?=$|[/?#\\s),;!])", RegexOption.IGNORE_CASE)
        ) { m -> ".${m.groupValues[1].lowercase()}" }
        s = s.replace(Regex("\\bwww,", RegexOption.IGNORE_CASE), "www.")
        s = s.replace(Regex("\\bw\\s*\\.\\s*w\\s*\\.\\s*w\\s*\\.", RegexOption.IGNORE_CASE), "www.")

        // Lách TLD bằng số leetspeak (.c0m -> .com, .n3t -> .net, .0rg -> .org)
        s = s
            .replace(Regex("\\.c0m(?=$|[/?#\\s),;!])", RegexOption.IGNORE_CASE), ".com")
            .replace(Regex("\\.n3t(?=$|[/?#\\s),;!])", RegexOption.IGNORE_CASE), ".net")
            .replace(Regex("\\.0rg(?=$|[/?#\\s),;!])", RegexOption.IGNORE_CASE), ".org")

        // Sửa lỗi giao thức lách luật / gõ nhầm: hxxps, hxxp, htps, htpp, ttps, h t t p s : / / , https;// , https// , https:/
        s = s.replace(
            Regex("\\bh\\s*t\\s*t\\s*p\\s*(s)?\\s*[:;]\\s*/\\s*/\\s*", RegexOption.IGNORE_CASE)
        ) { m -> if (m.groupValues[1].isNotEmpty()) "https://" else "http://" }

        s = s.replace(
            Regex("\\b(?:hxxps|hxps|htps|htpps|httpss|ttps|tps|htts|httpps)\\s*[:;]?\\s*/{1,3}\\s*", RegexOption.IGNORE_CASE),
            "https://"
        )
        s = s.replace(
            Regex("\\b(?:hxxp|hxp|htp|htpp|httpp|ttp)\\s*[:;]?\\s*/{1,3}\\s*", RegexOption.IGNORE_CASE),
            "http://"
        )
        s = s.replace(
            Regex("\\b(https?)\\s*;\\s*/{1,3}\\s*", RegexOption.IGNORE_CASE)
        ) { m -> "${m.groupValues[1].lowercase()}://" }
        s = s.replace(
            Regex("\\b(https?)\\s*:\\s*/(?!/)(?=\\S)", RegexOption.IGNORE_CASE)
        ) { m -> "${m.groupValues[1].lowercase()}://" }
        s = s.replace(
            Regex("\\b(https?)//(?=\\S)", RegexOption.IGNORE_CASE)
        ) { m -> "${m.groupValues[1].lowercase()}://" }

        // Thu gọn khoảng trắng chèn quanh dấu chấm và gạch chéo trong tên miền: "m . youtube . com / watch" -> "m.youtube.com/watch"
        s = s.replace(
            Regex("(?<=[a-zA-Z0-9-])\\s*\\.\\s*(?=($TLD_ALT)(?:$|[/?#\\s),;!]))", RegexOption.IGNORE_CASE),
            "."
        )
        s = s.replace(Regex("(?<=\\b[a-zA-Z0-9-]{1,20})\\s+\\.\\s+(?=[a-zA-Z0-9-]+\\.)"), ".")
        s = s.replace(Regex("(?<=www)\\s*\\.\\s*(?=[a-zA-Z0-9-])", RegexOption.IGNORE_CASE), ".")
        s = s.replace(Regex("(?<=[a-zA-Z0-9-])\\s*/\\s*(?=[a-zA-Z0-9_%~.-])"), "/")

        return s.trim()
    }

    private fun tryBuildDirectCandidate(original: String, normalized: String): String? {
        // Bỏ dấu ngoặc/dấu câu bọc 2 đầu nếu cả chuỗi là 1 link
        val stripped = normalized.trim('"', '\'', '<', '>', '(', ')', '[', ']', '{', '}', ',', ';')

        // Nếu có giao thức ở đầu
        if (stripped.startsWith("http://", true) || stripped.startsWith("https://", true)) {
            val firstToken = stripped.split(Regex("\\s+")).firstOrNull().orEmpty()
            // Nếu ngay sau giao thức/tên miền bị tách khoảng trắng kiểu "https://abc . com / watch?v=1"
            val collapsedIfShort = if (stripped.count { it == ' ' } <= 4 && !containsVietnameseWords(stripped)) {
                stripped.replace(" ", "")
            } else {
                firstToken
            }
            return normalizeHostHomoglyphs(collapsedIfShort)
        }

        // Không có khoảng trắng & có dấu chấm TLD hợp lệ
        if (!stripped.contains(' ')) {
            val hostFixed = normalizeHostHomoglyphs(stripped)
            if (looksLikeDomainOrHostPath(hostFixed)) {
                return "https://$hostFixed"
            }
            return null
        }

        // Trường hợp người dùng chèn khoảng trắng vào giữa 1 link ngắn kiểu "xvideos . com" hoặc "you tube . com" (có tín hiệu URL rõ ràng)
        val hasUrlSignal = original.contains("[.]") ||
            original.contains("(.)") ||
            original.contains("{.}") ||
            original.contains("chấm", ignoreCase = true) ||
            original.contains("cham", ignoreCase = true) ||
            original.contains("dot", ignoreCase = true) ||
            original.contains("www.", ignoreCase = true) ||
            original.contains(" . ") ||
            Regex(",($TLD_ALT)\\b", RegexOption.IGNORE_CASE).containsMatchIn(original)

        if (hasUrlSignal && stripped.length <= 160 && stripped.count { it == ' ' } <= 5 && !containsVietnameseWords(stripped)) {
            val collapsed = normalizeHostHomoglyphs(stripped.replace(" ", ""))
            if (looksLikeDomainOrHostPath(collapsed)) {
                return if (collapsed.startsWith("http://", true) || collapsed.startsWith("https://", true)) collapsed
                else "https://$collapsed"
            }
        }

        return null
    }

    private fun extractEmbeddedUrl(normalized: String): String? {
        // 1. Ưu tiên link có giao thức http(s):// nằm bên trong đoạn văn
        val fullUrlRegex = Regex("https?://[^\\s\"'<>()\\[\\]{}]+", RegexOption.IGNORE_CASE)
        fullUrlRegex.find(normalized)?.let { m ->
            return normalizeHostHomoglyphs(trimTrailingPunct(m.value))
        }

        // 2. Link không có http:// nhưng có www. hoặc tên miền + TLD nổi tiếng (vd: "vào bit.ly/abc123 nhé")
        val domainRegex = Regex(
            "(?:^|[\\s(\\[{\"'=:])((?:www\\.)?[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(?:\\.[a-zA-Z0-9-]{1,63})*\\.(?:$TLD_ALT)(?:/[^\\s\"'<>()\\[\\]{}]*)?)",
            RegexOption.IGNORE_CASE
        )
        domainRegex.find(normalized)?.let { m ->
            val candidate = normalizeHostHomoglyphs(trimTrailingPunct(m.groupValues[1]))
            if (!candidate.contains('@') && looksLikeDomainOrHostPath(candidate)) {
                return "https://$candidate"
            }
        }
        return null
    }

    private fun normalizeHostHomoglyphs(urlOrHost: String): String {
        val schemeSplit = Regex("^(https?://)(.*)$", RegexOption.IGNORE_CASE).find(urlOrHost)
        val scheme = schemeSplit?.groupValues?.get(1)?.lowercase() ?: ""
        val rest = schemeSplit?.groupValues?.get(2) ?: urlOrHost
        val slashIdx = rest.indexOf('/')
        val hostPart = if (slashIdx >= 0) rest.substring(0, slashIdx) else rest
        val pathPart = if (slashIdx >= 0) rest.substring(slashIdx) else ""

        // Chỉ đổi ký tự Cyrillic/lookalike ở phần tên miền, giữ nguyên path/query
        val fixedHost = buildString(hostPart.length) {
            for (ch in hostPart) {
                append(
                    when (ch) {
                        'а', 'А' -> 'a'
                        'е', 'Е' -> 'e'
                        'о', 'О' -> 'o'
                        'р', 'Р' -> 'p'
                        'с', 'С' -> 'c'
                        'х', 'Х' -> 'x'
                        'у', 'У' -> 'y'
                        'і', 'І' -> 'i'
                        else -> ch
                    }
                )
            }
        }
        return "$scheme$fixedHost$pathPart"
    }

    private fun looksLikeDomainOrHostPath(candidate: String): Boolean {
        if (candidate.contains('@') || candidate.contains(' ')) return false
        val withoutScheme = candidate.removePrefix("https://").removePrefix("http://")
        val hostPort = withoutScheme.substringBefore('/').substringBefore('?').substringBefore('#')
        val host = hostPort.substringBefore(':').lowercase()
        if (host.isBlank() || !host.contains('.') || host.startsWith('.') || host.endsWith('.')) return false
        if (host.contains("..")) return false

        // IPv4 hợp lệ (vd: 192.168.1.1)
        if (Regex("^\\d{1,3}(\\.\\d{1,3}){3}$").matches(host)) return true

        val tld = host.substringAfterLast('.')
        if (!KNOWN_TLDS.contains(tld)) return false
        val labels = host.split('.')
        return labels.size >= 2 && labels.all { lbl ->
            lbl.isNotEmpty() && lbl.length <= 63 && Regex("^[a-z0-9-]+$").matches(lbl) && !lbl.startsWith('-') && !lbl.endsWith('-')
        }
    }

    private fun validateAndFinalizeUrl(rawUrl: String): String? {
        val cleaned = trimTrailingPunct(rawUrl.trim())
        if (!cleaned.startsWith("http://", true) && !cleaned.startsWith("https://", true)) return null
        return runCatching {
            val uri = URI(cleaned)
            val host = uri.host?.lowercase().orEmpty()
            if (host.isBlank()) return null
            if (host != "localhost" && !Regex("^\\d{1,3}(\\.\\d{1,3}){3}$").matches(host)) {
                val tld = host.substringAfterLast('.', "")
                if (!KNOWN_TLDS.contains(tld)) return null
            }
            cleaned
        }.getOrNull()
    }

    private fun unwrapRedirectUrl(url: String): String {
        return runCatching {
            val low = url.lowercase()
            val isWrapper = low.contains("l.facebook.com/l.php") ||
                low.contains("lm.facebook.com/l.php") ||
                low.contains("google.com/url?") ||
                low.contains("youtube.com/redirect?")
            if (!isWrapper) return url

            val query = url.substringAfter('?', "")
            if (query.isBlank()) return url
            val targetKeys = setOf("u", "q", "url")
            for (pair in query.split('&')) {
                val k = pair.substringBefore('=').lowercase()
                val v = pair.substringAfter('=', "")
                if (k in targetKeys && v.isNotBlank()) {
                    val decoded = URLDecoder.decode(v, "UTF-8").trim()
                    if (decoded.startsWith("http://", true) || decoded.startsWith("https://", true)) {
                        return decoded
                    }
                }
            }
            url
        }.getOrDefault(url)
    }

    private fun decodeBase64Url(token: String): String? {
        return runCatching {
            val compact = token.replace(Regex("\\s+"), "")
            val std = compact.replace('-', '+').replace('_', '/')
            val padded = when (std.length % 4) {
                2 -> "$std=="
                3 -> "$std="
                else -> std
            }
            val bytes = Base64.getDecoder().decode(padded)
            val text = String(bytes, Charsets.UTF_8).trim()
            if (text.startsWith("http://", true) || text.startsWith("https://", true)) {
                text.split(Regex("\\s+")).firstOrNull()
            } else null
        }.getOrNull()
    }

    private fun trimTrailingPunct(s: String): String {
        return s.trimEnd('.', ',', ';', '!', '?', ')', ']', '}', '"', '\'')
    }

    private fun containsVietnameseWords(s: String): Boolean {
        return Regex("[àáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ]", RegexOption.IGNORE_CASE)
            .containsMatchIn(s)
    }

    private fun describeRepairReason(original: String, repaired: String): String {
        val low = original.lowercase()
        return when {
            low.contains("hxxp") || low.contains("htps") || low.contains("ttps://") || low.contains(";//") ->
                "Đã sửa giao thức bị lách luật"
            low.contains("[.]") || low.contains("(.)") || low.contains("{.}") || low.contains("chấm") || low.contains("dot") ->
                "Đã khôi phục dấu chấm bị lách luật"
            original.contains(" . ") || original.contains(" / ") ->
                "Đã ghép khoảng trắng trong link"
            original.contains(",") ->
                "Đã sửa dấu phẩy thành dấu chấm"
            else -> "Đã chuẩn hóa link tự động"
        }
    }
}
