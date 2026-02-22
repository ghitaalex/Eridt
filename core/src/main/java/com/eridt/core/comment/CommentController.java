package com.eridt.core.comment;

import com.eridt.core.comment.dtos.CommentRequestDto;
import com.eridt.core.comment.dtos.CommentResponseDTO;
import com.eridt.core.comment.reaction.dtos.ReactionRequestDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/suberidts/{suberidtId}/posts/{postId}/comments")
public class CommentController {
    private final CommentService commentService;
    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    public ResponseEntity<CommentResponseDTO> postComment(@PathVariable Long postId,
                                                          @RequestBody CommentRequestDto requestDto,
                                                          @RequestHeader("X-Auth-User-Id") Long userId,
                                                          @RequestHeader("X-Auth-User") String userName) {
        return ResponseEntity.ok(commentService.postComment(requestDto, postId, userId, userName));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteComment(@PathVariable Long postId, @PathVariable Long id, @RequestHeader("X-Auth-User-Id") Long userId) {
        commentService.deleteComment(postId, id, userId);
        return ResponseEntity.ok("Comment deleted successfully");
    }

    @PostMapping("/{commentId}/react")
    public ResponseEntity<String> react(@PathVariable Long postId, @PathVariable Long commentId, @RequestBody ReactionRequestDTO reactionRequestDTO,
                                        @RequestHeader("X-Auth-User-Id") Long userId) {
        return ResponseEntity.ok(commentService.addReaction(reactionRequestDTO, commentId, userId ));
    }

    @GetMapping("/all")
    public ResponseEntity<List<CommentResponseDTO>> getAll(@PathVariable Long postId) {
        return ResponseEntity.ok(commentService.getComments(postId));
    }
}
