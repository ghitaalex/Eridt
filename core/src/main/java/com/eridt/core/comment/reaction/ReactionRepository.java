package com.eridt.core.comment.reaction;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReactionRepository extends JpaRepository<Reaction, Long> {
    Optional<Reaction> findByCommentIdAndUserId(Long commentId, Long userId);

    long countByCommentIdAndReactionType(Long commentId, ReactionType reactionType);
}
