package dev.cloudgt.ideaxai.kit.ide

import com.intellij.openapi.Disposable
import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAwareAction
import com.intellij.openapi.util.Disposer

fun registerAction(
    id: String,
    text: String,
    parent: Disposable,
    perform: (AnActionEvent) -> Unit,
) {
    val manager = ActionManager.getInstance()
    if (manager.getAction(id) != null) manager.unregisterAction(id)
    manager.registerAction(
        id,
        object : DumbAwareAction(text) {
            override fun actionPerformed(event: AnActionEvent) = perform(event)
        },
    )
    Disposer.register(parent) { manager.unregisterAction(id) }
}
