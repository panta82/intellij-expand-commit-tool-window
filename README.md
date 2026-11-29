# Always Expand Commit Tool Window (Panta)

This fork expands the local changes tree when the Commit tool window opens and after WebStorm refreshes its file list. New folders containing changed files expand while the window is open.

Directory grouping is enabled by default for all projects, including newly opened Git worktrees. To use the IDE’s per-project grouping instead, clear **Settings → Advanced Settings → Version Control → Group changes by directory in the Commit tool window for all projects**. Existing projects keep their current grouping until you change it in the Commit window. Automatic expansion works with either setting.

## Install in WebStorm

1. If you installed version 1.0 or 1.1, uninstall **Always Expand Commit Tool Window** from **Settings → Plugins → Installed**. Those versions share the upstream ID.
2. Open **Settings → Plugins → ⚙ → Manage Plugin Repositories**. Add [the fork’s update feed](https://raw.githubusercontent.com/panta82/intellij-expand-commit-tool-window/main/updatePlugins.xml).
3. Search for **Always Expand Commit Tool Window (Panta)** in Plugins and install it from the new repository. WebStorm will check that feed for later releases.

## Build

With JDK 21, run `bash gradlew buildPlugin`. The ZIP is in `build/distributions/`.

Forked from [Ivo Wijnker’s original plugin](https://github.com/ivw/intellij-expand-commit-tool-window).
