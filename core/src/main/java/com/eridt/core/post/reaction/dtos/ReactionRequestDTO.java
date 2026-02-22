package com.eridt.core.post.reaction.dtos;

import com.eridt.core.post.reaction.Reaction;
import com.eridt.core.post.reaction.ReactionType;

public record ReactionRequestDTO(ReactionType reaction) {
}
