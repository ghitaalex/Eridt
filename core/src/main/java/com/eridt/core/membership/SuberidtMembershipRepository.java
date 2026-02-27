package com.eridt.core.membership;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SuberidtMembershipRepository extends JpaRepository<SuberidtMembership, Long> {
    Optional<SuberidtMembership> findBySuberidtIdAndUserId(Long suberidtId, Long userId);
    long countBySuberidtId(Long suberidtId);
}
