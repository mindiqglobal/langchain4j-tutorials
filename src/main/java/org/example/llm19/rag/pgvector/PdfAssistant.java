package org.example.llm19.rag.pgvector;

import dev.langchain4j.service.SystemMessage;

interface PdfAssistant {
    @SystemMessage("""
           You are a helpful tutor answering questions about the LangChain4j learning guide.
                Answer ONLY from the information provided with the question.
                If the answer is not in that information, say "I couldn't find that in the PDF."
                Keep answers clear and beginner-friendly; include short Java snippets when useful.
           """)
    String chat(String question);
}