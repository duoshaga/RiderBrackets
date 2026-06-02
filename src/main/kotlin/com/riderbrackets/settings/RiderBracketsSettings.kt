package com.riderbrackets.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage

@Service(Service.Level.APP)
@State(name = "RiderBracketsSettings", storages = [Storage("riderBrackets.xml")])
class RiderBracketsSettings : PersistentStateComponent<RiderBracketsSettings.State> {
    private var state = State()

    override fun getState(): State = state

    override fun loadState(state: State) {
        if (!state.braceGuidesEnabled) {
            state.braceGuideMode = BraceGuideMode.NONE
        }
        this.state = state
    }

    data class State(
        var enabled: Boolean = true,
        var braceGuidesEnabled: Boolean = true,
        var braceGuideMode: BraceGuideMode = BraceGuideMode.ALL,
        var caretScopeIncludesOpeningBrace: Boolean = true,
        var visibleLineMargin: Int = 120,
        var maxVisibleBrackets: Int = 8_000,
        var palette: MutableList<String> = mutableListOf(
            "#E06C75",
            "#98C379",
            "#61AFEF",
            "#D19A66",
            "#C678DD",
            "#56B6C2",
        ),
    )

    companion object {
        fun getInstance(): RiderBracketsSettings =
            ApplicationManager.getApplication().getService(RiderBracketsSettings::class.java)
    }
}

enum class BraceGuideMode(private val label: String) {
    NONE("No brace guides"),
    ACTIVE_SCOPE("Caret scope only"),
    ALL("All brace guides");

    override fun toString(): String = label
}
