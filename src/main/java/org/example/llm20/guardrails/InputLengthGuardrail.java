package org.example.llm20.guardrails;

import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.InputGuardrailRequest;
import dev.langchain4j.guardrail.InputGuardrailResult;

/**
 * INPUT GUARDRAIL 1 - size check.
 *
 * Runs BEFORE the LLM is called. Blocks empty or very long questions.
 * Why: long inputs cost money (tokens) and are a common way to hide prompt-injection attacks.
 */
public class InputLengthGuardrail implements InputGuardrail {

    @Override
    public InputGuardrailResult validate(InputGuardrailRequest request) {
        String question = GuardrailsConfig.originalQuestion(request).trim();

        if (question.isEmpty()) {
            GuardrailsConfig.log("InputLength", "BLOCKED (empty)");
            return fatal("Please type a question.");
        }
        if (question.length() > GuardrailsConfig.MAX_QUESTION_CHARS) {
            GuardrailsConfig.log("InputLength", "BLOCKED (" + question.length() + " chars)");
            return fatal("Your question is too long (" + question.length() + " characters). "
                    + "Please keep it under " + GuardrailsConfig.MAX_QUESTION_CHARS + ".");
        }
        GuardrailsConfig.log("InputLength", "ok (" + question.length() + " chars)");
        return successWith(question);
    }
}
