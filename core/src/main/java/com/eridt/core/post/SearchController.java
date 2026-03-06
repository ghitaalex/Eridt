package com.eridt.core.post;

import com.eridt.core.post.dtos.PostResponseDTO;
import com.eridt.core.suberidt.SuberidtService;
import com.eridt.core.suberidt.dtos.SuberidtResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/search")
public class SearchController {
    private final SuberidtService suberidtService;
    private final PostService postService;

    public SearchController(SuberidtService suberidtService, PostService postService) {
        this.suberidtService = suberidtService;
        this.postService = postService;
    }

    @GetMapping("/communities")
    public ResponseEntity<List<SuberidtResponseDTO>> searchCommunities(@RequestParam("q") String query) {
        return ResponseEntity.ok(suberidtService.searchSuberidts(query));
    }

    @GetMapping("/posts")
    public ResponseEntity<List<PostResponseDTO>> searchPosts(@RequestParam("q") String query) {
        return ResponseEntity.ok(postService.findPost(query));
    }
}
