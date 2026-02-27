package com.eridt.core.post;

import com.eridt.core.post.dtos.PostResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/feed")
public class FeedController {
    private final PostService postService;
    public FeedController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public ResponseEntity<List<PostResponseDTO>> getFeed(@RequestHeader("X-Auth-User-Id") Long userId){
        return ResponseEntity.ok(postService.getFeed(userId));
    }
}
