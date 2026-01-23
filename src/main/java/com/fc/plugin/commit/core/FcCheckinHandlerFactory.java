package com.fc.plugin.commit.core;

import org.jetbrains.annotations.NotNull;

import com.intellij.openapi.vcs.CheckinProjectPanel;
import com.intellij.openapi.vcs.changes.CommitContext;
import com.intellij.openapi.vcs.checkin.CheckinHandler;
import com.intellij.openapi.vcs.checkin.CheckinHandlerFactory;

public class FcCheckinHandlerFactory extends CheckinHandlerFactory {

    @NotNull
    @Override
    public CheckinHandler createHandler(@NotNull CheckinProjectPanel panel,
                                        @NotNull CommitContext commitContext) {
        return new FcCheckinHandler(panel.getProject(), panel);
    }

}
