package dev.pluging.punctuation;

import com.intellij.codeInsight.editorActions.TypedHandlerDelegate;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileTypes.FileType;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiFile;

public final class PunctuationTypedHandler extends TypedHandlerDelegate {
    @Override
    public Result charTyped(char c, Project project, Editor editor, PsiFile file) {
        PunctuationSettings settings = PunctuationSettings.getInstance();
        if (!settings.isEnabled() || editor.getCaretModel().getCaretCount() != 1) {
            return Result.CONTINUE;
        }

        Character replacement = settings.getReplacements().get(c);
        if (replacement == null || replacement == c) {
            return Result.CONTINUE;
        }

        Document document = editor.getDocument();
        int offset = editor.getCaretModel().getOffset() - 1;
        if (offset >= 0 && offset < document.getTextLength() && document.getCharsSequence().charAt(offset) == c) {
            document.replaceString(offset, offset + 1, String.valueOf(replacement));
        }
        return Result.CONTINUE;
    }
}
