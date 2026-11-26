package com.github.ivw.expandcommittoolwindow

import com.intellij.openapi.components.service
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowId
import com.intellij.openapi.wm.ex.ToolWindowManagerListener

class ExpandCommitToolWindowListener : ToolWindowManagerListener {
  override fun toolWindowShown(toolWindow: ToolWindow) {
    if (toolWindow.id == ToolWindowId.COMMIT) {
      service<CommitTreeWatcher>().windowShown(toolWindow)
    }
  }
}
