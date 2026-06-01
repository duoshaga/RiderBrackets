package com.riderbrackets

import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.EditorFactory
import com.intellij.openapi.editor.event.EditorFactoryEvent
import com.intellij.openapi.editor.event.EditorFactoryListener
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.StartupActivity
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.util.Key

class RiderBracketsStartupActivity : StartupActivity.DumbAware {
    override fun runActivity(project: Project) {
        val editorFactory = EditorFactory.getInstance()
        val listener = object : EditorFactoryListener {
            override fun editorCreated(event: EditorFactoryEvent) {
                event.editor.installIfNeeded(project)
            }

            override fun editorReleased(event: EditorFactoryEvent) {
                event.editor.getUserData(CONTROLLER_KEY)?.let(Disposer::dispose)
                event.editor.putUserData(CONTROLLER_KEY, null)
            }
        }

        editorFactory.addEditorFactoryListener(listener, project)
        editorFactory.allEditors.forEach { it.installIfNeeded(project) }
    }

    private fun Editor.installIfNeeded(project: Project) {
        if (this.project != project || getUserData(CONTROLLER_KEY) != null) {
            return
        }

        val controller = BracketEditorController(project, this)
        putUserData(CONTROLLER_KEY, controller)
        Disposer.register(project, controller)
        controller.scheduleUpdate()
    }

    private companion object {
        val CONTROLLER_KEY = Key.create<BracketEditorController>("rider.brackets.editor.controller")
    }
}
