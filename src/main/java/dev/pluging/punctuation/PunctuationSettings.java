package dev.pluging.punctuation;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;

@Service(Service.Level.APP)
@State(name = "ChinesePunctuationConverter", storages = @Storage("ChinesePunctuationConverter.xml"))
public final class PunctuationSettings implements PersistentStateComponent<PunctuationSettings.State> {
    public static final String DEFAULT_RULES = String.join("\n",
            "，=,", "。=.", "！=!", "？=?", "；=;", "：=:", "、=,",
            "（=(", "）=)", "【=[", "】=]", "「=\"", "」=\"", "『='", "』='",
            "《=<", "》=>", "‘='", "’='", "“=\"", "”=\"",
            "￥=$", "＆=&", "％=%", "＃=#", "＠=@", "＊=*", "＋=+", "－=-",
            "＝==", "＿=_", "／=/", "＼=\\", "｜=|", "～=~", "｀=`", "＜=<", "＞=>",
            "＇='", "＂=\"");

    public static final class State {
        public boolean enabled = true;
        public String rules = DEFAULT_RULES;
    }

    private State state = new State();

    public static PunctuationSettings getInstance() {
        return ApplicationManager.getApplication().getService(PunctuationSettings.class);
    }

    @Override
    public @NotNull State getState() {
        return state;
    }

    @Override
    public void loadState(@NotNull State state) {
        this.state = state;
    }

    public boolean isEnabled() {
        return state.enabled;
    }

    public void setEnabled(boolean enabled) {
        state.enabled = enabled;
    }

    public String getRulesText() {
        return state.rules == null ? DEFAULT_RULES : state.rules;
    }

    public void setRulesText(String rules) {
        state.rules = rules == null ? "" : rules;
    }

    public Map<Character, Character> getReplacements() {
        Map<Character, Character> replacements = new LinkedHashMap<>();
        for (String line : getRulesText().split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }

            int separator = trimmed.indexOf('=');
            if (separator < 1) {
                continue;
            }

            String source = trimmed.substring(0, separator).trim();
            String target = trimmed.substring(separator + 1).trim();
            // A doubled delimiter represents '=' as the target: ＝== means ＝ -> =.
            if (target.equals("==")) {
                target = "=";
            }
            if (source.length() == 1 && target.length() == 1) {
                replacements.put(source.charAt(0), target.charAt(0));
            }
        }
        return replacements;
    }
}
