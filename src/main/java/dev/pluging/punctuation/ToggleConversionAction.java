package dev.pluging.punctuation;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.DumbAware;

public final class ToggleConversionAction extends AnAction implements DumbAware {
    @Override
    public void actionPerformed(AnActionEvent event) {
        PunctuationSettings settings = PunctuationSettings.getInstance();
        settings.setEnabled(!settings.isEnabled());
    }

    @Override
    public void update(AnActionEvent event) {
        boolean enabled = PunctuationSettings.getInstance().isEnabled();
        event.getPresentation().setText(enabled
                ? "Disable Chinese Punctuation Conversion"
                : "Enable Chinese Punctuation Conversion");
    }

    @Override
    public ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.BGT;
    }
}
