package com.fc.plugin.commit.setting;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.util.xmlb.XmlSerializerUtil;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@State(
        name = "FcCommitValidatorSettings",
        storages = @Storage("FcCommitValidatorSettings.xml")
)
public class SettingsState implements PersistentStateComponent<SettingsState> {

    public static final String DEFAULT_PATTERN = "^\\[[A-Z]+-\\d+(?:,\\s*[A-Z]+-\\d+)*\\].+$";

    public static final String DEFAULT_ERROR_MESSAGE = "Commit message must follow format like \n\n[BSE-001] description";

    // 启用/禁用验证
    private boolean enabled = true;

    private int minLength = 5;
    private int maxLength = 300;

    // 自定义正则表达式
    private String customPattern = DEFAULT_PATTERN;

    private String errorMessage = DEFAULT_ERROR_MESSAGE;

    // 白名单
    private String allowedQuickMessages = "initial commit,merge,wip";

    public static SettingsState getInstance() {
        return ApplicationManager.getApplication().getService(SettingsState.class);
    }

    @Nullable
    @Override
    public SettingsState getState() {
        return this;
    }

    @Override
    public void loadState(@NotNull SettingsState state) {
        XmlSerializerUtil.copyBean(state, this);
    }

    // Getters and Setters
    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getMinLength() {
        return minLength;
    }

    public void setMinLength(int minLength) {
        this.minLength = minLength;
    }

    public int getMaxLength() {
        return maxLength;
    }

    public void setMaxLength(int maxLength) {
        this.maxLength = maxLength;
    }

    public String getCustomPattern() {
        return customPattern;
    }

    public void setCustomPattern(String customPattern) {
        this.customPattern = customPattern;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getAllowedQuickMessages() {
        return allowedQuickMessages;
    }

    public void setAllowedQuickMessages(String allowedQuickMessages) {
        this.allowedQuickMessages = allowedQuickMessages;
    }
}
