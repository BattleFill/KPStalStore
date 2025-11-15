package com.stalstore.api.notifications;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stalstore.api.users.UserEntity;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class NotificationService {
    private final NotificationEventRepository notificationEventRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public NotificationService(NotificationEventRepository notificationEventRepository) {
        this.notificationEventRepository = notificationEventRepository;
    }

    public void enqueue(UserEntity user, String type, Map<String, Object> payload) {
        NotificationEventEntity e = new NotificationEventEntity();
        e.setUser(user);
        e.setType(type);
        try {
            e.setPayload(objectMapper.writeValueAsString(payload));
        } catch (JsonProcessingException ex) {
            e.setPayload("{}");
        }
        notificationEventRepository.save(e);
    }

    public java.util.List<NotificationEventEntity> recent(UserEntity user, int limit) {
        return notificationEventRepository.findByUserOrderByCreatedAtDesc(user, PageRequest.of(0, Math.max(1, Math.min(100, limit)))).getContent();
    }
}









