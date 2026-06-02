# Rider Brackets

Rider Brackets is a JetBrains Rider plugin that colors nested brackets with a repeating palette.

Target IDE: JetBrains Rider 2026.1.2 and newer 2026.1 builds.

The implementation is intentionally language-neutral so it works across mainstream languages:

- C-family: C#, C, C++, Java, Kotlin, Scala, Swift, Go, Rust, JavaScript, TypeScript
- Web and markup: HTML, XML, JSX, TSX, Vue, Svelte
- Scripting and data: Python, Ruby, PHP, Bash, PowerShell, Lua, SQL, JSON, YAML, TOML

## Performance model

The plugin does not rescan the whole document on every repaint. It:

- highlights only the visible editor range plus a small line margin;
- stores scanner state and bracket depth by fixed-size line chunks;
- invalidates only chunks after an edit location;
- hard-caps synchronous pre-scan work for very large files and falls back to a safe approximate depth when there is not enough cached context yet.
- can draw multi-line brace guides for none, only the caret scope, or all visible brace scopes.

This keeps typing and scrolling responsive in large generated files while still converging to stable colors as nearby chunks are scanned.

## Build

Requirements:

- JetBrains Rider 2026.1.1+ installed locally, or another Java 21+ runtime available to Gradle
- Gradle Wrapper 9.1.0, included in this project

The project uses Gradle toolchains and the Foojay resolver to provision JDK 21 automatically when the local machine does not already have it.

```powershell
.\gradlew.bat buildPlugin
```

The plugin zip will be produced under `build/distributions`.
