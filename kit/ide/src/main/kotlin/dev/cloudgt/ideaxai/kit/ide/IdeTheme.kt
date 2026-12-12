package dev.cloudgt.ideaxai.kit.ide

import com.intellij.ide.ui.LafManagerListener
import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.editor.colors.EditorColorsListener
import com.intellij.openapi.editor.colors.EditorColorsManager
import com.intellij.ui.ColorUtil
import com.intellij.ui.JBColor
import com.intellij.ui.scale.JBUIScale
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.UIUtil
import dev.cloudgt.ideaxai.kit.web.Theme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.awt.Color
import java.util.Locale

private const val PANEL_TINT = 0.05
private const val HOVER_TINT = 0.1

fun ideTheme(parent: Disposable): StateFlow<Theme> {
    val theme = MutableStateFlow(currentTheme())
    val bus = ApplicationManager.getApplication().messageBus.connect(parent)
    bus.subscribe(LafManagerListener.TOPIC, LafManagerListener { theme.value = currentTheme() })
    bus.subscribe(EditorColorsManager.TOPIC, EditorColorsListener { theme.value = currentTheme() })
    return theme
}

fun currentTheme(): Theme {
    val scheme = EditorColorsManager.getInstance().globalScheme
    val background = scheme.defaultBackground
    val foreground = scheme.defaultForeground
    val font = UIUtil.getLabelFont()
    return Theme(
        dark = !JBColor.isBright(),
        background = css(background),
        foreground = css(foreground),
        muted = css(UIUtil.getContextHelpForeground()),
        border = css(JBColor.border()),
        accent = css(JBUI.CurrentTheme.Link.Foreground.ENABLED),
        panel = css(ColorUtil.mix(background, foreground, PANEL_TINT)),
        hover = css(ColorUtil.mix(background, foreground, HOVER_TINT)),
        primary = css(JBColor.namedColor("Button.default.startBackground", JBColor(0x3574F0, 0x3574F0))),
        primaryForeground = css(JBColor.namedColor("Button.default.foreground", JBColor(0xFFFFFF, 0xFFFFFF))),
        font = "\"${font.family}\", system-ui, sans-serif",
        fontSize = "%.1fpx".format(Locale.ROOT, font.size2D / JBUIScale.scale(1f)),
        monoFont = "\"${scheme.editorFontName}\", ui-monospace, monospace",
    )
}

private fun css(color: Color): String =
    if (color.alpha == 255) {
        "#%02x%02x%02x".format(color.red, color.green, color.blue)
    } else {
        "rgba(%d, %d, %d, %.3f)".format(Locale.ROOT, color.red, color.green, color.blue, color.alpha / 255.0)
    }
