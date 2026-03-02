package com.eridt.core.comment.dtos;

import java.time.LocalDateTime;

public record CommentResponseDTO(Long id,
                                 Long parentCommentId,
                                 String content,
                                 String authorName,
                                 Long authorId,
                                 LocalDateTime createdAt,
                                 Long goodCounter,
                                 Long badCounter,
                                 Long whatCounter) {
}
