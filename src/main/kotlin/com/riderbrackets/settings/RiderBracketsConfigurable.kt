package com.riderbrackets.settings

import com.intellij.openapi.options.Configurable
import java.awt.BorderLayout
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import java.awt.Insets
import javax.swing.JCheckBox
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.JSpinner
import javax.swing.SpinnerNumberModel

class RiderBracketsConfigurable : Configurable {
    private var panel: JPanel? = null
    private var enabled: JCheckBox? = null
    private var visibleMargin: JSpinner? = null
    private var maxBrackets: JSpinner? = null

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
        visibleMargin = JSpinner(SpinnerNumberModel(120, 20, 1_000, 20))
        maxBrackets = JSpinner(SpinnerNumberModel(8_000, 500, 50_000, 500))

        constraints.gridx = 0
        constraints.gridy = 0
        constraints.gridwidth = 2
        form.add(enabled, constraints)

        constraints.gridwidth = 1
        constraints.gridy = 1
        form.add(JLabel("Visible line margin:"), constraints)
        constraints.gridx = 1
        form.add(visibleMargin, constraints)

        constraints.gridx = 0
        constraints.gridy = 2
        form.add(JLabel("Maximum brackets per update:"), constraints)
        constraints.gridx = 1
        form.add(maxBrackets, constraints)

        root.add(form, BorderLayout.NORTH)
        panel = root
        reset()
        return root
    }

    override fun isModified(): Boolean {
        val state = RiderBracketsSettings.getInstance().state
        return enabled?.isSelected != state.enabled ||
            visibleMargin?.value != state.visibleLineMargin ||
            maxBrackets?.value != state.maxVisibleBrackets
    }

    override fun apply() {
        val state = RiderBracketsSettings.getInstance().state
        state.enabled = enabled?.isSelected ?: state.enabled
        state.visibleLineMargin = visibleMargin?.value as? Int ?: state.visibleLineMargin
        state.maxVisibleBrackets = maxBrackets?.value as? Int ?: state.maxVisibleBrackets
    }

    override fun reset() {
        val state = RiderBracketsSettings.getInstance().state
        enabled?.isSelected = state.enabled
        visibleMargin?.value = state.visibleLineMargin
        maxBrackets?.value = state.maxVisibleBrackets
    }

    override fun disposeUIResources() {
        panel = null
        enabled = null
        visibleMargin = null
        maxBrackets = null
    }
}
