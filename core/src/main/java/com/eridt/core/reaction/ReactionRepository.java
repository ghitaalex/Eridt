package com.eridt.core.reaction;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ReactionRepository extends JpaRepository<Reaction, Long> {
    Optional<Reaction> findByPostIdAndUserId(Long postId, Long userId);
    long countByPostIdAndReactionType(Long postId, ReactionType reactionType);

    Optional<Reaction> findByCommentIdAndUserId(Long commentId, Long userId);
    long countByCommentIdAndReactionType(Long commentId, ReactionType reactionType);
}