package com.fc.plugin.commit.ui;

import java.awt.*;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import javax.swing.*;

import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.Nullable;

import com.fc.plugin.commit.setting.SettingsState;
import com.intellij.openapi.options.Configurable;
import com.intellij.openapi.options.ConfigurationException;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.JBTabbedPane;
import com.intellij.util.ui.JBUI;

public class SettingsPanel implements Configurable {

    private JPanel mainPanel;

    private JCheckBox enabledCheckBox;
    private JTextField minLengthField;
    private JTextField maxLengthField;

    private JTextField customPatternField;
    private JLabel validationStatusLabel;
    private JTextArea errorMessageArea;
    private JTextField allowedMessagesField;

    private final SettingsState settings;

    public SettingsPanel() {
        this.settings = SettingsState.getInstance();
        initUI();
    }

    private void initUI() {
        mainPanel = new JPanel(new BorderLayout());

        JTabbedPane tabbedPane = new JBTabbedPane();
        tabbedPane.addTab("General", createGeneralPanel());
        tabbedPane.addTab("Validation Rules", createValidationPanel());

        mainPanel.add(tabbedPane, BorderLayout.NORTH);

        // 添加事件监听器
        setupEventListeners();
    }

    private JPanel createGeneralPanel() {
        JPanel panel = new JPanel(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = JBUI.insets(5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        int row = 0;

        // 验证的开关
        enabledCheckBox = new JCheckBox("Enable Fc Commit Validator");
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 3;
        panel.add(enabledCheckBox, gbc);

        // 添加间隔
        gbc.gridy = row++;
        panel.add(Box.createVerticalStrut(20), gbc);

        // 最小长度限制
        JLabel minLengthLabel = new JLabel("Minimum length:");
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 1;
        panel.add(minLengthLabel, gbc);
        minLengthField = new JTextField(10);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        panel.add(minLengthField, gbc);

        // 最大长度限制
        JLabel maxLengthLabel = new JLabel("Maximum length:");
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 1;
        panel.add(maxLengthLabel, gbc);
        maxLengthField = new JTextField(10);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        panel.add(maxLengthField, gbc);

        // 填充剩余空间
        gbc.gridy = row;
        gbc.gridwidth = 3;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        panel.add(Box.createVerticalGlue(), gbc);

        return panel;
    }

    private JPanel createValidationPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = JBUI.insets(5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.weightx = 1.0;

        int row = 0;

        // 自定义模式
        JLabel customPatternLabel = new JLabel("Custom pattern (regex):");
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 1;
        panel.add(customPatternLabel, gbc);
        customPatternField = new JTextField(35);
        customPatternField.setText(settings.getCustomPattern());
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        panel.add(customPatternField, gbc);

        // 验证状态标签
        validationStatusLabel = new JLabel(" ");
        validationStatusLabel.setForeground(JBColor.RED);
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 3;
        panel.add(validationStatusLabel, gbc);

        // 错误消息
        JLabel errorMessageLabel = new JLabel("Error message:");
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 1;
        panel.add(errorMessageLabel, gbc);
        errorMessageArea = new JTextArea(3, 35);
        errorMessageArea.setText(settings.getErrorMessage());
        errorMessageArea.setLineWrap(true);
        JScrollPane scrollPane = new JBScrollPane(errorMessageArea);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        panel.add(scrollPane, gbc);

        // 白名单
        JLabel allowedLabel = new JLabel("White list (comma separated):");
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(allowedLabel, gbc);
        allowedMessagesField = new JTextField(35);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        panel.add(allowedMessagesField, gbc);

        // 填充剩余空间
        gbc.gridy = row;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        panel.add(Box.createVerticalGlue(), gbc);

        return panel;
    }

    private void setupEventListeners() {

        // 验证正则表达式
        customPatternField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                validatePattern();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                validatePattern();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                validatePattern();
            }

            private void validatePattern() {
                String pattern = customPatternField.getText();
                if (pattern.isEmpty()) {
                    validationStatusLabel.setText(" ");
                    return;
                }

                try {
                    Pattern.compile(pattern);
                    validationStatusLabel.setText("✓ Pattern is valid");
                    validationStatusLabel.setForeground(JBColor.GREEN);
                } catch (PatternSyntaxException ex) {
                    validationStatusLabel.setText("✗ Invalid pattern: " + ex.getDescription());
                    validationStatusLabel.setForeground(JBColor.RED);
                }
            }
        });
    }

    @Nls(capitalization = Nls.Capitalization.Title)
    @Override
    public String getDisplayName() {
        return "Fc Commit Validator";
    }

    @Nullable
    @Override
    public JComponent createComponent() {
        reset();
        return mainPanel;
    }

    @Override
    public boolean isModified() {
        return !(
                enabledCheckBox.isSelected() == settings.isEnabled() &&
                        minLengthField.getText().equals(String.valueOf(settings.getMinLength())) &&
                        maxLengthField.getText().equals(String.valueOf(settings.getMaxLength())) &&
                        customPatternField.getText().equals(settings.getCustomPattern()) &&
                        errorMessageArea.getText().equals(settings.getErrorMessage()) &&
                        allowedMessagesField.getText().equals(settings.getAllowedQuickMessages())
        );
    }

    @Override
    public void apply() throws ConfigurationException {
        settings.setEnabled(enabledCheckBox.isSelected());

        try {
            settings.setMinLength(Integer.parseInt(minLengthField.getText()));
            settings.setMaxLength(Integer.parseInt(maxLengthField.getText()));
        } catch (NumberFormatException e) {
            throw new ConfigurationException("Please enter valid numbers for length fields");
        }

        settings.setCustomPattern(customPatternField.getText());
        settings.setErrorMessage(errorMessageArea.getText());
        settings.setAllowedQuickMessages(allowedMessagesField.getText());

        // 验证自定义模式
        if (!customPatternField.getText().isEmpty()) {
            try {
                Pattern.compile(customPatternField.getText());
            } catch (PatternSyntaxException e) {
                throw new ConfigurationException("Invalid custom pattern: " + e.getDescription());
            }
        }
    }

    @Override
    public void reset() {
        enabledCheckBox.setSelected(settings.isEnabled());

        minLengthField.setText(String.valueOf(settings.getMinLength()));
        maxLengthField.setText(String.valueOf(settings.getMaxLength()));

        customPatternField.setText(settings.getCustomPattern());
        validationStatusLabel.setText(" ");
        errorMessageArea.setText(settings.getErrorMessage());

        allowedMessagesField.setText(settings.getAllowedQuickMessages());
    }
}
