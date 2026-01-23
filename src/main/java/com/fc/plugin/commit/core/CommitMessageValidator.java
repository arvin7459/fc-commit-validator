package com.fc.plugin.commit.core;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.fc.plugin.commit.model.ValidationResult;
import com.fc.plugin.commit.setting.SettingsState;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;

public class CommitMessageValidator {

    private static final Logger LOG = Logger.getInstance(CommitMessageValidator.class);

    private final Project project;
    private final SettingsState settings;

    public CommitMessageValidator(Project project) {
        this.project = project;
        this.settings = SettingsState.getInstance();
    }

    public ValidationResult validate(String commitMessage) {
        if (!settings.isEnabled()) {
            return ValidationResult.valid();
        }

        // 检查空消息
        if (commitMessage == null || commitMessage.trim().isEmpty()) {
            return ValidationResult.invalid("Commit message cannot be empty");
        }

        String trimmedMessage = commitMessage.trim();

        // 检查白名单中的快速消息
        if (isAllowedQuickMessage(trimmedMessage)) {
            return ValidationResult.valid();
        }

        // 检查长度
        if (trimmedMessage.length() < settings.getMinLength()) {
            return ValidationResult.invalid(
                    String.format("Commit message is too short (minimum %d characters)",
                            settings.getMinLength())
            );
        }

        if (trimmedMessage.length() > settings.getMaxLength()) {
            return ValidationResult.invalid(
                    String.format("Commit message is too long (maximum %d characters)",
                            settings.getMaxLength())
            );
        }

        // 检查自定义正则表达式
        if (settings.getCustomPattern() != null && !settings.getCustomPattern().isEmpty()) {
            try {
                Pattern pattern = Pattern.compile(settings.getCustomPattern());
                Matcher matcher = pattern.matcher(trimmedMessage);
                if (!matcher.matches()) {
                    return ValidationResult.invalid(settings.getErrorMessage());
                }
            } catch (Exception e) {
                LOG.warn("Invalid custom pattern: " + settings.getCustomPattern(), e);
            }
        }

        return ValidationResult.valid();
    }

    private boolean isAllowedQuickMessage(String message) {
        String[] allowedMessages = settings.getAllowedQuickMessages().split(",");
        Set<String> allowedSet = new HashSet<>(Arrays.asList(allowedMessages));
        return allowedSet.contains(message.toLowerCase());
    }

}
