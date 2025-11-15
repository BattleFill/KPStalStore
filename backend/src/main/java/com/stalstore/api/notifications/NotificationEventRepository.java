package com.stalstore.api.notifications;

import com.stalstore.api.users.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationEventRepository extends JpaRepository<NotificationEventEntity, Long> {
    Page<NotificationEventEntity> findByUserOrderByCreatedAtDesc(UserEntity user, Pageable pageable);
}









