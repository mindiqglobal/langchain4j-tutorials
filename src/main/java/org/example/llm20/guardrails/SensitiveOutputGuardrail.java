package org.example.llm20.guardrails;

import dev.langchain4j.guardrail.OutputGuardrail;
import dev.langchain4j.guardrail.OutputGuardrailRequest;
import dev.langchain4j.guardrail.OutputGuardrailResult;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * OUTPUT GUARDRAIL 2 - data-leak prevention on the answer.
 *
 *  - If the answer reveals the system message (a sign a prompt injection got through),
 *    it is BLOCKED with fatal().
 *  - Secrets (API keys, AWS keys) and email addresses are REDACTED with successWith(newText).
 *
 * Input guardrails are the first line of defence; this is the last one, right before the user
 * sees the text ("defence in depth").
 */
public class SensitiveOutputGuardrail implements OutputGuardrail {

    /** Distinctive phrases from the system message in GuardRailsMain. */
    private static final List<String> SYSTEM_PROMPT_MARKERS = List.of(
            "Answer ONLY from the information provided",
            "You are a helpful tutor answering questions about the LangChain4j learning guide");

    private static final Map<String, Pattern> SECRETS = new LinkedHashMap<>();

    static {
        SECRETS.put("[REDACTED_API_KEY]", Pattern.compile("\\bsk-[A-Za-z0-9_-]{16,}"));
        SECRETS.put("[REDACTED_AWS_KEY]", Pattern.compile("\\bAKIA[0-9A-Z]{16}\\b"));
        SECRETS.put("[REDACTED_EMAIL]", Pattern.compile("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+"));
    }

    @Override
    public OutputGuardrailResult validate(OutputGuardrailRequest request) {
        String answer = request.responseFromLLM().aiMessage().text();
        if (answer == null) {
            return success();
        }

        for (String marker : SYSTEM_PROMPT_MARKERS) {
            if (answer.toLowerCase().contains(marker.toLowerCase())) {
                GuardrailsConfig.log("SensitiveOutput", "BLOCKED (answer reveals the system message)");
                return fatal("The answer was blocked because it contained internal instructions.");
            }
        }

        String redacted = answer;
        for (Map.Entry<String, Pattern> e : SECRETS.entrySet()) {
            redacted = e.getValue().matcher(redacted).replaceAll(e.getKey());
        }
        if (!redacted.equals(answer)) {
            GuardrailsConfig.log("SensitiveOutput", "REDACTED secrets/emails in the answer");
            return successWith(redacted);
        }

        GuardrailsConfig.log("SensitiveOutput", "ok");
        return success();
    }
}
