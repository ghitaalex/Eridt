package com.eridt.core.membership;

import com.eridt.core.suberidt.Suberidt;

import java.util.Optional;

public interface SuberidtRepository {
    Optional<SuberidtMembership> findBySuberidtIdAndUserId(Long suberidtId, Long userId);
    long countBySuberidtId(Long suberidtId);
}
