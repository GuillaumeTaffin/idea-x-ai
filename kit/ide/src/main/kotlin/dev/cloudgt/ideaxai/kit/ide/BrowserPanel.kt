package dev.cloudgt.ideaxai.kit.ide

import com.intellij.openapi.Disposable
import com.intellij.openapi.util.Disposer
import com.intellij.ui.components.JBLabel
import com.intellij.ui.jcef.JBCefApp
import com.intellij.ui.jcef.JBCefBrowser
import javax.swing.JComponent
import javax.swing.SwingConstants

fun browserPanel(
    url: String,
    parent: Disposable,
): JComponent {
    if (!JBCefApp.isSupported()) return JBLabel("This IDE has no JCEF, so it cannot show this page.", SwingConstants.CENTER)
    val browser = JBCefBrowser.createBuilder().setUrl(url).build()
    Disposer.register(parent, browser)
    return browser.component
}
