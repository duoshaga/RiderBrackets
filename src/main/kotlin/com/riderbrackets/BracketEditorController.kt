package com.riderbrackets

import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.event.DocumentEvent
import com.intellij.openapi.editor.event.DocumentListener
import com.intellij.openapi.editor.event.VisibleAreaEvent
import com.intellij.openapi.editor.event.VisibleAreaListener
import com.intellij.openapi.editor.markup.HighlighterLayer
import com.intellij.openapi.editor.markup.HighlighterTargetArea
import com.intellij.openapi.editor.markup.RangeHighlighter
import com.intellij.openapi.editor.markup.TextAttributes
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Disposer
import com.intellij.util.Alarm
import com.riderbrackets.settings.RiderBracketsSettings
import java.awt.Color
import java.awt.Point
import kotlin.math.max
import kotlin.math.min

internal class BracketEditorController(
    private val project: Project,
    private val editor: Editor,
) : Disposable {
    private val alarm = Alarm(Alarm.ThreadToUse.SWING_THREAD, this)
    private val cache = BracketDepthCache()
    private val highlighters = mutableListOf<RangeHighlighter>()

    private val documentListener = object : DocumentListener {
        override fun documentChanged(event: DocumentEvent) {
            val line = if (editor.document.textLength == 0) {
                0
            } else {
                editor.document.getLineNumber(min(event.offset, editor.document.textLength - 1))
            }
            cache.invalidateFromLine(line)
            scheduleUpdate()
        }
    }

    private val visibleAreaListener = object : VisibleAreaListener {
        override fun visibleAreaChanged(event: VisibleAreaEvent) {
            scheduleUpdate()
        }
    }

    init {
        editor.document.addDocumentListener(documentListener, this)
        editor.scrollingModel.addVisibleAreaListener(visibleAreaListener)
    }

    fun scheduleUpdate() {
        if (Disposer.isDisposed(this)) {
            return
        }

        alarm.cancelAllRequests()
        alarm.addRequest({ updateHighlighting() }, UPDATE_DELAY_MS)
    }

    override fun dispose() {
        alarm.cancelAllRequests()
        editor.document.removeDocumentListener(documentListener)
        editor.scrollingModel.removeVisibleAreaListener(visibleAreaListener)
        clearHighlighters()
    }

    private fun updateHighlighting() {
        if (project.isDisposed || editor.isDisposed) {
            return
        }

        val settings = RiderBracketsSettings.getInstance().state
        if (!settings.enabled) {
            clearHighlighters()
            return
        }

        val document = editor.document
        if (document.textLength == 0) {
            clearHighlighters()
            return
        }

        val visible = editor.scrollingModel.visibleArea
        val startLine = max(0, editor.xyToLogicalPosition(Point(0, max(0, visible.y))).line - settings.visibleLineMargin)
        val endLine = min(
            document.lineCount - 1,
            editor.xyToLogicalPosition(Point(0, max(0, visible.y + visible.height))).line + settings.visibleLineMargin,
        )

        val startOffset = document.getLineStartOffset(startLine)
        val endOffset = document.getLineEndOffset(endLine)
        val profile = LanguageProfile.forEditor(editor)
        val base = cache.stateBeforeLine(document, startLine, profile)
        val brackets = BracketScanner.scan(
            document = document,
            startOffset = startOffset,
            endOffset = endOffset,
            initialDepth = base.depth,
            initialState = base.scannerState,
            profile = profile,
            maxBrackets = settings.maxVisibleBrackets,
        )

        ApplicationManager.getApplication().invokeLater {
            if (!project.isDisposed && !editor.isDisposed && !Disposer.isDisposed(this)) {
                replaceHighlighters(brackets, settings.paletteColors())
            }
        }
    }

    private fun replaceHighlighters(brackets: List<BracketToken>, palette: List<Color>) {
        clearHighlighters()
        if (palette.isEmpty()) {
            return
        }

        val markup = editor.markupModel
        for (token in brackets) {
            val attributes = TextAttributes().also {
                it.foregroundColor = palette[token.depth % palette.size]
            }
            highlighters += markup.addRangeHighlighter(
                token.offset,
                token.offset + 1,
                HighlighterLayer.ADDITIONAL_SYNTAX + 10,
                attributes,
                HighlighterTargetArea.EXACT_RANGE,
            )
        }
    }

    private fun clearHighlighters() {
        val markup = editor.markupModel
        highlighters.forEach { markup.removeHighlighter(it) }
        highlighters.clear()
    }

    private fun RiderBracketsSettings.State.paletteColors(): List<Color> =
        palette.mapNotNull { runCatching { Color.decode(it) }.getOrNull() }

    private companion object {
        const val UPDATE_DELAY_MS = 45
    }
}
