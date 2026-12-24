package org.example.llm20.guardrails;

import dev.langchain4j.guardrail.OutputGuardrail;
import dev.langchain4j.guardrail.OutputGuardrailRequest;
import dev.langchain4j.guardrail.OutputGuardrailResult;
import dev.langchain4j.rag.AugmentationResult;

/**
 * OUTPUT GUARDRAIL 1 - "no context, no answer" (anti-hallucination).
 *
 * Runs AFTER the LLM answers. If retrieval found NO relevant PDF chunks, the only acceptable
 * answer is the "not found" sentence. If the LLM answered anyway (from its own training data,
 * i.e. a possible hallucination), we REPROMPT: LangChain4j sends a correction to the LLM and
 * asks again, up to GuardrailsConfig.MAX_OUTPUT_RETRIES times.
 *
 * This shows reprompt(), the output-only outcome that gives the LLM a second chance.
 */
public class GroundedAnswerGuardrail implements OutputGuardrail {

    @Override
    public OutputGuardrailResult validate(OutputGuardrailRequest request) {
        String answer = request.responseFromLLM().aiMessage().text();
        AugmentationResult augmentation = request.requestParams().augmentationResult();
        int chunks = (augmentation == null || augmentation.contents() == null) ? 0 : augmentation.contents().size();

        if (chunks > 0) {
            GuardrailsConfig.log("GroundedAnswer", "ok (" + chunks + " PDF chunks used)");
            return success();
        }
        if (answer != null && answer.contains("couldn't find")) {
            GuardrailsConfig.log("GroundedAnswer", "ok (no chunks, correctly said not found)");
            return success();
        }

        GuardrailsConfig.log("GroundedAnswer", "REPROMPT (answered without any PDF content)");
        return reprompt(
                "The answer was not based on the PDF.",
                "No information from the PDF was provided for this question. "
                        + "Do not use outside knowledge. Reply with exactly: " + GuardrailsConfig.NOT_FOUND_ANSWER);
    }
}
