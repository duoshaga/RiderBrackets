package com.riderbrackets

import com.intellij.openapi.editor.Document
import kotlin.math.max

internal object BracketScanner {
    fun scan(
        document: Document,
        startOffset: Int,
        endOffset: Int,
        initialDepth: Int,
        initialState: ScannerState,
        profile: LanguageProfile,
        maxBrackets: Int,
    ): List<BracketToken> {
        val result = ArrayList<BracketToken>()
        scanInternal(document, startOffset, endOffset, initialDepth, initialState, profile, maxBrackets, result)
        return result
    }

    fun scanState(
        document: Document,
        startOffset: Int,
        endOffset: Int,
        initialDepth: Int,
        initialState: ScannerState,
        profile: LanguageProfile,
    ): ScanPosition =
        scanInternal(document, startOffset, endOffset, initialDepth, initialState, profile, 0, null)

    private fun scanInternal(
        document: Document,
        startOffset: Int,
        endOffset: Int,
        initialDepth: Int,
        initialState: ScannerState,
        profile: LanguageProfile,
        maxBrackets: Int,
        output: MutableList<BracketToken>?,
    ): ScanPosition {
        val chars = document.charsSequence
        var i = startOffset
        var depth = initialDepth
        var state = initialState
        var escaped = false

        loop@ while (i < endOffset) {
            val c = chars[i]

            when (state) {
                ScannerState.Normal -> {
                    val lineComment = profile.lineCommentPrefixes.firstOrNull { chars.startsWithAt(i, endOffset, it) }
                    val blockComment = profile.blockCommentPairs.firstOrNull { chars.startsWithAt(i, endOffset, it.start) }
                    when {
                        lineComment != null -> {
                            state = ScannerState.LineComment
                            i += lineComment.length
                            continue@loop
                        }
                        blockComment != null -> {
                            state = ScannerState.BlockComment(blockComment.end)
                            i += blockComment.start.length
                            continue@loop
                        }
                        profile.tripleQuotedStrings && chars.startsWithAt(i, endOffset, "'''") -> {
                            state = ScannerState.TripleSingleString
                            i += 3
                            continue@loop
                        }
                        profile.tripleQuotedStrings && chars.startsWithAt(i, endOffset, "\"\"\"") -> {
                            state = ScannerState.TripleDoubleString
                            i += 3
                            continue@loop
                        }
                        c == '\'' -> {
                            state = ScannerState.SingleString
                            escaped = false
                        }
                        c == '"' -> {
                            state = ScannerState.DoubleString
                            escaped = false
                        }
                        c == '`' && profile.backtickStrings -> {
                            state = ScannerState.BacktickString
                            escaped = false
                        }
                        c in profile.openingBrackets -> {
                            emit(output, i, c, depth, maxBrackets)
                            depth++
                        }
                        c in profile.closingBrackets -> {
                            depth = max(0, depth - 1)
                            emit(output, i, c, depth, maxBrackets)
                        }
                    }
                }
                ScannerState.LineComment -> {
                    if (c == '\n') {
                        state = ScannerState.Normal
                    }
                }
                is ScannerState.BlockComment -> {
                    val end = state.end
                    if (chars.startsWithAt(i, endOffset, end)) {
                        state = ScannerState.Normal
                        i += end.length - 1
                    }
                }
                ScannerState.SingleString -> {
                    if (c == '\'' && !escaped) {
                        state = ScannerState.Normal
                    }
                    escaped = c == '\\' && !escaped
                }
                ScannerState.DoubleString -> {
                    if (c == '"' && !escaped) {
                        state = ScannerState.Normal
                    }
                    escaped = c == '\\' && !escaped
                }
                ScannerState.BacktickString -> {
                    if (c == '`' && !escaped) {
                        state = ScannerState.Normal
                    }
                    escaped = c == '\\' && !escaped
                }
                ScannerState.TripleSingleString -> {
                    if (chars.startsWithAt(i, endOffset, "'''")) {
                        state = ScannerState.Normal
                        i += 2
                    }
                }
                ScannerState.TripleDoubleString -> {
                    if (chars.startsWithAt(i, endOffset, "\"\"\"")) {
                        state = ScannerState.Normal
                        i += 2
                    }
                }
            }

            i++
        }

        return ScanPosition(depth, state)
    }

    private fun emit(output: MutableList<BracketToken>?, offset: Int, char: Char, depth: Int, maxBrackets: Int) {
        if (output == null) {
            return
        }
        if (output.size < maxBrackets) {
            output += BracketToken(offset, char, depth)
        }
    }

    private fun CharSequence.startsWithAt(offset: Int, limit: Int, value: String): Boolean {
        if (offset + value.length > limit) {
            return false
        }
        for (index in value.indices) {
            if (this[offset + index] != value[index]) {
                return false
            }
        }
        return true
    }
}

internal data class BracketToken(
    val offset: Int,
    val char: Char,
    val depth: Int,
)

internal sealed interface ScannerState {
    data object Normal : ScannerState
    data object LineComment : ScannerState
    data class BlockComment(val end: String) : ScannerState
    data object SingleString : ScannerState
    data object DoubleString : ScannerState
    data object BacktickString : ScannerState
    data object TripleSingleString : ScannerState
    data object TripleDoubleString : ScannerState
}
