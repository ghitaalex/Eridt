package com.eridt.core.post;

import com.eridt.core.post.dtos.PostRequestDTO;
import com.eridt.core.post.dtos.PostResponseDTO;
import com.eridt.core.suberidt.Suberidt;
import com.eridt.core.suberidt.SuberidtRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostService {
    private final PostRepository postRepository;
    private final SuberidtRepository suberidtRepository;
    public PostService(PostRepository postRepository, SuberidtRepository suberidtRepository) {
        this.postRepository = postRepository;
        this.suberidtRepository = suberidtRepository;
    }

    public PostResponseDTO createPost(PostRequestDTO postRequestDTO, Long suberidtId, Long authorId, String authorName) {
        Suberidt suberidt = suberidtRepository.findById(suberidtId).orElseThrow(() -> new RuntimeException("Suberidt not found"));

        Post post = new Post();
        post.setAuthorId(authorId);
        post.setAuthorName(authorName);
        post.setSuberidt(suberidt);
        post.setTitle(postRequestDTO.title());
        post.setContent(postRequestDTO.content());

        Post savedPost = postRepository.save(post);
        return new PostResponseDTO(savedPost.getId(), savedPost.getTitle(), savedPost.getContent(), savedPost.getAuthorName(),
                savedPost.getSuberidt().getName(), savedPost.getCreatedAt());
    }

    public void deletePost(Long postId, Long requesterId) {
        Post post = postRepository.findById(postId).orElseThrow(() -> new RuntimeException("Post not found"));
        if (!post.getAuthorId().equals(requesterId) && !requesterId.equals(post.getSuberidt().getOwnerId())) {
            throw new RuntimeException("You are not allowed to delete this post");
        }
        postRepository.delete(post);
    }

    public List<PostResponseDTO> getAllPosts(Long suberidtId) {
        List<Post> posts = postRepository.findBySuberidtId(suberidtId);
        return posts.stream().map(
                post -> new PostResponseDTO(
                        post.getId(),
                        post.getTitle(),
                        post.getContent(),
                        post.getAuthorName(),
                        post.getSuberidt().getName(),
                        post.getCreatedAt()
                )
        ).toList();
    }
}
