package com.fc.plugin.commit.ui;

import java.awt.*;

import javax.swing.*;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.fc.plugin.commit.model.CommitTypeComboItem;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ComboBox;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.ui.CollectionComboBoxModel;
import com.intellij.ui.components.JBTextField;
import com.intellij.util.ui.JBUI;

public class CommitMessageDialog extends DialogWrapper {

    private JBTextField jiraIssueField;
    private JComboBox<CommitTypeComboItem> typeComboBox;
    private JBTextField scopeField;
    private JTextArea descriptionArea;

    // 常规提交类型
    private static final CollectionComboBoxModel<CommitTypeComboItem> COMMIT_TYPES = new CollectionComboBoxModel<>();

    static {
        COMMIT_TYPES.add(new CommitTypeComboItem("", ""));
        COMMIT_TYPES.add(new CommitTypeComboItem("feat", "new feature"));
        COMMIT_TYPES.add(new CommitTypeComboItem("fix", "bug fix"));
        COMMIT_TYPES.add(new CommitTypeComboItem("refactor", "refactoring code"));
        COMMIT_TYPES.add(new CommitTypeComboItem("test", "adding missing tests, refactoring tests, no production code change"));
        COMMIT_TYPES.add(new CommitTypeComboItem("docs", "Documentation only changes"));
        COMMIT_TYPES.add(new CommitTypeComboItem("style", "Changes that do not affect the meaning of the code (white-space, formatting, etc)"));
        COMMIT_TYPES.add(new CommitTypeComboItem("chore", "update maven version or update script etc., no production code change"));
    }

    public CommitMessageDialog(@NotNull Project project) {
        super(project, true);
        setTitle("Fc Generate Commit Message");
        setSize(500, 400);
        init();
    }

    @Nullable
    @Override
    protected JComponent createCenterPanel() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = JBUI.insets(5);

        //  jira issue 标签
        JLabel issueLabel = new JLabel("Jira Issue *:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        mainPanel.add(issueLabel, gbc);
        //  jira issue 输入框
        jiraIssueField = new JBTextField();
        jiraIssueField.getEmptyText().setText("e.g. BSE-001");
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        mainPanel.add(jiraIssueField, gbc);

        // Type 标签
        JLabel typeLabel = new JLabel("Type:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(typeLabel, gbc);
        // Type 下拉框
        typeComboBox = new ComboBox<>();
        typeComboBox.setModel(COMMIT_TYPES);
        typeComboBox.setSelectedItem("");
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        mainPanel.add(typeComboBox, gbc);

        // Scope 标签
        JLabel scopeLabel = new JLabel("Scope:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        mainPanel.add(scopeLabel, gbc);
        // Scope 输入框
        scopeField = new JBTextField();
        scopeField.getEmptyText().setText("e.g. auth, api, ui");
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 1.0;
        mainPanel.add(scopeField, gbc);

        // Description 标签
        JLabel descLabel = new JLabel("Description *:");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(descLabel, gbc);
        // Description 文本框
        descriptionArea = new JTextArea(3, 30);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createEtchedBorder());
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        mainPanel.add(descriptionArea, gbc);

        // Preview 标签
        JLabel previewLabel = new JLabel("Preview:");
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0;
        mainPanel.add(previewLabel, gbc);
        // Preview 区域
        JTextArea previewArea = new JTextArea(3, 30);
        previewArea.setEditable(false);
        previewArea.setLineWrap(true);
        previewArea.setWrapStyleWord(true);
        previewArea.setBorder(BorderFactory.createEtchedBorder());
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        mainPanel.add(previewArea, gbc);

        // 添加监听器实时更新预览
        Runnable updatePreview = () -> {
            String preview = generatePreview();
            previewArea.setText(preview);
        };

        jiraIssueField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { updatePreview.run(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { updatePreview.run(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { updatePreview.run(); }
        });

        typeComboBox.addActionListener(e -> updatePreview.run());

        scopeField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { updatePreview.run(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { updatePreview.run(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { updatePreview.run(); }
        });

        descriptionArea.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { updatePreview.run(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { updatePreview.run(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { updatePreview.run(); }
        });

        // 初始化预览
        updatePreview.run();

        return mainPanel;
    }

    private String generatePreview() {
        StringBuilder builder = new StringBuilder();

        // Issue
        String issue = jiraIssueField.getText().trim();
        if (!issue.isEmpty()) {
            builder.append("[").append(issue).append("]").append(" ");
        }

        boolean hasType = false;
        // Type
        CommitTypeComboItem type = (CommitTypeComboItem) typeComboBox.getSelectedItem();
        if (type != null && !type.getKey().isEmpty()) {
            builder.append(type.getKey());
            hasType = true;
        }

        // Scope
        String scope = scopeField.getText();
        if (scope != null && !scope.isEmpty()) {
            builder.append("(").append(scope).append(")");
        }
        if (hasType) {
            builder.append(": ");
        }

        // Description
        String description = descriptionArea.getText().trim();
        if (!description.isEmpty()) {
            builder.append(description);
        }

        return builder.toString();
    }

    public String getGeneratedMessage() {
        return generatePreview();
    }

    @Override
    protected void doOKAction() {
        // 验证必填字段
        String description = descriptionArea.getText().trim();
        if (description.isEmpty()) {
            setErrorText("Description is required");
            return;
        }

        super.doOKAction();
    }

    @Nullable
    @Override
    protected ValidationInfo doValidate() {
        // 验证jira issue是否为空
        String issue = jiraIssueField.getText().trim();
        if (issue.isEmpty()) {
            return new ValidationInfo("Jira Issue is required", jiraIssueField);
        }

        // 验证描述是否为空
        String description = descriptionArea.getText().trim();
        if (description.isEmpty()) {
            return new ValidationInfo("Description is required", descriptionArea);
        }

        return null;
    }

    @Override
    protected Action @NotNull [] createActions() {
        return new Action[]{getOKAction(), getCancelAction()};
    }
}
