# Always Expand Commit Tool Window

This fork expands the local changes tree when the Commit tool window opens and after WebStorm refreshes its file list. New folders containing changed files expand while the window is open.

Directory grouping is enabled by default for all projects, including newly opened Git worktrees. To use the IDE’s per-project grouping instead, clear **Settings → Advanced Settings → Version Control → Group changes by directory in the Commit tool window for all projects**. Existing projects keep their current grouping until you change it in the Commit window. Automatic expansion works with either setting.

## Build and install

With JDK 21, run `bash gradlew buildPlugin`. In WebStorm, open **Settings → Plugins → ⚙ → Install Plugin from Disk** and select the ZIP in `build/distributions/`. The fork uses the [original plugin’s](https://plugins.jetbrains.com/plugin/27505-always-expand-commit-tool-window) ID so it can replace version 1.0.
