package com.stalstore.api.chats;

import com.stalstore.api.chats.dto.DialogDto;
import com.stalstore.api.chats.dto.MessageDto;
import com.stalstore.api.users.UserEntity;
import com.stalstore.api.users.UserRepository;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatService {
    private final DialogRepository dialogRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ChatDtoMapper mapper;
    private final ChatSseController chatSseController;

    public ChatService(DialogRepository dialogRepository,
                       MessageRepository messageRepository,
                       UserRepository userRepository,
                       ChatDtoMapper mapper,
                       ChatSseController chatSseController) {
        this.dialogRepository = dialogRepository;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
        this.chatSseController = chatSseController;
    }

    public List<DialogDto> dialogs(long userId) {
        UserEntity user = userRepository.findById(userId).orElseThrow();
        return dialogRepository.findByUserAOrUserBOrderByLastMessageAtDesc(user, user)
                .stream()
                .map(mapper::toDialog)
                .collect(Collectors.toList());
    }

    public DialogDto startDialog(long userAId, long userBId) {
        UserEntity a = userRepository.findById(userAId).orElseThrow();
        UserEntity b = userRepository.findById(userBId).orElseThrow();
        DialogEntity dialog = dialogRepository.findByUserAAndUserB(a, b)
                .or(() -> dialogRepository.findByUserAAndUserB(b, a))
                .orElseGet(() -> {
                    DialogEntity d = new DialogEntity();
                    d.setUserA(a);
                    d.setUserB(b);
                    d.setCreatedAt(OffsetDateTime.now());
                    d.setUpdatedAt(OffsetDateTime.now());
                    return dialogRepository.save(d);
                });
        return mapper.toDialog(dialog);
    }

    public List<MessageDto> messages(long dialogId) {
        DialogEntity d = dialogRepository.findById(dialogId).orElseThrow();
        return messageRepository.findByDialogOrderByCreatedAtAsc(d)
                .stream()
                .map(mapper::toMessage)
                .collect(Collectors.toList());
    }

    public MessageDto send(long dialogId, long senderId, String body, String imageData) {
        DialogEntity d = dialogRepository.findById(dialogId).orElseThrow();
        UserEntity sender = userRepository.findById(senderId).orElseThrow();
        MessageEntity m = new MessageEntity();
        m.setDialog(d);
        m.setSender(sender);
        m.setBody(body == null ? "" : body);
        m.setImageData(imageData);
        MessageEntity saved = messageRepository.save(m);
        d.setLastMessageAt(saved.getCreatedAt());
        d.setUpdatedAt(OffsetDateTime.now());
        dialogRepository.save(d);
        MessageDto dto = mapper.toMessage(saved);
        chatSseController.emitMessage(d.getId(), dto);
        return dto;
    }
}







