package com.eridt.core.post.dtos;

import com.eridt.core.suberidt.Suberidt;

import java.time.LocalDateTime;

public record PostResponseDTO(Long id,
                              String title,
                              String content,
                              String authorName,
                              Long authorId,
                              String suberidtName,
                              Long suberidtId,
                              LocalDateTime createdAt,
                              long goodCounter,
                              long badCounter,
                              long whatCounter,
                              String imageUrl) {
}
