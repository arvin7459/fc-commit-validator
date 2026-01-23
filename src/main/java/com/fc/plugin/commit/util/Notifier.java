package com.fc.plugin.commit.util;

import com.intellij.notification.Notification;
import com.intellij.notification.NotificationType;
import com.intellij.notification.Notifications;
import com.intellij.openapi.project.Project;

public class Notifier {

    private static final String GROUP_ID = "Fc Commit Validator";

    public static void showSuccess(Project project, String title, String message) {
        Notification notification = new Notification(
                GROUP_ID,
                title,
                message,
                NotificationType.INFORMATION
        );
        Notifications.Bus.notify(notification, project);
    }

    public static void showWarning(Project project, String title, String message) {
        Notification notification = new Notification(
                GROUP_ID,
                title,
                message,
                NotificationType.WARNING
        );
        Notifications.Bus.notify(notification, project);
    }

    public static void showError(Project project, String title, String message) {
        Notification notification = new Notification(
                GROUP_ID,
                title,
                message,
                NotificationType.ERROR
        );
        Notifications.Bus.notify(notification, project);
    }

}
