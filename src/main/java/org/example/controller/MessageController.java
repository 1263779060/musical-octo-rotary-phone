package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.entity.MessageEntity;
import org.example.service.MessageService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/mq")
@RequiredArgsConstructor
@CrossOrigin
public class MessageController {
    private final MessageService messageService;

    @GetMapping("/send")
    public MessageEntity sendMessage(@RequestParam String content) {
        return messageService.Message(content);
    }
    @PostMapping("/add")
    public MessageEntity add(MessageEntity messageEntity) {
        return messageService.addMessage(messageEntity);
    }

    @PostMapping("/update")
    public MessageEntity update(@RequestParam String content) {
        return messageService.updMessage(content);
    }

    @PostMapping("/delete")
    public MessageEntity delete(@RequestParam String content) {
        return messageService.delMessage(content);
    }
}
