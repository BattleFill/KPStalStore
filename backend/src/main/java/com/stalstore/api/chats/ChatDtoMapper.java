package com.stalstore.api.chats;

import com.stalstore.api.chats.dto.ChatUserDto;
import com.stalstore.api.chats.dto.DialogDto;
import com.stalstore.api.chats.dto.MessageDto;
import com.stalstore.api.users.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class ChatDtoMapper {

    public ChatUserDto toUser(UserEntity entity) {
        if (entity == null) {
            return null;
        }
        return new ChatUserDto(
                entity.getId(),
                entity.getUsername(),
                entity.getEmail(),
                entity.getRole(),
                entity.getAvatarData()
        );
    }

    public DialogDto toDialog(DialogEntity entity) {
        if (entity == null) {
            return null;
        }
        return new DialogDto(
                entity.getId(),
                toUser(entity.getUserA()),
                toUser(entity.getUserB()),
                null, // lastMessage reserved for future aggregation
                null, // unreadCount
                null, // lotTitle
                entity.getLastMessageAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public MessageDto toMessage(MessageEntity entity) {
        if (entity == null) {
            return null;
        }
        return new MessageDto(
                entity.getId(),
                toDialog(entity.getDialog()),
                toUser(entity.getSender()),
                entity.getBody(),
                entity.getImageData(),
                entity.getCreatedAt()
        );
    }
}
