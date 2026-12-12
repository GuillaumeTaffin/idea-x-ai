package dev.cloudgt.ideaxai.kit.web

import kotlinx.html.id
import kotlinx.html.stream.createHTML
import kotlinx.html.style
import kotlinx.html.unsafe

const val THEME_ELEMENT = "ideaxai-theme"

data class Theme(
    val dark: Boolean,
    val background: String,
    val foreground: String,
    val muted: String,
    val border: String,
    val accent: String,
    val panel: String,
    val hover: String,
    val primary: String,
    val primaryForeground: String,
    val font: String,
    val fontSize: String,
    val monoFont: String,
) {
    val variables: Map<String, String>
        get() =
            mapOf(
                "--ix-bg" to background,
                "--ix-fg" to foreground,
                "--ix-muted" to muted,
                "--ix-border" to border,
                "--ix-accent" to accent,
                "--ix-panel" to panel,
                "--ix-hover" to hover,
                "--ix-primary" to primary,
                "--ix-primary-fg" to primaryForeground,
                "--ix-font" to font,
                "--ix-font-size" to fontSize,
                "--ix-mono" to monoFont,
            )

    companion object {
        val Dark =
            Theme(
                dark = true,
                background = "#1e1f22",
                foreground = "#dfe1e5",
                muted = "#868a91",
                border = "#393b40",
                accent = "#548af7",
                panel = "#2b2d30",
                hover = "#393b40",
                primary = "#3574f0",
                primaryForeground = "#ffffff",
                font = "system-ui, sans-serif",
                fontSize = "13px",
                monoFont = "ui-monospace, monospace",
            )
    }
}

fun Theme.styleElement(): String =
    createHTML(prettyPrint = false).style {
        id = THEME_ELEMENT
        unsafe {
            +variables.entries.joinToString(
                separator = "",
                prefix = ":root{color-scheme:${if (dark) "dark" else "light"};",
                postfix = "}",
            ) { (name, value) -> "$name:${declarationValue(value)};" }
        }
    }

private fun declarationValue(value: String): String = value.filterNot { it in "<>{};\n\r" }
