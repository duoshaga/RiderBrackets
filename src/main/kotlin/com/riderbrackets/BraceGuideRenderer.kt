package com.riderbrackets

import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.VisualPosition
import com.intellij.openapi.editor.markup.CustomHighlighterRenderer
import com.intellij.openapi.editor.markup.RangeHighlighter
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.RenderingHints
import kotlin.math.max
import kotlin.math.min

internal class BraceGuideRenderer(
    private val openOffset: Int,
    private val closeOffset: Int,
    private val color: Color,
) : CustomHighlighterRenderer {
    override fun paint(editor: Editor, highlighter: RangeHighlighter, g: Graphics) {
        if (editor.document.textLength == 0) {
            return
        }

        val open = min(openOffset, editor.document.textLength - 1)
        val close = min(closeOffset, editor.document.textLength - 1)
        val openPosition = editor.offsetToVisualPosition(open)
        val closePosition = editor.offsetToVisualPosition(close)
        if (openPosition.line >= closePosition.line) {
            return
        }

        val visible = editor.scrollingModel.visibleArea
        val fontMetrics = editor.contentComponent.getFontMetrics(editor.contentComponent.font)
        val x = editor.visualPositionToXY(openPosition).x + max(1, fontMetrics.charWidth('{') / 2)
        val y1 = editor.visualPositionToXY(VisualPosition(openPosition.line, 0)).y + editor.lineHeight
        val y2 = editor.visualPositionToXY(VisualPosition(closePosition.line, 0)).y
        if (y2 < visible.y || y1 > visible.y + visible.height) {
            return
        }

        val g2 = g.create() as Graphics2D
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
            g2.color = color
            g2.stroke = BasicStroke(1.5f)
            g2.drawLine(x, max(y1, visible.y), x, min(y2, visible.y + visible.height))
        } finally {
            g2.dispose()
        }
    }
}

internal data class BraceGuide(
    val openOffset: Int,
    val closeOffset: Int,
    val depth: Int,
)
