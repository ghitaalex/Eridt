package com.eridt.core.post.dtos;

import com.eridt.core.suberidt.Suberidt;

import java.time.LocalDateTime;

public record PostResponseDTO(Long Id, String title, String content, String authorName, String suberidtName, LocalDateTime createdAt) {
}
