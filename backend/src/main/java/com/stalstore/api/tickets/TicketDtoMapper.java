package com.stalstore.api.tickets;

import com.stalstore.api.users.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class TicketDtoMapper {
    public TicketDto toDto(TicketEntity entity) {
        if (entity == null) return null;
        UserEntity author = entity.getAuthor();
        TicketDto.TicketAuthorDto authorDto = author == null ? null :
                new TicketDto.TicketAuthorDto(author.getId(), author.getUsername(), author.getEmail());
        return new TicketDto(
                entity.getId(),
                entity.getType(),
                entity.getStatus(),
                entity.getDescription(),
                entity.getTargetUserId(),
                entity.getLotId(),
                entity.getMessageId(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                authorDto
        );
    }
}

