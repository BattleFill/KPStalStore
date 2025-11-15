package com.stalstore.api.dialogs;

import com.stalstore.api.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dialogs")
@CrossOrigin(origins = "*")
public class DialogController {

    @Autowired
    private JwtService jwtService;

    @GetMapping
    public ResponseEntity<List<DialogEntity>> listDialogs(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        try {
            // Mock data for now
            return ResponseEntity.ok(List.of());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{dialogId}/messages")
    public ResponseEntity<List<MessageEntity>> getMessages(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long dialogId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        try {
            // Mock data for now
            return ResponseEntity.ok(List.of());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping
    public ResponseEntity<DialogEntity> createDialog(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody CreateDialogRequest request) {
        
        try {
            // Mock implementation
            return ResponseEntity.ok(new DialogEntity());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/{dialogId}/messages")
    public ResponseEntity<MessageEntity> sendMessage(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long dialogId,
            @RequestBody SendMessageRequest request) {
        
        try {
            // Mock implementation
            return ResponseEntity.ok(new MessageEntity());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // Entity classes
    public static class DialogEntity {
        public Long id;
        public String participantUsername;
        public String lastMessage;
        public String lastMessageTime;
        public Integer unreadCount;
        public String lotTitle;
    }

    public static class MessageEntity {
        public Long id;
        public String content;
        public String imageData;
        public String senderUsername;
        public String createdAt;
        public Boolean isRead;
    }

    public static class CreateDialogRequest {
        public Long lotId;
        public Long participantId;
    }

    public static class SendMessageRequest {
        public String content;
        public String imageData;
    }
}




