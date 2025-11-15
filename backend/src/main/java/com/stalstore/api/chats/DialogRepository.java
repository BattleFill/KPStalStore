package com.stalstore.api.chats;

import com.stalstore.api.users.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DialogRepository extends JpaRepository<DialogEntity, Long> {
    List<DialogEntity> findByUserAOrUserBOrderByLastMessageAtDesc(UserEntity a, UserEntity b);
    Optional<DialogEntity> findByUserAAndUserB(UserEntity a, UserEntity b);
}









