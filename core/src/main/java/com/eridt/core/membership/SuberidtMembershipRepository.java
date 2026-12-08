package com.eridt.core.membership;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface SuberidtMembershipRepository extends JpaRepository<SuberidtMembership, Long> {
    Optional<SuberidtMembership> findBySuberidtIdAndUserId(Long suberidtId, Long userId);
    boolean existsBySuberidtIdAndUserIdAndOwnerTrue(Long suberidtId, Long userId);
    long countBySuberidtId(Long suberidtId);

    @Query(value = """
            SELECT membership.user_id AS "userId", account.username
            FROM suberidt_memberships membership
            LEFT JOIN users account ON account.id = membership.user_id
            WHERE membership.suberidt_id = :suberidtId AND membership.is_owner
            """, nativeQuery = true)
    Optional<CommunityOwner> findOwnerBySuberidtId(Long suberidtId);

    interface CommunityOwner {
        Long getUserId();
        String getUsername();
    }
}
