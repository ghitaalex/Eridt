package com.eridt.core.post;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findBySuberidtId(Long id);

    @Query("select p from Post p join p.suberidt s join s.members m where m.userId = :userId ORDER BY p.createdAt DESC ")
    List<Post> getPersonalizedFeedForUser(Long userId);

    List<Post> findByTitleContainingIgnoreCase(String name);
}
