# idea-x-ai

AI tooling for IntelliJ IDEA, as a set of small plugins that share one shape. For now they run as [LivePlugin](https://github.com/dkandalov/live-plugin) live plugins: the build compiles each one to jars and LivePlugin loads them through a generated `plugin.kts`.

## Layout

| Path | What it is | Sees IntelliJ |
| --- | --- | --- |
| `datastar` | A copy of the Datastar Kotlin SDK and client bundle, with a JDK `HttpServer` adapter | no |
| `kit/web` | Loopback web host, page model and theme contract | no |
| `kit/ide` | JCEF panel, IDE theme, tool window and action helpers | yes |
| `plugins/<name>/core` | State, events and reducer of a plugin | no |
| `plugins/<name>/web` | Its pages, rendered in Kotlin with [HtmlFlow](https://github.com/xmlet/HtmlFlow) and its Datastar DSL | no |
| `plugins/<name>` | Its IDE layer and the `load` function LivePlugin calls | yes |
| `build-logic` | Convention plugins: `ideaxai.kotlin`, `ideaxai.ide`, `ideaxai.live-plugin` | |

`plugins/reference` is the smallest plugin that uses every part: an action, a tool window, a page, live updates and the IDE theme. Copy it to start a new one.

## How a page works

State lives in Kotlin. A page is a function from state to HTML. The browser opens one event stream, and each state or theme change sends the new HTML, which [Datastar](https://data-star.dev) morphs into the page. A button posts to a named action, which changes the state.

HtmlFlow escapes text but writes attribute values as given. Pass any attribute value that is not a constant through `attributeValue`.

Each plugin serves its pages from an HTTP server inside the IDE process. It listens on `127.0.0.1` only, on a random port, and every address starts with a secret generated at launch. Requests with another `Host`, another `Origin` or a cross-site `Sec-Fetch-Site` are refused.

## Build

It needs a JDK to run Gradle. Gradle fetches the JDK 21 toolchain if none is installed.

```sh
./gradlew build
```

This compiles, tests and writes each plugin to `build/live-plugins/<id>/`. The first run downloads IntelliJ IDEA to compile against. To use an installed IDE instead, set `ideHome` on the command line or in `~/.gradle/gradle.properties`:

```sh
./gradlew build -PideHome="$HOME/Applications/IntelliJ IDEA.app/Contents"
```

## Run in the IDE

Install LivePlugin and the Web Browser (JCEF) plugin in IntelliJ IDEA 2026.3, then:

```sh
./gradlew installLivePlugin
```

This links each built folder into the IDE's `live-plugins` directory (`-PlivePluginsDir=<path>` overrides it). In the LivePlugin tool window, run `ideaxai-reference` from a project window. After a change, build again and run it again.

## Try a page without the IDE

```sh
./gradlew :plugins:reference:web:preview
```

It prints an address to open in a browser.

## License

Apache 2.0, see [LICENSE](LICENSE). The `datastar` module contains MIT licensed code, see [datastar/README.md](datastar/README.md).
