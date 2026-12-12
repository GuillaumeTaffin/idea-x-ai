package dev.cloudgt.ideaxai.reference

import com.intellij.icons.AllIcons
import com.intellij.openapi.Disposable
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.wm.ToolWindowAnchor
import dev.cloudgt.ideaxai.kit.ide.browserPanel
import dev.cloudgt.ideaxai.kit.ide.ideTheme
import dev.cloudgt.ideaxai.kit.ide.registerAction
import dev.cloudgt.ideaxai.kit.ide.showToolWindow
import dev.cloudgt.ideaxai.kit.web.WebHost
import dev.cloudgt.ideaxai.reference.core.CounterEvent
import dev.cloudgt.ideaxai.reference.core.CounterStore
import dev.cloudgt.ideaxai.reference.web.COUNTER_PAGE
import dev.cloudgt.ideaxai.reference.web.counterPage

const val TOOL_WINDOW = "Idea X AI Reference"
const val INCREMENT_ACTION = "ideaxai.reference.increment"

private val log = Logger.getInstance("ideaxai.reference")

fun load(
    project: Project?,
    disposable: Disposable,
) {
    if (project == null) {
        log.warn("Not loaded: no project, run it from a project window")
        return
    }
    val store = CounterStore()
    val host = WebHost(listOf(counterPage(store, ideTheme(disposable))))
    Disposer.register(disposable) { host.close() }
    registerAction(INCREMENT_ACTION, "Idea X AI: Increment Reference Counter", disposable) { store.dispatch(CounterEvent.Incremented) }
    showToolWindow(project, TOOL_WINDOW, ToolWindowAnchor.RIGHT, AllIcons.Toolwindows.ToolWindowHierarchy, disposable) {
        browserPanel(host.url(COUNTER_PAGE), disposable)
    }
    log.info("Loaded in ${project.name}")
}
