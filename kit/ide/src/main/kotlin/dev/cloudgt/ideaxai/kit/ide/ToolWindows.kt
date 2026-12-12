package dev.cloudgt.ideaxai.kit.ide

import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.wm.RegisterToolWindowTask
import com.intellij.openapi.wm.ToolWindowAnchor
import com.intellij.openapi.wm.ToolWindowManager
import javax.swing.Icon
import javax.swing.JComponent

fun showToolWindow(
    project: Project,
    id: String,
    anchor: ToolWindowAnchor,
    icon: Icon,
    parent: Disposable,
    content: () -> JComponent,
) {
    val application = ApplicationManager.getApplication()
    application.invokeAndWait {
        val manager = ToolWindowManager.getInstance(project)
        manager.getToolWindow(id)?.remove()
        manager
            .registerToolWindow(
                RegisterToolWindowTask(
                    id = id,
                    anchor = anchor,
                    component = content(),
                    canCloseContent = false,
                    icon = icon,
                ),
            ).show()
    }
    Disposer.register(parent) {
        application.invokeAndWait {
            if (!project.isDisposed) ToolWindowManager.getInstance(project).getToolWindow(id)?.remove()
        }
    }
}
