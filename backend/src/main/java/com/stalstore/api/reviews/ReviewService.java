package com.stalstore.api.reviews;

import com.stalstore.api.users.UserEntity;
import com.stalstore.api.users.UserRepository;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    public ReviewService(ReviewRepository reviewRepository, UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
    }

    public List<ReviewDto> listByUser(long userId) {
        UserEntity target = userRepository.findById(userId).orElseThrow();
        return reviewRepository.findByTargetOrderByCreatedAtDesc(target)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public ReviewDto create(long authorId, long targetId, int rating, String comment) {
        UserEntity author = userRepository.findById(authorId).orElseThrow();
        UserEntity target = userRepository.findById(targetId).orElseThrow();

        ReviewEntity review = reviewRepository.findByAuthorAndTarget(author, target)
                .orElseGet(ReviewEntity::new);

        review.setAuthor(author);
        review.setTarget(target);
        review.setRating(Math.max(1, Math.min(5, rating)));
        review.setComment(comment);
        review.setCreatedAt(OffsetDateTime.now());

        return toDto(reviewRepository.save(review));
    }

    private ReviewDto toDto(ReviewEntity entity) {
        UserEntity author = entity.getAuthor();
        ReviewDto.AuthorSummary authorSummary = author == null ? null :
                new ReviewDto.AuthorSummary(author.getId(), author.getUsername(), author.getAvatarData());
        return new ReviewDto(
                entity.getId(),
                entity.getRating(),
                entity.getComment(),
                entity.getCreatedAt(),
                authorSummary
        );
    }
}
