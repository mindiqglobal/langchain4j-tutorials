package org.example.llm08.chatMemory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat/memory")
public class MemoryController {

    @Autowired
    private JavaAssistanceChatMemory javaAssistanceChatMemory;

    @GetMapping("/conversation")
    public String chat(@RequestParam String memoryId, @RequestParam String message) {
        return javaAssistanceChatMemory.chat(memoryId, message);
    }
}
