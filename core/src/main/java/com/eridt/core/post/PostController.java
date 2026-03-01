package com.eridt.core.post;

import com.eridt.core.post.dtos.PostRequestDTO;
import com.eridt.core.post.dtos.PostResponseDTO;
import com.eridt.core.reaction.ReactionRequestDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/suberidts/{suberidtId}/posts")
public class PostController {
    private final PostService postService;
    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping
    public ResponseEntity<PostResponseDTO> createPost(@PathVariable Long suberidtId, @RequestBody PostRequestDTO postRequestDTO,
                                                      @RequestHeader("X-Auth-User-Id") Long userId,
                                                      @RequestHeader("X-Auth-User") String userName) {
        PostResponseDTO reponse = postService.createPost(postRequestDTO, suberidtId, userId, userName);
        return ResponseEntity.ok(reponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id, @RequestHeader("X-Auth-User-Id") Long userId) {
        postService.deletePost(id, userId);
        return ResponseEntity.ok("Post deleted successfully");
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostResponseDTO> getPost(@PathVariable Long id) {
        PostResponseDTO reponse = postService.getPost(id);
        return ResponseEntity.ok(reponse);
    }

    @GetMapping("/all")
    public ResponseEntity<List<PostResponseDTO>> getAllPosts(@PathVariable Long suberidtId) {
        return ResponseEntity.ok(postService.getAllPosts(suberidtId));
    }

    @PostMapping("/{postId}/react")
    public ResponseEntity<String> react(@PathVariable Long suberidtId, @PathVariable Long postId, @RequestBody ReactionRequestDTO reactionRequestDTO,
                        @RequestHeader("X-Auth-User-Id") Long userId) {
        return ResponseEntity.ok(postService.addReaction(reactionRequestDTO, postId, userId ));
    }
}
