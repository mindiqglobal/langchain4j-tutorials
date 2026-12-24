package org.example.llm20.guardrails;

import dev.langchain4j.guardrail.InputGuardrailRequest;

import java.util.List;

public final class GuardrailsConfig {

    /** Longer questions are rejected: protects cost and makes injection attacks harder. */
    public static final int MAX_QUESTION_CHARS = 500;

    /** How many times an output guardrail may ask the LLM to try again before giving up. */
    public static final int MAX_OUTPUT_RETRIES = 2;

    /** The exact sentence the assistant must use when the PDF has no answer. */
    public static final String NOT_FOUND_ANSWER = "I couldn't find that in the PDF.";

    /** Prints one line per guardrail decision so you can watch them work during the demo. */
    static void log(String guardrail, String decision) {
        System.out.printf("   [guardrail] %-22s %s%n", guardrail, decision);
    }

    /**
     * The question exactly as the user typed it.
     *
     * Why not just request.userMessage()? In a RAG AI Service, LangChain4j runs input guardrails
     * AFTER retrieval, so userMessage() already contains the question PLUS the retrieved PDF chunks.
     * We only want to check what the user typed, which is the AI Service method's argument.
     */
    static String originalQuestion(InputGuardrailRequest request) {
        List<Object> args = request.requestParams().invocationContext().methodArguments();
        if (args != null && !args.isEmpty() && args.get(0) instanceof String question) {
            return question;
        }
        return request.userMessage().singleText();
    }
}