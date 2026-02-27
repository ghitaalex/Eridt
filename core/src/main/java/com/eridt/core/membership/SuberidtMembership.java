package com.eridt.core.membership;

import com.eridt.core.suberidt.Suberidt;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "suberidt_memberships", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"suberidt_id", "user_id"})
})
public class SuberidtMembership {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "suberidt_id", nullable = false)
    private Suberidt suberidt;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @CreationTimestamp
    @Column(name = "joined_at")
    private LocalDateTime joinedAt;

    public SuberidtMembership() {}

    public SuberidtMembership(Suberidt suberidt, Long userId) {
        this.suberidt = suberidt;
        this.userId = userId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Suberidt getSuberidt() {
        return suberidt;
    }

    public void setSuberidt(Suberidt suberidt) {
        this.suberidt = suberidt;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}
