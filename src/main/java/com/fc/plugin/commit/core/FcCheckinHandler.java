package com.fc.plugin.commit.core;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.fc.plugin.commit.model.ValidationResult;
import com.fc.plugin.commit.util.Notifier;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vcs.CheckinProjectPanel;
import com.intellij.openapi.vcs.checkin.CheckinHandler;

public class FcCheckinHandler extends CheckinHandler {

    private final Project project;
    private final CheckinProjectPanel panel;
    private final CommitMessageValidator validator;

    public FcCheckinHandler(@NotNull Project project, @NotNull CheckinProjectPanel panel) {
        this.project = project;
        this.panel = panel;
        this.validator = new CommitMessageValidator(project);
    }

    @Nullable
    @Override
    public ReturnResult beforeCheckin() {
        // 获取提交消息
        String commitMessage = panel.getCommitMessage();
        if (commitMessage == null) {
           return ReturnResult.CANCEL;
        }

        ValidationResult result = validator.validate(commitMessage);

        if (!result.isValid()) {
            // 弹出右下角通知
            Notifier.showError(project, "Invalid Commit Message", result.getErrorMessage());

//            // 显示错误对话框
//            boolean shouldEdit = MessageDialogBuilder.okCancel(
//                            "Invalid Commit Message",
//                            result.getErrorMessage() + "\n\nDo you want to edit the message?")
//                    .yesText("Edit")
//                    .noText("Cancel")
//                    .ask(project);

            return ReturnResult.CANCEL;
        }

        return ReturnResult.COMMIT;
    }

}
