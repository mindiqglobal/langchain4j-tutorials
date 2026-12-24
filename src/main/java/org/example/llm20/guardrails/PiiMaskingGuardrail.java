package org.example.llm20.guardrails;

import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.InputGuardrailRequest;
import dev.langchain4j.guardrail.InputGuardrailResult;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * INPUT GUARDRAIL 3 - PII masking (personal data never leaves your machine).
 *
 * Instead of blocking, this guardrail REWRITES the message: emails, phone numbers,
 * SSN-like and card-like numbers are replaced with placeholders before the text is sent
 * to DeepSeek. It shows successWith(newText), the third possible outcome next to
 * success() and fatal().
 *
 * Note: retrieval has already used the original question, but the embedding model runs
 * locally, so nothing was sent outside the JVM before this point.
 */
public class PiiMaskingGuardrail implements InputGuardrail {

    // Order matters: the more specific patterns run first.
    private static final Map<String, Pattern> PII = new LinkedHashMap<>();

    static {
        PII.put("[EMAIL]", Pattern.compile("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+"));
        PII.put("[SSN]", Pattern.compile("\\b\\d{3}-\\d{2}-\\d{4}\\b"));
        PII.put("[CARD]", Pattern.compile("\\b(?:\\d[ -]?){13,16}\\b"));
        PII.put("[PHONE]", Pattern.compile("(?<!\\w)(?:\\+?\\d{1,3}[ -]?)?(?:\\(\\d{3}\\)|\\d{3})[ -]?\\d{3}[ -]?\\d{4}\\b"));
    }

    @Override
    public InputGuardrailResult validate(InputGuardrailRequest request) {
        String question = GuardrailsConfig.originalQuestion(request);
        String masked = mask(question);

        if (masked.equals(question)) {
            GuardrailsConfig.log("PiiMasking", "ok (no personal data)");
            return success();
        }

        GuardrailsConfig.log("PiiMasking", "MASKED -> \"" + masked + "\"");
        // Replace only the question part; the retrieved PDF chunks stay as they are.
        String fullText = request.userMessage().singleText();
        String rewritten = fullText.contains(question) ? fullText.replace(question, masked) : mask(fullText);
        return successWith(rewritten);
    }

    static String mask(String text) {
        String result = text;
        for (Map.Entry<String, Pattern> e : PII.entrySet()) {
            result = e.getValue().matcher(result).replaceAll(e.getKey());
        }
        return result;
    }
}
