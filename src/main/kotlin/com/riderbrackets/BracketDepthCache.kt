package com.riderbrackets

import com.intellij.openapi.editor.Document
import kotlin.math.max
import kotlin.math.min

internal class BracketDepthCache {
    private val chunks = sortedMapOf<Int, ScanPosition>()

    fun invalidateFromLine(line: Int) {
        val firstChunk = max(0, line / CHUNK_LINES)
        chunks.tailMap(firstChunk).clear()
    }

    fun stateBeforeLine(
        document: Document,
        line: Int,
        profile: LanguageProfile,
    ): ScanPosition {
        if (line <= 0 || document.textLength == 0) {
            return ScanPosition(0, ScannerState.Normal)
        }

        val targetLine = min(line, document.lineCount - 1)
        val targetChunk = targetLine / CHUNK_LINES
        val earlierChunks = chunks.headMap(targetChunk)
        val cachedStart = if (earlierChunks.isEmpty()) null else earlierChunks.lastKey()
        var currentChunk = 0
        var position = ScanPosition(0, ScannerState.Normal)

        if (cachedStart != null) {
            currentChunk = cachedStart + 1
            position = chunks.getValue(cachedStart)
        } else {
            val targetOffset = document.getLineStartOffset(targetLine)
            if (targetOffset > MAX_SYNC_PRESCAN_CHARS) {
                return ScanPosition(0, ScannerState.Normal)
            }
        }

        while (currentChunk < targetChunk) {
            val chunkStartLine = currentChunk * CHUNK_LINES
            val chunkEndLine = min(document.lineCount - 1, chunkStartLine + CHUNK_LINES - 1)
            val chunkStart = document.getLineStartOffset(chunkStartLine)
            val chunkEnd = if (chunkEndLine + 1 < document.lineCount) {
                document.getLineStartOffset(chunkEndLine + 1)
            } else {
                document.getLineEndOffset(chunkEndLine)
            }
            position = BracketScanner.scanState(document, chunkStart, chunkEnd, position.depth, position.scannerState, profile)
            chunks[currentChunk] = position
            currentChunk++
        }

        val chunkLine = targetChunk * CHUNK_LINES
        val startOffset = document.getLineStartOffset(chunkLine)
        val endOffset = document.getLineStartOffset(targetLine)
        return BracketScanner.scanState(document, startOffset, endOffset, position.depth, position.scannerState, profile)
    }

    private companion object {
        const val CHUNK_LINES = 220
        const val MAX_SYNC_PRESCAN_CHARS = 1_500_000
    }
}

internal data class ScanPosition(
    val depth: Int,
    val scannerState: ScannerState,
)
