package com.github.ivw.expandcommittoolwindow

import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.options.advanced.AdvancedSettings
import com.intellij.openapi.options.advanced.AdvancedSettingsChangeListener
import com.intellij.openapi.vcs.changes.ui.ChangesGroupingSupport.Companion.DIRECTORY_GROUPING
import com.intellij.openapi.vcs.changes.ui.ChangesTree
import com.intellij.openapi.vcs.changes.ui.ChangesViewContentManager.Companion.LOCAL_CHANGES
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowId
import com.intellij.openapi.wm.ToolWindowManager
import com.intellij.util.ui.UIUtil
import java.awt.AWTEvent
import java.awt.Toolkit
import java.awt.event.AWTEventListener
import java.awt.event.HierarchyEvent
import java.beans.PropertyChangeListener
import javax.swing.JTree
import javax.swing.SwingUtilities

@Service
internal class CommitTreeWatcher : Disposable {
  private val watched = mutableSetOf<ChangesTree>()
  private val pending = mutableSetOf<ChangesTree>()
  private var disposed = false

  private val modelChanged = PropertyChangeListener { event -> scheduleExpansion(event.source as ChangesTree) }
  private val visibilityChanged = AWTEventListener { event ->
    if (event is HierarchyEvent && event.changeFlags and HierarchyEvent.SHOWING_CHANGED.toLong() != 0L) {
      val tree = event.component as? ChangesTree ?: return@AWTEventListener
      if (tree.isShowing) SwingUtilities.invokeLater { watch(tree) } else unwatch(tree)
    }
  }

  init {
    Toolkit.getDefaultToolkit().addAWTEventListener(visibilityChanged, AWTEvent.HIERARCHY_EVENT_MASK)
    ApplicationManager.getApplication().messageBus.connect(this)
      .subscribe(AdvancedSettingsChangeListener.TOPIC, object : AdvancedSettingsChangeListener {
        override fun advancedSettingChanged(id: String, oldValue: Any, newValue: Any) {
          if (id == GROUP_BY_DIRECTORY && newValue == true) {
            SwingUtilities.invokeLater { watched.forEach(::scheduleExpansion) }
          }
        }
      })
  }

  fun windowShown(window: ToolWindow) {
    // Restored tool windows may already contain a visible tree when the listener starts.
    SwingUtilities.invokeLater {
      if (!disposed && !window.isDisposed && window.isVisible) {
        UIUtil.findComponentsOfType(window.component, ChangesTree::class.java)
          .filter { it.isShowing }.forEach(::watch)
      }
    }
  }

  private fun watch(tree: ChangesTree) {
    if (disposed || !tree.isShowing) return
    val project = tree.groupingSupport.project
    if (project.isDisposed) return
    val window = ToolWindowManager.getInstance(project).getToolWindow(ToolWindowId.COMMIT) ?: return
    val content = window.contentManagerIfCreated?.selectedContent ?: return
    if (content.tabName != LOCAL_CHANGES && content.tabName != "Staging Area") return
    if (!SwingUtilities.isDescendingFrom(tree, content.component)) return

    if (watched.add(tree)) tree.addPropertyChangeListener(JTree.TREE_MODEL_PROPERTY, modelChanged)
    scheduleExpansion(tree)
  }

  private fun scheduleExpansion(tree: ChangesTree) {
    if (!pending.add(tree)) return
    // WebStorm restores the previous expansion state after it replaces the model.
    SwingUtilities.invokeLater {
      pending.remove(tree)
      if (tree in watched && tree.isShowing) {
        val grouping = tree.groupingSupport
        if (AdvancedSettings.getBoolean(GROUP_BY_DIRECTORY) && grouping.isAvailable(DIRECTORY_GROUPING) && !grouping.isDirectory) {
          grouping[DIRECTORY_GROUPING] = true
        }
        tree.expandAll()
      }
    }
  }

  private fun unwatch(tree: ChangesTree) {
    if (watched.remove(tree)) tree.removePropertyChangeListener(JTree.TREE_MODEL_PROPERTY, modelChanged)
  }

  override fun dispose() {
    disposed = true
    Toolkit.getDefaultToolkit().removeAWTEventListener(visibilityChanged)
    watched.toList().forEach(::unwatch)
  }

  private companion object {
    const val GROUP_BY_DIRECTORY = "commit.tree.group.by.directory"
  }
}
