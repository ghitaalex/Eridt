package com.eridt.core.post;

import com.eridt.core.membership.SuberidtMembershipRepository;
import com.eridt.core.post.dtos.PostRequestDTO;
import com.eridt.core.post.dtos.PostResponseDTO;
import com.eridt.core.reaction.*;
import com.eridt.core.suberidt.Suberidt;
import com.eridt.core.suberidt.SuberidtRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PostService {
    private final PostRepository postRepository;
    private final SuberidtRepository suberidtRepository;
    private final ReactionRepository reactionRepository;
    private final SuberidtMembershipRepository membershipRepository;
    public PostService(PostRepository postRepository, SuberidtRepository suberidtRepository,
                       ReactionRepository reactionRepository, SuberidtMembershipRepository membershipRepository) {
        this.postRepository = postRepository;
        this.suberidtRepository = suberidtRepository;
        this.reactionRepository = reactionRepository;
        this.membershipRepository = membershipRepository;
    }

    public PostResponseDTO createPost(PostRequestDTO postRequestDTO, Long suberidtId, Long authorId, String authorName) {
        Suberidt suberidt = suberidtRepository.findById(suberidtId).orElseThrow(() -> new RuntimeException("Suberidt not found"));

        Post post = new Post();
        post.setAuthorId(authorId);
        post.setAuthorName(authorName);
        post.setSuberidt(suberidt);
        post.setTitle(postRequestDTO.title());
        post.setContent(postRequestDTO.content());
        post.setImageUrl(postRequestDTO.imageUrl());

        Post savedPost = postRepository.save(post);
        return new PostResponseDTO(savedPost.getId(), savedPost.getTitle(), savedPost.getContent(), savedPost.getAuthorName(), savedPost.getAuthorId(),
                savedPost.getSuberidt().getName(), savedPost.getSuberidt().getId(), savedPost.getCreatedAt(), 0 , 0, 0,
                savedPost.getImageUrl());
    }

    public PostResponseDTO getPost(Long postId) {
        Post savedPost = postRepository.findById(postId).orElseThrow(() -> new RuntimeException("Post not found"));
        long good = reactionRepository.countByPostIdAndReactionType(savedPost.getId(), ReactionType.GOOD);
        long bad = reactionRepository.countByPostIdAndReactionType(savedPost.getId(), ReactionType.BAD);
        long what = reactionRepository.countByPostIdAndReactionType(savedPost.getId(), ReactionType.WHAT);

        return new PostResponseDTO(
                savedPost.getId(),
                savedPost.getTitle(),
                savedPost.getContent(),
                savedPost.getAuthorName(),
                savedPost.getAuthorId(),
                savedPost.getSuberidt().getName(),
                savedPost.getSuberidt().getId(),
                savedPost.getCreatedAt(),
                good,
                bad,
                what,
                savedPost.getImageUrl()
        );
    }

    public void deletePost(Long postId, Long requesterId) {
        Post post = postRepository.findById(postId).orElseThrow(() -> new RuntimeException("Post not found"));
        if (!requesterId.equals(post.getAuthorId()) &&
                !membershipRepository.existsBySuberidtIdAndUserIdAndOwnerTrue(post.getSuberidt().getId(), requesterId)) {
            throw new RuntimeException("You are not allowed to delete this post");
        }
        postRepository.delete(post);
    }

    public List<PostResponseDTO> getAllPosts(Long suberidtId) {
        List<Post> posts = postRepository.findBySuberidtId(suberidtId);

        return posts.stream().map(post -> {

            long good = reactionRepository.countByPostIdAndReactionType(post.getId(), ReactionType.GOOD);
            long bad = reactionRepository.countByPostIdAndReactionType(post.getId(), ReactionType.BAD);
            long what = reactionRepository.countByPostIdAndReactionType(post.getId(), ReactionType.WHAT);

            return new PostResponseDTO(
                    post.getId(),
                    post.getTitle(),
                    post.getContent(),
                    post.getAuthorName(),
                    post.getAuthorId(),
                    post.getSuberidt().getName(),
                    post.getSuberidt().getId(),
                    post.getCreatedAt(),
                    good,
                    bad,
                    what,
                    post.getImageUrl()
            );
        }).toList();
    }

    public List<PostResponseDTO> findPost(String query) {
        List<Post> posts = postRepository.findByTitleContainingIgnoreCase(query);

        return posts.stream().map(post -> {

            long good = reactionRepository.countByPostIdAndReactionType(post.getId(), ReactionType.GOOD);
            long bad = reactionRepository.countByPostIdAndReactionType(post.getId(), ReactionType.BAD);
            long what = reactionRepository.countByPostIdAndReactionType(post.getId(), ReactionType.WHAT);

            return new PostResponseDTO(
                    post.getId(),
                    post.getTitle(),
                    post.getContent(),
                    post.getAuthorName(),
                    post.getAuthorId(),
                    post.getSuberidt().getName(),
                    post.getSuberidt().getId(),
                    post.getCreatedAt(),
                    good,
                    bad,
                    what,
                    post.getImageUrl()
            );
        }).toList();
    }

    public String addReaction(ReactionRequestDTO reactionRequestDTO, Long postId, Long userId) {
        Post post = postRepository.findById(postId).orElseThrow(() -> new RuntimeException("Post not found"));
        Optional<Reaction> existingReactionOpt = reactionRepository.findByPostIdAndUserId(postId, userId);
        if (existingReactionOpt.isPresent()) {
            Reaction reaction = existingReactionOpt.get();

            if (reaction.getReactionType() == reactionRequestDTO.reaction()){
                reactionRepository.delete(reaction);
                return "Reaction has been deleted";
            } else {
                reaction.setReactionType(reactionRequestDTO.reaction());
                reactionRepository.save(reaction);
                return "Reaction has been updated to " + reaction.getReactionType();
            }
        } else {
            Reaction reaction = new Reaction(post, userId, reactionRequestDTO.reaction());
            reactionRepository.save(reaction);
            return "Reaction has been added as " + reaction.getReactionType();
        }
    }

    public List<PostResponseDTO> getFeed(Long userId){
        List<Post> posts = postRepository.getPersonalizedFeedForUser(userId);

        return posts.stream().map(post -> {

            long good = reactionRepository.countByPostIdAndReactionType(post.getId(), ReactionType.GOOD);
            long bad = reactionRepository.countByPostIdAndReactionType(post.getId(), ReactionType.BAD);
            long what = reactionRepository.countByPostIdAndReactionType(post.getId(), ReactionType.WHAT);

            return new PostResponseDTO(
                    post.getId(),
                    post.getTitle(),
                    post.getContent(),
                    post.getAuthorName(),
                    post.getAuthorId(),
                    post.getSuberidt().getName(),
                    post.getSuberidt().getId(),
                    post.getCreatedAt(),
                    good,
                    bad,
                    what,
                    post.getImageUrl()
            );
        }).toList();
    }
}
