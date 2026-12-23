package dev.pluging.punctuation;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.command.CommandProcessor;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.EditorFactory;
import com.intellij.openapi.editor.event.DocumentEvent;
import com.intellij.openapi.editor.event.DocumentListener;
import com.intellij.openapi.editor.event.EditorFactoryEvent;
import com.intellij.openapi.editor.event.EditorFactoryListener;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.Map;

/** Tracks editor documents so input-method commits and pasted text are normalized too. */
public final class PunctuationEditorFactoryListener implements EditorFactoryListener {
    private static final String COMMAND_NAME = "Convert Chinese Punctuation";

    private final Map<Document, TrackedDocument> trackedDocuments = new IdentityHashMap<>();

    @Override
    public void editorCreated(@NotNull EditorFactoryEvent event) {
        Document document = event.getEditor().getDocument();
        TrackedDocument tracked = trackedDocuments.get(document);
        if (tracked == null) {
            DocumentListener listener = new NormalizingDocumentListener();
            tracked = new TrackedDocument(listener);
            trackedDocuments.put(document, tracked);
            document.addDocumentListener(listener);
        }
        tracked.editorCount++;
    }

    @Override
    public void editorReleased(@NotNull EditorFactoryEvent event) {
        Document document = event.getEditor().getDocument();
        TrackedDocument tracked = trackedDocuments.get(document);
        if (tracked == null) {
            return;
        }

        tracked.editorCount--;
        if (tracked.editorCount <= 0) {
            document.removeDocumentListener(tracked.listener);
            trackedDocuments.remove(document);
        }
    }

    private static final class TrackedDocument {
        private final DocumentListener listener;
        private int editorCount;

        private TrackedDocument(DocumentListener listener) {
            this.listener = listener;
        }
    }

    private static final class NormalizingDocumentListener implements DocumentListener {
        @Override
        public void documentChanged(@NotNull DocumentEvent event) {
            PunctuationSettings settings = PunctuationSettings.getInstance();
            if (!settings.isEnabled() || event.getNewLength() == 0) {
                return;
            }

            String insertedText = event.getNewFragment().toString();
            if (insertedText.isEmpty() || !containsConvertibleCharacter(insertedText, settings.getReplacements())) {
                return;
            }

            Document document = event.getDocument();
            int start = event.getOffset();
            int end = start + event.getNewLength();
            if (end > document.getTextLength()) {
                return;
            }
            var marker = document.createRangeMarker(start, end);

            ApplicationManager.getApplication().invokeLater(() -> {
                try {
                    if (!marker.isValid() || marker.getEndOffset() > document.getTextLength()) {
                        return;
                    }

                    int markerStart = marker.getStartOffset();
                    int markerEnd = marker.getEndOffset();
                    String currentText = document.getText().substring(markerStart, markerEnd);
                    String convertedText = convert(currentText, PunctuationSettings.getInstance().getReplacements());
                    if (currentText.equals(convertedText)) {
                        return;
                    }

                    Project project = Arrays.stream(EditorFactory.getInstance().getEditors(document))
                            .map(Editor::getProject)
                            .filter(candidate -> candidate != null && !candidate.isDisposed())
                            .findFirst()
                            .orElse(null);

                    Runnable replace = () -> ApplicationManager.getApplication().runWriteAction(() -> {
                        if (marker.isValid() && marker.getEndOffset() <= document.getTextLength()) {
                            int currentStart = marker.getStartOffset();
                            int currentEnd = marker.getEndOffset();
                            String latestText = document.getText().substring(currentStart, currentEnd);
                            String latestConverted = convert(latestText, PunctuationSettings.getInstance().getReplacements());
                            if (!latestText.equals(latestConverted)) {
                                document.replaceString(currentStart, currentEnd, latestConverted);
                            }
                        }
                    });
                    CommandProcessor.getInstance().executeCommand(project, replace, COMMAND_NAME, null);
                } finally {
                    marker.dispose();
                }
            }, ModalityState.defaultModalityState());
        }

        private static boolean containsConvertibleCharacter(String text, Map<Character, Character> replacements) {
            for (int i = 0; i < text.length(); i++) {
                Character replacement = replacements.get(text.charAt(i));
                if (replacement != null && replacement != text.charAt(i)) {
                    return true;
                }
            }
            return false;
        }

        private static String convert(String text, Map<Character, Character> replacements) {
            StringBuilder result = new StringBuilder(text.length());
            for (int i = 0; i < text.length(); i++) {
                char current = text.charAt(i);
                result.append(replacements.getOrDefault(current, current));
            }
            return result.toString();
        }
    }
}
