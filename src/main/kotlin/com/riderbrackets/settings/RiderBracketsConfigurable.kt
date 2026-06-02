package com.riderbrackets.settings

import com.intellij.openapi.options.Configurable
import java.awt.BorderLayout
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import java.awt.Insets
import javax.swing.JCheckBox
import javax.swing.JComboBox
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JSpinner
import javax.swing.JTextArea
import javax.swing.SpinnerNumberModel

class RiderBracketsConfigurable : Configurable {
    private var panel: JPanel? = null
    private var enabled: JCheckBox? = null
    private var braceGuideMode: JComboBox<BraceGuideMode>? = null
    private var caretScopeIncludesOpeningBrace: JCheckBox? = null
    private var visibleMargin: JSpinner? = null
    private var maxBrackets: JSpinner? = null
    private var palette: JTextArea? = null

    override fun getDisplayName(): String = "Rider Brackets"

    override fun createComponent(): JComponent {
        val root = JPanel(BorderLayout())
        val form = JPanel(GridBagLayout())
        val constraints = GridBagConstraints().apply {
            anchor = GridBagConstraints.WEST
            fill = GridBagConstraints.HORIZONTAL
            weightx = 1.0
            insets = Insets(6, 6, 6, 6)
        }

        enabled = JCheckBox("Enable rainbow bracket highlighting")
        braceGuideMode = JComboBox(BraceGuideMode.entries.toTypedArray())
        caretScopeIncludesOpeningBrace = JCheckBox("Caret scope includes opening brace")
        visibleMargin = JSpinner(SpinnerNumberModel(120, 20, 1_000, 20))
        maxBrackets = JSpinner(SpinnerNumberModel(8_000, 500, 50_000, 500))
        palette = JTextArea(6, 24)

        constraints.gridx = 0
        constraints.gridy = 0
        constraints.gridwidth = 2
        form.add(enabled, constraints)

        constraints.gridwidth = 1
        constraints.gridy = 1
        form.add(JLabel("Brace guide mode:"), constraints)
        constraints.gridx = 1
        form.add(braceGuideMode, constraints)

        constraints.gridx = 0
        constraints.gridy = 2
        constraints.gridwidth = 2
        form.add(caretScopeIncludesOpeningBrace, constraints)

        constraints.gridwidth = 1
        constraints.gridy = 3
        form.add(JLabel("Visible line margin:"), constraints)
        constraints.gridx = 1
        form.add(visibleMargin, constraints)

        constraints.gridx = 0
        constraints.gridy = 4
        form.add(JLabel("Maximum brackets per update:"), constraints)
        constraints.gridx = 1
        form.add(maxBrackets, constraints)

        constraints.gridx = 0
        constraints.gridy = 5
        constraints.gridwidth = 2
        form.add(JLabel("Bracket palette, one hex color per line:"), constraints)

        constraints.gridy = 6
        form.add(JScrollPane(palette), constraints)

        root.add(form, BorderLayout.NORTH)
        panel = root
        reset()
        return root
    }

    override fun isModified(): Boolean {
        val state = RiderBracketsSettings.getInstance().state
        return enabled?.isSelected != state.enabled ||
            braceGuideMode?.selectedItem != state.braceGuideMode ||
            caretScopeIncludesOpeningBrace?.isSelected != state.caretScopeIncludesOpeningBrace ||
            visibleMargin?.value != state.visibleLineMargin ||
            maxBrackets?.value != state.maxVisibleBrackets ||
            paletteLines() != state.palette
    }

    override fun apply() {
        val state = RiderBracketsSettings.getInstance().state
        state.enabled = enabled?.isSelected ?: state.enabled
        state.braceGuideMode = braceGuideMode?.selectedItem as? BraceGuideMode ?: state.braceGuideMode
        state.braceGuidesEnabled = state.braceGuideMode != BraceGuideMode.NONE
        state.caretScopeIncludesOpeningBrace =
            caretScopeIncludesOpeningBrace?.isSelected ?: state.caretScopeIncludesOpeningBrace
        state.visibleLineMargin = visibleMargin?.value as? Int ?: state.visibleLineMargin
        state.maxVisibleBrackets = maxBrackets?.value as? Int ?: state.maxVisibleBrackets
        val colors = paletteLines()
        if (colors.isNotEmpty()) {
            state.palette = colors.toMutableList()
        }
    }

    override fun reset() {
        val state = RiderBracketsSettings.getInstance().state
        enabled?.isSelected = state.enabled
        braceGuideMode?.selectedItem = state.braceGuideMode
        caretScopeIncludesOpeningBrace?.isSelected = state.caretScopeIncludesOpeningBrace
        visibleMargin?.value = state.visibleLineMargin
        maxBrackets?.value = state.maxVisibleBrackets
        palette?.text = state.palette.joinToString(System.lineSeparator())
    }

    override fun disposeUIResources() {
        panel = null
        enabled = null
        braceGuideMode = null
        caretScopeIncludesOpeningBrace = null
        visibleMargin = null
        maxBrackets = null
        palette = null
    }

    private fun paletteLines(): List<String> =
        palette?.text
            ?.split(Regex("[,;\\s]+"))
            ?.map { it.trim() }
            ?.filter { it.matches(Regex("#[0-9a-fA-F]{6}")) }
            .orEmpty()
}
