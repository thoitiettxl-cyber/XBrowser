package com.xbrowser.turbo

enum class VietnameseImeMode(val code: String, val label: String) {
    OFF("off", "Tắt"),
    TELEX("telex", "Telex"),
    VNI("vni", "VNI");

    fun next(): VietnameseImeMode = when (this) {
        OFF -> TELEX
        TELEX -> VNI
        VNI -> OFF
    }

    companion object {
        fun fromCode(code: String?): VietnameseImeMode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: TELEX
    }
}

/**
 * Bộ gõ Tiếng Việt tích hợp (Telex / VNI) cho WebView.
 * 100% TrustedHTML-safe (không sử dụng innerHTML / outerHTML / document.write).
 * Hỗ trợ <input>, <textarea> và [contenteditable="true"] (YouTube, mạng xã hội, diễn đàn...).
 */
object VietnameseInputEngine {

    fun buildScript(mode: VietnameseImeMode): String {
        val modeCode = mode.code
        return """
            (function() {
                try {
                    window.__xbViImeMode = '$modeCode';
                    if (window.__xbViImeInstalled) return;
                    window.__xbViImeInstalled = true;

                    var VOWEL_TABLE = {
                        'a': ['a', 'á', 'à', 'ả', 'ã', 'ạ'],
                        'ă': ['ă', 'ắ', 'ằ', 'ẳ', 'ẵ', 'ặ'],
                        'â': ['â', 'ấ', 'ầ', 'ẩ', 'ẫ', 'ậ'],
                        'e': ['e', 'é', 'è', 'ẻ', 'ẽ', 'ẹ'],
                        'ê': ['ê', 'ế', 'ề', 'ể', 'ễ', 'ệ'],
                        'i': ['i', 'í', 'ì', 'ỉ', 'ĩ', 'ị'],
                        'o': ['o', 'ó', 'ò', 'ỏ', 'õ', 'ọ'],
                        'ô': ['ô', 'ố', 'ồ', 'ổ', 'ỗ', 'ộ'],
                        'ơ': ['ơ', 'ớ', 'ờ', 'ở', 'ỡ', 'ợ'],
                        'u': ['u', 'ú', 'ù', 'ủ', 'ũ', 'ụ'],
                        'ư': ['ư', 'ứ', 'ừ', 'ử', 'ữ', 'ự'],
                        'y': ['y', 'ý', 'ỳ', 'ỷ', 'ỹ', 'ỵ']
                    };

                    var CHAR_INFO = {};
                    Object.keys(VOWEL_TABLE).forEach(function(base) {
                        var arr = VOWEL_TABLE[base];
                        for (var t = 0; t < arr.length; t++) {
                            var lo = arr[t];
                            var up = lo.toUpperCase();
                            CHAR_INFO[lo] = { base: base, tone: t, upper: false };
                            CHAR_INFO[up] = { base: base, tone: t, upper: true };
                        }
                    });

                    function makeVowel(base, tone, upper) {
                        var arr = VOWEL_TABLE[base];
                        if (!arr) return base;
                        var ch = arr[tone] || arr[0];
                        return upper ? ch.toUpperCase() : ch;
                    }

                    function isVowelChar(ch) {
                        return !!CHAR_INFO[ch];
                    }

                    function isWordChar(ch) {
                        if (!ch) return false;
                        return /[a-zA-Z0-9đĐ]/.test(ch) || !!CHAR_INFO[ch];
                    }

                    function findToneTargetIndex(chars) {
                        var vowelIdxs = [];
                        for (var i = 0; i < chars.length; i++) {
                            if (isVowelChar(chars[i])) vowelIdxs.push(i);
                        }
                        if (vowelIdxs.length === 0) return -1;

                        // Bỏ qua 'u' trong 'qu' và 'i' trong 'gi' nếu đứng trước nguyên âm khác
                        if (vowelIdxs.length >= 2) {
                            var first = vowelIdxs[0];
                            if (first > 0) {
                                var prev = chars[first - 1].toLowerCase();
                                var curBase = CHAR_INFO[chars[first]].base;
                                if ((prev === 'q' && curBase === 'u') || (prev === 'g' && curBase === 'i')) {
                                    vowelIdxs.shift();
                                }
                            }
                        }
                        if (vowelIdxs.length === 1) return vowelIdxs[0];

                        // Ưu tiên nguyên âm có dấu phụ (ă, â, ê, ô, ơ, ư); nếu có cụm ươ thì đặt lên ơ
                        var modified = [];
                        for (var m = 0; m < vowelIdxs.length; m++) {
                            var b = CHAR_INFO[chars[vowelIdxs[m]]].base;
                            if (b === 'ă' || b === 'â' || b === 'ê' || b === 'ô' || b === 'ơ' || b === 'ư') {
                                modified.push(vowelIdxs[m]);
                            }
                        }
                        if (modified.length > 0) return modified[modified.length - 1];

                        if (vowelIdxs.length >= 3) return vowelIdxs[1];

                        // 2 nguyên âm không dấu phụ
                        var lastV = vowelIdxs[vowelIdxs.length - 1];
                        var hasTrailingConsonant = lastV < chars.length - 1;
                        if (hasTrailingConsonant) return lastV;

                        var pair = CHAR_INFO[chars[vowelIdxs[0]]].base + CHAR_INFO[chars[vowelIdxs[1]]].base;
                        if (pair === 'oa' || pair === 'oe' || pair === 'uy') return vowelIdxs[1];
                        return vowelIdxs[0];
                    }

                    function normalizeTonePosition(chars) {
                        var existingTone = 0;
                        var existingIdx = -1;
                        for (var i = 0; i < chars.length; i++) {
                            var info = CHAR_INFO[chars[i]];
                            if (info && info.tone > 0) {
                                existingTone = info.tone;
                                existingIdx = i;
                                break;
                            }
                        }
                        if (existingTone === 0) return;
                        var targetIdx = findToneTargetIndex(chars);
                        if (targetIdx >= 0 && targetIdx !== existingIdx) {
                            var oldInfo = CHAR_INFO[chars[existingIdx]];
                            var newInfo = CHAR_INFO[chars[targetIdx]];
                            chars[existingIdx] = makeVowel(oldInfo.base, 0, oldInfo.upper);
                            chars[targetIdx] = makeVowel(newInfo.base, existingTone, newInfo.upper);
                        }
                    }

                    function applyTone(word, toneNum, rawKey) {
                        var chars = Array.from(word);
                        var targetIdx = findToneTargetIndex(chars);
                        if (targetIdx < 0) return null;

                        var existingTone = 0;
                        for (var i = 0; i < chars.length; i++) {
                            var inf = CHAR_INFO[chars[i]];
                            if (inf && inf.tone > 0) {
                                existingTone = inf.tone;
                                chars[i] = makeVowel(inf.base, 0, inf.upper);
                            }
                        }
                        if (toneNum === 0) {
                            if (existingTone === 0) return null;
                            return chars.join('');
                        }
                        if (existingTone === toneNum) {
                            // Gõ lặp phím dấu -> hoàn tác về ký tự gốc (Unikey behavior)
                            return chars.join('') + rawKey;
                        }
                        var tInfo = CHAR_INFO[chars[targetIdx]];
                        chars[targetIdx] = makeVowel(tInfo.base, toneNum, tInfo.upper);
                        return chars.join('');
                    }

                    function transformWord(wordBeforeKey, rawKey, mode) {
                        if (!rawKey || rawKey.length !== 1) return null;
                        var k = rawKey.toLowerCase();
                        var chars = Array.from(wordBeforeKey);
                        if (chars.length === 0) {
                            if (mode === 'telex' && k === 'w') {
                                return rawKey === 'W' ? 'Ư' : 'ư';
                            }
                            return null;
                        }

                        if (mode === 'telex') {
                            var toneMap = { 's': 1, 'f': 2, 'r': 3, 'x': 4, 'j': 5, 'z': 0 };
                            if (toneMap.hasOwnProperty(k)) {
                                return applyTone(wordBeforeKey, toneMap[k], rawKey);
                            }
                            if (k === 'd') {
                                for (var di = chars.length - 1; di >= 0; di--) {
                                    if (chars[di] === 'd' || chars[di] === 'D') {
                                        chars[di] = chars[di] === 'D' ? 'Đ' : 'đ';
                                        return chars.join('');
                                    }
                                    if (chars[di] === 'đ' || chars[di] === 'Đ') {
                                        chars[di] = chars[di] === 'Đ' ? 'D' : 'd';
                                        return chars.join('') + rawKey;
                                    }
                                }
                                return null;
                            }
                            if (k === 'a' || k === 'e' || k === 'o') {
                                var circumMap = { 'a': 'â', 'e': 'ê', 'o': 'ô' };
                                var targetBase = circumMap[k];
                                for (var ci = chars.length - 1; ci >= 0; ci--) {
                                    var info = CHAR_INFO[chars[ci]];
                                    if (!info) continue;
                                    if (info.base === k) {
                                        chars[ci] = makeVowel(targetBase, info.tone, info.upper);
                                        normalizeTonePosition(chars);
                                        return chars.join('');
                                    }
                                    if (info.base === targetBase) {
                                        chars[ci] = makeVowel(k, info.tone, info.upper);
                                        normalizeTonePosition(chars);
                                        return chars.join('') + rawKey;
                                    }
                                }
                                return null;
                            }
                            if (k === 'w') {
                                // Đặc biệt cụm 'uo' + 'w' -> 'ươ' (ví dụ: duongw -> dương, dduwowngf -> đường)
                                for (var uoi = chars.length - 2; uoi >= 0; uoi--) {
                                    var i1 = CHAR_INFO[chars[uoi]];
                                    var i2 = CHAR_INFO[chars[uoi + 1]];
                                    if (i1 && i2 && (i1.base === 'u' || i1.base === 'ư') && i2.base === 'o') {
                                        chars[uoi] = makeVowel('ư', i1.tone, i1.upper);
                                        chars[uoi + 1] = makeVowel('ơ', i2.tone, i2.upper);
                                        normalizeTonePosition(chars);
                                        return chars.join('');
                                    }
                                    if (i1 && i2 && i1.base === 'ư' && i2.base === 'ơ') {
                                        chars[uoi] = makeVowel('u', i1.tone, i1.upper);
                                        chars[uoi + 1] = makeVowel('o', i2.tone, i2.upper);
                                        normalizeTonePosition(chars);
                                        return chars.join('') + rawKey;
                                    }
                                }
                                for (var wi = chars.length - 1; wi >= 0; wi--) {
                                    var wiInfo = CHAR_INFO[chars[wi]];
                                    if (!wiInfo) continue;
                                    if (wiInfo.base === 'a') {
                                        chars[wi] = makeVowel('ă', wiInfo.tone, wiInfo.upper);
                                        normalizeTonePosition(chars);
                                        return chars.join('');
                                    }
                                    if (wiInfo.base === 'o') {
                                        chars[wi] = makeVowel('ơ', wiInfo.tone, wiInfo.upper);
                                        normalizeTonePosition(chars);
                                        return chars.join('');
                                    }
                                    if (wiInfo.base === 'u') {
                                        chars[wi] = makeVowel('ư', wiInfo.tone, wiInfo.upper);
                                        normalizeTonePosition(chars);
                                        return chars.join('');
                                    }
                                    if (wiInfo.base === 'ă' || wiInfo.base === 'ơ' || wiInfo.base === 'ư') {
                                        var revert = wiInfo.base === 'ă' ? 'a' : (wiInfo.base === 'ơ' ? 'o' : 'u');
                                        chars[wi] = makeVowel(revert, wiInfo.tone, wiInfo.upper);
                                        normalizeTonePosition(chars);
                                        return chars.join('') + rawKey;
                                    }
                                }
                                return null;
                            }
                        } else if (mode === 'vni') {
                            var vniTone = { '1': 1, '2': 2, '3': 3, '4': 4, '5': 5, '0': 0 };
                            if (vniTone.hasOwnProperty(k)) {
                                return applyTone(wordBeforeKey, vniTone[k], rawKey);
                            }
                            if (k === '9') {
                                for (var vdi = chars.length - 1; vdi >= 0; vdi--) {
                                    if (chars[vdi] === 'd' || chars[vdi] === 'D') {
                                        chars[vdi] = chars[vdi] === 'D' ? 'Đ' : 'đ';
                                        return chars.join('');
                                    }
                                    if (chars[vdi] === 'đ' || chars[vdi] === 'Đ') {
                                        chars[vdi] = chars[vdi] === 'Đ' ? 'D' : 'd';
                                        return chars.join('') + rawKey;
                                    }
                                }
                                return null;
                            }
                            if (k === '6') {
                                var c6 = { 'a': 'â', 'e': 'ê', 'o': 'ô' };
                                var r6 = { 'â': 'a', 'ê': 'e', 'ô': 'o' };
                                for (var i6 = chars.length - 1; i6 >= 0; i6--) {
                                    var inf6 = CHAR_INFO[chars[i6]];
                                    if (!inf6) continue;
                                    if (c6[inf6.base]) {
                                        chars[i6] = makeVowel(c6[inf6.base], inf6.tone, inf6.upper);
                                        normalizeTonePosition(chars);
                                        return chars.join('');
                                    }
                                    if (r6[inf6.base]) {
                                        chars[i6] = makeVowel(r6[inf6.base], inf6.tone, inf6.upper);
                                        normalizeTonePosition(chars);
                                        return chars.join('') + rawKey;
                                    }
                                }
                                return null;
                            }
                            if (k === '7') {
                                for (var u7 = chars.length - 2; u7 >= 0; u7--) {
                                    var a7 = CHAR_INFO[chars[u7]];
                                    var b7 = CHAR_INFO[chars[u7 + 1]];
                                    if (a7 && b7 && (a7.base === 'u' || a7.base === 'ư') && b7.base === 'o') {
                                        chars[u7] = makeVowel('ư', a7.tone, a7.upper);
                                        chars[u7 + 1] = makeVowel('ơ', b7.tone, b7.upper);
                                        normalizeTonePosition(chars);
                                        return chars.join('');
                                    }
                                    if (a7 && b7 && a7.base === 'ư' && b7.base === 'ơ') {
                                        chars[u7] = makeVowel('u', a7.tone, a7.upper);
                                        chars[u7 + 1] = makeVowel('o', b7.tone, b7.upper);
                                        normalizeTonePosition(chars);
                                        return chars.join('') + rawKey;
                                    }
                                }
                                for (var i7 = chars.length - 1; i7 >= 0; i7--) {
                                    var inf7 = CHAR_INFO[chars[i7]];
                                    if (!inf7) continue;
                                    if (inf7.base === 'o' || inf7.base === 'u') {
                                        chars[i7] = makeVowel(inf7.base === 'o' ? 'ơ' : 'ư', inf7.tone, inf7.upper);
                                        normalizeTonePosition(chars);
                                        return chars.join('');
                                    }
                                    if (inf7.base === 'ơ' || inf7.base === 'ư') {
                                        chars[i7] = makeVowel(inf7.base === 'ơ' ? 'o' : 'u', inf7.tone, inf7.upper);
                                        normalizeTonePosition(chars);
                                        return chars.join('') + rawKey;
                                    }
                                }
                                return null;
                            }
                            if (k === '8') {
                                for (var i8 = chars.length - 1; i8 >= 0; i8--) {
                                    var inf8 = CHAR_INFO[chars[i8]];
                                    if (!inf8) continue;
                                    if (inf8.base === 'a') {
                                        chars[i8] = makeVowel('ă', inf8.tone, inf8.upper);
                                        normalizeTonePosition(chars);
                                        return chars.join('');
                                    }
                                    if (inf8.base === 'ă') {
                                        chars[i8] = makeVowel('a', inf8.tone, inf8.upper);
                                        normalizeTonePosition(chars);
                                        return chars.join('') + rawKey;
                                    }
                                }
                                return null;
                            }
                        }
                        return null;
                    }

                    // Expose helper cho unit test và kiểm thử
                    window.__xbViTransform = function(text, mode) {
                        var m = mode || window.__xbViImeMode || 'telex';
                        if (m === 'off') return text;
                        var out = '';
                        var arr = Array.from(text || '');
                        for (var i = 0; i < arr.length; i++) {
                            var ch = arr[i];
                            if (/[a-zA-Z0-9]/.test(ch)) {
                                var start = out.length;
                                while (start > 0 && isWordChar(out.charAt(start - 1))) start--;
                                var word = out.slice(start);
                                var rep = transformWord(word, ch, m);
                                if (rep !== null) {
                                    out = out.slice(0, start) + rep;
                                    continue;
                                }
                            }
                            out += ch;
                        }
                        return out;
                    };

                    function isEligibleInput(el) {
                        if (!el) return false;
                        if (el.isContentEditable) return true;
                        var tag = (el.tagName || '').toUpperCase();
                        if (tag === 'TEXTAREA') return !el.readOnly && !el.disabled;
                        if (tag === 'INPUT') {
                            if (el.readOnly || el.disabled) return false;
                            var type = (el.type || 'text').toLowerCase();
                            var blocked = ['password', 'email', 'url', 'number', 'tel', 'date', 'time', 'month', 'week', 'color', 'file', 'hidden', 'checkbox', 'radio', 'range', 'submit', 'button'];
                            if (blocked.indexOf(type) !== -1) return false;
                            var im = (el.getAttribute('inputmode') || '').toLowerCase();
                            if (im === 'email' || im === 'url' || im === 'numeric' || im === 'tel') return false;
                            return true;
                        }
                        return false;
                    }

                    var processing = false;
                    document.addEventListener('input', function(e) {
                        if (processing) return;
                        var mode = window.__xbViImeMode || 'off';
                        if (mode === 'off') return;
                        if (e.isComposing) return;
                        var key = e.data;
                        if (!key || key.length !== 1 || !/[a-zA-Z0-9]/.test(key)) return;
                        var el = e.target;
                        if (!isEligibleInput(el)) return;

                        try {
                            if (el.isContentEditable) {
                                var sel = window.getSelection();
                                if (!sel || !sel.rangeCount || !sel.isCollapsed) return;
                                var range = sel.getRangeAt(0);
                                var node = range.startContainer;
                                if (!node || node.nodeType !== 3) return;
                                var offset = range.startOffset;
                                if (offset < 1) return;
                                var txt = node.nodeValue || '';
                                if (txt.charAt(offset - 1) !== key) return;
                                var wordEnd = offset - 1;
                                var wordStart = wordEnd;
                                while (wordStart > 0 && isWordChar(txt.charAt(wordStart - 1))) wordStart--;
                                var wordBefore = txt.slice(wordStart, wordEnd);
                                if (wordBefore.length > 14) return;
                                var transformed = transformWord(wordBefore, key, mode);
                                if (transformed !== null) {
                                    processing = true;
                                    node.nodeValue = txt.slice(0, wordStart) + transformed + txt.slice(offset);
                                    var nextPos = wordStart + transformed.length;
                                    var nr = document.createRange();
                                    nr.setStart(node, nextPos);
                                    nr.collapse(true);
                                    sel.removeAllRanges();
                                    sel.addRange(nr);
                                    processing = false;
                                }
                                return;
                            }

                            var pos = el.selectionStart;
                            if (typeof pos !== 'number' || pos < 1 || el.selectionEnd !== pos) return;
                            var val = el.value || '';
                            if (val.charAt(pos - 1) !== key) return;
                            var wEnd = pos - 1;
                            var wStart = wEnd;
                            while (wStart > 0 && isWordChar(val.charAt(wStart - 1))) wStart--;
                            var beforeWord = val.slice(wStart, wEnd);
                            if (beforeWord.length > 14) return;
                            var replaced = transformWord(beforeWord, key, mode);
                            if (replaced !== null) {
                                processing = true;
                                var nextVal = val.slice(0, wStart) + replaced + val.slice(pos);
                                var nextCaret = wStart + replaced.length;
                                var nativeSetter = Object.getOwnPropertyDescriptor(
                                    el.tagName === 'TEXTAREA' ? HTMLTextAreaElement.prototype : HTMLInputElement.prototype,
                                    'value'
                                );
                                if (nativeSetter && nativeSetter.set) {
                                    nativeSetter.set.call(el, nextVal);
                                } else {
                                    el.value = nextVal;
                                }
                                el.setSelectionRange(nextCaret, nextCaret);
                                el.dispatchEvent(new Event('input', { bubbles: true }));
                                processing = false;
                            }
                        } catch (err) {
                            processing = false;
                        }
                    }, true);
                } catch (e) {}
            })();
        """.trimIndent()
    }
}
