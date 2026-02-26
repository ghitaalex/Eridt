package com.eridt.core.post;

import com.eridt.core.comment.Comment;
import com.eridt.core.membership.SuberidtMembership;
import com.eridt.core.reaction.Reaction;
import com.eridt.core.suberidt.Suberidt;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "posts")
public class Post {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "author_id")
    private Long authorId;

    @Column(name = "author_name")
    private String authorName;

    @CreationTimestamp @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "suberidt_id")
    private Suberidt suberidt;

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Comment> comments = new ArrayList<>();

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reaction> reactions = new ArrayList<>();
    public Post() {}

    @OneToMany(mappedBy = "suberidt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SuberidtMembership> members = new ArrayList<>();

    public List<SuberidtMembership> getMembers() { return members; }
    public void setMembers(List<SuberidtMembership> members) { this.members = members; }

    public Post(String title, String content, Long authorId, String authorName, Suberidt suberidt) {
        this.title = title;
        this.content = content;
        this.authorId = authorId;
        this.authorName = authorName;
        this.suberidt = suberidt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Suberidt getSuberidt() {
        return suberidt;
    }

    public void setSuberidt(Suberidt suberidt) {
        this.suberidt = suberidt;
    }

    public List<com.eridt.core.comment.Comment> getComments() {
        return comments;
    }

    public void setComments(List<com.eridt.core.comment.Comment> comments) {
        this.comments = comments;
    }

    public List<Reaction> getReactions() {
        return reactions;
    }

    public void setReactions(List<Reaction> reactions) {
        this.reactions = reactions;
    }
}
