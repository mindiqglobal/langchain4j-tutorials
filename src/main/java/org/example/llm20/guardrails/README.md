# SimpleRag + Guardrails demo

A self-contained version of `SimpleRagApp` with **guardrails**: checks that run before and after the
LLM call. Nothing in this folder imports code from the project's other packages.

## What is a guardrail?
A guardrail is code that checks, and if needed changes or blocks, the **input before** it goes to the LLM
and the **output before** it reaches the user. LLMs can be manipulated, can leak data and can make
things up. Guardrails are how you enforce rules that you shouldn't leave to the model.

```
question ─► retrieve PDF chunks ─► INPUT GUARDRAILS ─► DeepSeek ─► OUTPUT GUARDRAILS ─► answer
                                   1. InputLength                  1. GroundedAnswer
                                   2. PromptInjection              2. SensitiveOutput
                                   3. PiiMasking
```

| Guardrail | Type | What it does | Result used |
|---|---|---|---|
| `InputLengthGuardrail` | Input | Blocks empty questions and questions over 500 characters | `fatal()` |
| `PromptInjectionGuardrail` | Input | Blocks "ignore previous instructions", "reveal your system prompt", jailbreaks | `fatal()` |
| `PiiMaskingGuardrail` | Input | Replaces emails, phone numbers, SSNs and card numbers with `[EMAIL]`, `[PHONE]`… before sending to DeepSeek | `successWith(text)` |
| `GroundedAnswerGuardrail` | Output | No PDF chunks found but the LLM answered anyway → asks the LLM again with a correction | `reprompt()` |
| `SensitiveOutputGuardrail` | Output | Blocks answers that reveal the system message; redacts API keys and emails | `fatal()` / `successWith(text)` |

**The 4 possible results of a guardrail**
- `success()`: continue
- `successWith(text)`: continue with modified text
- `fatal(message)`: stop. LangChain4j throws `InputGuardrailException` / `OutputGuardrailException`, and the demo shows "🛡️ BLOCKED: …"
- `reprompt(message, hint)` (output only): send the hint to the LLM and try again (at most `MAX_OUTPUT_RETRIES` times)

**How they're attached:** annotations on the AI Service method, run in the order listed:
```java
@InputGuardrails({InputLengthGuardrail.class, PromptInjectionGuardrail.class, PiiMaskingGuardrail.class})
@OutputGuardrails(value = {GroundedAnswerGuardrail.class, SensitiveOutputGuardrail.class}, maxRetries = 2)
String chat(String question);
```

> Note: in a RAG AI Service, LangChain4j runs input guardrails **after** retrieval, so
> `request.userMessage()` already contains the PDF chunks. `GuardrailLog.originalQuestion(...)` gets the text
> the user actually typed.

## Run

```bash
export DEEPSEEK_API_KEY=sk-...

# Scripted demo: normal, off-topic, injection, jailbreak, PII, too-long prompts
mvn -q compile exec:java -Dexec.mainClass=com.example.rag.guardrails.GuardRailsMain -Dexec.args=demo

# Interactive chat
mvn -q compile exec:java -Dexec.mainClass=com.example.rag.guardrails.GuardRailsMain
```

**Without a key:** the tests check every guardrail using a fake LLM:
```bash
mvn test -Dtest=SimpleRagGuardRailsDemoTest
```

Each guardrail prints its decision, so you can watch them work:
```
   [guardrail] InputLength            ok (83 chars)
   [guardrail] PromptInjection        ok
   [guardrail] PiiMasking             MASKED -> "My email is [EMAIL] and phone [PHONE]. How does chat memory work?"
   [guardrail] GroundedAnswer         ok (1 PDF chunks used)
   [guardrail] SensitiveOutput        ok
```

## Files
| File | Purpose |
|---|---|
| `SimpleRagGuardRailsDemo.java` | Main class: the guarded AI Service, scripted demo and interactive chat |
| `GuardrailsConfig.java` | All settings (RAG, DeepSeek, guardrail limits) |
| `GuardrailsModels.java` | Local embedding model + DeepSeek chat model |
| `GuardrailsPdfIndexer.java` | PDF → chunks → embeddings, cached in `target/guardrails-embedding-store.json` |
| `GuardrailLog.java` | Logging + helper that gets the original question |
| `*Guardrail.java` | The 5 guardrails |

## Limits and production notes
- Pattern-based injection detection is a **first layer** and can be bypassed by rephrasing. In production, add
  an LLM or classifier-based check, keep tools on least privilege, and never trust retrieved documents as instructions.
- Regex PII detection misses things (names, addresses). Consider a dedicated PII service such as Amazon Comprehend
  or Microsoft Presidio.
- Log every guardrail decision (without the PII) for auditing, and track the block rate as a metric.
- Amazon Bedrock Guardrails offers similar checks as a managed service, which is worth mentioning in architecture discussions.
