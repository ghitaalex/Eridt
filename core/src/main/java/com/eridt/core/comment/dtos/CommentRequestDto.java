package com.eridt.core.comment.dtos;

public record CommentRequestDto(String content, Long parentCommentId) {
}
