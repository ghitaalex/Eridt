package com.eridt.core.suberidt;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SuberidtRepository extends JpaRepository<Suberidt, Long> {
    boolean existsByName(String name);
    Optional<Suberidt> findById(Long id);
    List<Suberidt> findByNameContainingIgnoreCase(String name);
}
