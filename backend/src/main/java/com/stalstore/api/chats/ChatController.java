package com.stalstore.api.chats;

import com.stalstore.api.chats.dto.DialogDto;
import com.stalstore.api.chats.dto.MessageDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chats")
public class ChatController {
    private final ChatService chatService;

    public ChatController(ChatService chatService) { this.chatService = chatService; }

    @GetMapping("/dialogs")
    public List<DialogDto> dialogs(@RequestParam long userId) {
        return chatService.dialogs(userId);
    }

    @PostMapping("/dialogs")
    public ResponseEntity<DialogDto> start(@RequestParam long userAId, @RequestParam long userBId) {
        return ResponseEntity.ok(chatService.startDialog(userAId, userBId));
    }

    @GetMapping("/dialogs/{dialogId}/messages")
    public List<MessageDto> messages(@PathVariable long dialogId) {
        return chatService.messages(dialogId);
    }

    @PostMapping("/dialogs/{dialogId}/messages")
    public ResponseEntity<MessageDto> send(@PathVariable long dialogId,
                                           @RequestParam long senderId,
                                           @RequestBody SendMessageRequest body) {
        if (body == null || ((body.body == null || body.body.isBlank()) &&
                (body.imageData == null || body.imageData.isBlank()))) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        return ResponseEntity.ok(chatService.send(dialogId, senderId, body.body, body.imageData));
    }

    public static class SendMessageRequest {
        public String body;
        public String imageData;
    }
}






