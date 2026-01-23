package com.fc.plugin.commit.action;

import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;

import javax.swing.*;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.fc.plugin.commit.ui.CommitMessageDialog;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vcs.CommitMessageI;
import com.intellij.openapi.vcs.VcsDataKeys;
import com.intellij.openapi.vcs.ui.Refreshable;

public class GenerateCommitMessageAction extends AnAction {

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        if (project == null) {
            return;
        }

        // 打开自定义对话框
        CommitMessageDialog dialog = new CommitMessageDialog(project);

        if (!dialog.showAndGet()) {
            return;
        }
        // 用户点击了确定
        String commitMessage = dialog.getGeneratedMessage();

        // 尝试填充到IDEA的提交文本框中
        boolean filled = fillCommitMessageField(e, commitMessage);

        if (!filled) {
            // 如果无法直接填充，复制到剪贴板并提示用户
            copyToClipboard(commitMessage);

            JOptionPane.showMessageDialog(
                    null,
                    "Generated commit message has been copied to clipboard:\n\n" +
                            commitMessage +
                            "\n\nPlease paste it into the commit message field.",
                    "Fc Commit Message Generated",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }




    private boolean fillCommitMessageField(@Nullable AnActionEvent actionEvent, String commitMessage) {
        final CommitMessageI commitPanel = getCommitPanel(actionEvent);
        if (commitPanel == null) {
            return false;
        }
        commitPanel.setCommitMessage(commitMessage);
        return true;
    }

    @Nullable
    private static CommitMessageI getCommitPanel(@Nullable AnActionEvent e) {
        if (e == null) {
            return null;
        }
        Refreshable data = Refreshable.PANEL_KEY.getData(e.getDataContext());
        if (data instanceof CommitMessageI) {
            return (CommitMessageI) data;
        }
        return VcsDataKeys.COMMIT_MESSAGE_CONTROL.getData(e.getDataContext());
    }

    private void copyToClipboard(String text) {
        StringSelection selection = new StringSelection(text);
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(selection, selection);
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        e.getPresentation().setEnabled(e.getProject() != null);
    }
}
