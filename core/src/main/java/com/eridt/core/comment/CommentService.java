package com.eridt.core.comment;

import com.eridt.core.comment.dtos.CommentRequestDto;
import com.eridt.core.comment.dtos.CommentResponseDTO;
import com.eridt.core.membership.SuberidtMembershipRepository;
import com.eridt.core.post.Post;
import com.eridt.core.post.PostRepository;
import com.eridt.core.reaction.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CommentService {
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final ReactionRepository reactionRepository;
    private final SuberidtMembershipRepository membershipRepository;
    public CommentService(CommentRepository commentRepository, PostRepository postRepository,
                          ReactionRepository reactionRepository, SuberidtMembershipRepository membershipRepository) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.reactionRepository = reactionRepository;
        this.membershipRepository = membershipRepository;
    }

    public CommentResponseDTO postComment(CommentRequestDto requestDto, Long postId, Long userId, String userName) {
        Post post = postRepository.findById(postId).orElseThrow( () -> new RuntimeException("Post not found"));

        com.eridt.core.comment.Comment comment = new com.eridt.core.comment.Comment();
        comment.setPost(post);
        comment.setAuthorId(userId);
        comment.setAuthorName(userName);
        comment.setContent(requestDto.content());

        com.eridt.core.comment.Comment parentComment = null;
        if (requestDto.parentCommentId() != null) {
            parentComment = commentRepository.findById(requestDto.parentCommentId()).orElseThrow( () -> new RuntimeException("Comment not found"));
        }
        comment.setParentComment(parentComment);

        Comment savedComment = commentRepository.save(comment);
        Long parentId = savedComment.getParentComment() != null ? savedComment.getParentComment().getId() : null;
        return new CommentResponseDTO(
                savedComment.getId(),
                parentId,
                savedComment.getContent(),
                savedComment.getAuthorName(),
                savedComment.getAuthorId(),
                savedComment.getCreatedAt(), 0L, 0L, 0L);
    }

    public List<CommentResponseDTO> getComments(Long postId) {
        Post post = postRepository.findById(postId).orElseThrow( () -> new RuntimeException("Post not found"));

        List<com.eridt.core.comment.Comment> comments = commentRepository.findByPostId(postId);
        return comments.stream().map(
                comment -> {
                    Long parentId = comment.getParentComment() != null ? comment.getParentComment().getId() : null;
                    long good = reactionRepository.countByCommentIdAndReactionType(comment.getId(), ReactionType.GOOD);
                    long bad = reactionRepository.countByCommentIdAndReactionType(comment.getId(), ReactionType.BAD);
                    long what = reactionRepository.countByCommentIdAndReactionType(comment.getId(), ReactionType.WHAT);
                    return new CommentResponseDTO(
                            comment.getId(),
                            parentId,
                            comment.getContent(),
                            comment.getAuthorName(),
                            comment.getAuthorId(),
                            comment.getCreatedAt(), good, bad, what
                    );
                }).toList();
    }

    public void deleteComment(Long postId, Long commentId, Long requesterId) {
        Post post = postRepository.findById(postId).orElseThrow( () -> new RuntimeException("Post not found"));
        Comment comment = commentRepository.findByIdAndPostId(commentId, postId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        if (!requesterId.equals(comment.getAuthorId()) &&
                !membershipRepository.existsBySuberidtIdAndUserIdAndOwnerTrue(post.getSuberidt().getId(), requesterId)) {
            throw new RuntimeException("You are not allowed to delete this comment");
        }
        commentRepository.delete(comment);
    }

    public String addReaction(ReactionRequestDTO reactionRequestDTO, Long commentId, Long userId) {
        Comment comment = commentRepository.findById(commentId).orElseThrow( () -> new RuntimeException("Comment not found"));
        Optional<Reaction> existingReactionOpt = reactionRepository.findByCommentIdAndUserId(commentId, userId);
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
            Reaction reaction = new Reaction(comment, userId, reactionRequestDTO.reaction());
            reactionRepository.save(reaction);
            return "Reaction has been added as " + reaction.getReactionType();
        }
    }
}
