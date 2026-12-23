package dev.pluging.punctuation;

import com.intellij.openapi.options.Configurable;
import com.intellij.ui.components.JBLabel;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.Nullable;

import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Dimension;

public final class PunctuationConfigurable implements Configurable {
    private JCheckBox enabledCheckBox;
    private JTextArea rulesTextArea;
    private JPanel panel;

    @Override
    public @Nls(capitalization = Nls.Capitalization.Title) String getDisplayName() {
        return "Chinese Punctuation Converter";
    }

    @Override
    public @Nullable JComponent createComponent() {
        if (panel == null) {
            panel = new JPanel(new BorderLayout(0, 8));
            enabledCheckBox = new JCheckBox("Convert Chinese punctuation as I type or paste");
            rulesTextArea = new JTextArea(16, 40);
            rulesTextArea.setTabSize(2);
            rulesTextArea.setLineWrap(false);

            JPanel top = new JPanel(new BorderLayout(0, 8));
            top.add(enabledCheckBox, BorderLayout.NORTH);
            top.add(new JBLabel("One rule per line: Chinese symbol = replacement. Set the replacement to the same symbol to keep it unchanged."), BorderLayout.CENTER);
            panel.add(top, BorderLayout.NORTH);

            JScrollPane scrollPane = new JScrollPane(rulesTextArea);
            scrollPane.setPreferredSize(new Dimension(520, 300));
            panel.add(scrollPane, BorderLayout.CENTER);
        }
        reset();
        return panel;
    }

    @Override
    public boolean isModified() {
        if (panel == null) {
            return false;
        }
        PunctuationSettings settings = PunctuationSettings.getInstance();
        return enabledCheckBox.isSelected() != settings.isEnabled()
                || !rulesTextArea.getText().equals(settings.getRulesText());
    }

    @Override
    public void apply() {
        PunctuationSettings settings = PunctuationSettings.getInstance();
        settings.setEnabled(enabledCheckBox.isSelected());
        settings.setRulesText(rulesTextArea.getText());
    }

    @Override
    public void reset() {
        if (panel == null) {
            return;
        }
        PunctuationSettings settings = PunctuationSettings.getInstance();
        enabledCheckBox.setSelected(settings.isEnabled());
        rulesTextArea.setText(settings.getRulesText());
        rulesTextArea.setCaretPosition(0);
    }

    @Override
    public void disposeUIResources() {
        panel = null;
        enabledCheckBox = null;
        rulesTextArea = null;
    }
}
