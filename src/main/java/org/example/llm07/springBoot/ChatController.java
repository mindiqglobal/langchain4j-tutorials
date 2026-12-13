package org.example.llm07.springBoot;

import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ChatController {

    @Autowired
    private OpenAiChatModel chatModel;

    @Autowired
    private JavaAssistance javaAssistance;

    @GetMapping(value = "/chat")
    public String chat(@RequestParam String message){
        return chatModel.chat(message);
    }

    @GetMapping(value = "/explain")
    public String explain(@RequestParam String message) {
        return javaAssistance.explain(message);
    }
}