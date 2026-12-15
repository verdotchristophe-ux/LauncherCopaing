# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

A custom Minecraft launcher (Swing GUI) for the "LesCopaings" server: Forge 1.20.1-47.4.6, authenticated against an Azuriom site at `https://minecraft.latavernedescomplotistes.fr`. UI strings and code comments are in French. There are no tests.

## Two separate programs

1. **Launcher** (`src/main/java/fr/chris/LauncherCopain/`, Maven module, entry point `fr.chris.LauncherCopain.Frame`).
2. **Bootstrap** (`bootstrap/src/Main.java`, default package, **not in the Maven build**, an IntelliJ-only module compiled to `out/production/bootstrap`). It shows a splash screen, downloads the launcher jar listed in `https://minecraft.latavernedescomplotistes.fr/launcher/launcher.json` into `<gameDir>/launchers/`, then starts `launchers/LauncherCopaings.jar` in a separate JVM with main class `fr.chris.LauncherCopain.Frame`. Players run the bootstrap; you ship launcher updates by publishing a new jar on the server. If you rename the main class or the jar, update the bootstrap too. Note that the IntelliJ artifact is named `LauncherCopain.jar` while the bootstrap expects `LauncherCopaings.jar`. If the update fails, the bootstrap falls back to the jar that is already installed, and shows the CrashReporter error only when no jar exists yet.

`server/` holds the files to upload to the website. `launcher/launcher.json` uses the FlowUpdater `extfiles` format (`path`, `downloadURL`, `sha1`, `size`, `update`). The `sha1` and `size` change with every build: regenerate them with `server/generer-launcher-json.sh <jar>` before each upload.

## Building

- The jar is built with an **IntelliJ artifact** (`.idea/artifacts/LauncherCopain_jar.xml`, Build > Build Artifacts). It produces a fat jar by extracting every dependency jar, and writes it to `~/Downloads/launcher`. The copy checked in under `out/artifacts/` is a build output.
- `pom.xml` (Java 16, deps: openlauncherlib, flowupdater, azauth, openauth, JavaFX 19, java-discord-rpc) is used only to resolve dependencies. It has no shade/assembly plugin, so `mvn package` will not produce a runnable jar.
- Two dependencies are not on Maven Central:
  - **java-discord-rpc** comes from JitPack (`com.github.MinnDevelopment:java-discord-rpc:v2.0.1`), because jcenter is dead.
  - **Swinger** (`fr.theshark34.swinger:swinger:1.0.0-BETA`) is published nowhere. Its jar was rebuilt from the classes bundled in the old `LauncherCopain.jar` (Java 6 bytecode, no sources) and is served by the in-project Maven repository `libs/`.
- If you change a dependency's coordinates, also update its `$MAVEN_REPOSITORY$` path in the IntelliJ artifact XML, or the fat jar will silently miss it.
- The artifact bundles the `-win` JavaFX classifiers. The shipped jar targets Windows.
- Maven is not installed on this machine (Java 25 is), so a command-line build needs Maven installed first.

## Launcher flow

- `Frame.main` creates the game folders, opens the 720x405 undecorated window, starts Discord Rich Presence, then tries auto-login with saved credentials.
- `Panel` holds three Swinger textured buttons: **connexion** (asks for email and password through `JOptionPane`, calls `Launcher.auth`), **jouer** (requires `authInfos`, then `Launcher.update()` followed by `Launcher.launch()`), and **paramètre** (the openlauncherlib `RamSelector`).
- `Launcher.update()` uses FlowUpdater to install vanilla 1.20.1 and Forge 47.4.6, plus the mod list served at `.../mods/mods.php`. `ModFileDeleter` removes mods that are not on that list.
- `Launcher.launch()` starts the game through openlauncherlib `NoFramework` (`GameFolder.FLOW_UPDATER`) with the RAM selector's JVM args, then calls `System.exit(0)`.
- All state is static (`Launcher.authInfos`, `Frame.instance`). `Panel`'s field initializers load images through `Frame.getImage()`, which depends on `Frame.getInstance()`. As a result, `Frame`'s constructor has to set `instance = this` before it creates the `Panel`.
- Images load from the classpath root (`src/main/resources`). One of them is named `paramètre.png`, with a non-ASCII character.

## Runtime files

The game directory comes from `GameInfos("LauncherCopain", ...)`: `%APPDATA%\.LauncherCopain` on Windows, `~/.LauncherCopain` on Linux. It holds `ram.txt`, `user.stock` (Saver), `crashes/`, `launchers/` and the game install. `CredentialsManager` writes `credentials.json` (username and password **in plaintext**, through Gson) to the same folder. The `credentials.json` and `forge-installer-patched.jar.log` at the repo root are stray runtime files, not configuration.
