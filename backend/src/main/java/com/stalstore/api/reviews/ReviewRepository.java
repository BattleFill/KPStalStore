package com.stalstore.api.reviews;

import com.stalstore.api.users.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<ReviewEntity, Long> {
    List<ReviewEntity> findByTargetOrderByCreatedAtDesc(UserEntity target);

    Optional<ReviewEntity> findByAuthorAndTarget(UserEntity author, UserEntity target);

    @Query("select coalesce(avg(r.rating), 0) from ReviewEntity r where r.target.id = :targetId")
    Double averageRatingByTarget(@Param("targetId") Long targetId);
}
