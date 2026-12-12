# datastar

A copy of the [Datastar Kotlin SDK](https://github.com/starfederation/datastar-kotlin), plus what this build needs around it.

| Part | Source | Where |
| --- | --- | --- |
| SDK, shared types and blocking flavor | `datastar-kotlin` at `ba3c6aa3093d33e5ffcd8c52bb485256ca5b7462` (1.0.0-RC5), unmodified | `src/main/kotlin/dev/datastar/kotlin/sdk` |
| Client bundle | `datastar` at `v1.0.5`, `bundles/datastar.js`, unmodified | `src/main/resources/dev/cloudgt/ideaxai/datastar/datastar.js` |
| JDK `HttpServer` adapter and bundle accessor | written here | `src/main/kotlin/dev/cloudgt/ideaxai/datastar` |

The copied parts are MIT licensed by Star Federation, see [LICENSE.md](LICENSE.md). The upstream tests are not copied.
