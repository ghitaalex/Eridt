package com.eridt.core.suberidt;

import com.eridt.core.membership.SuberidtMembership;
import com.eridt.core.membership.SuberidtMembershipRepository;
import com.eridt.core.suberidt.dtos.SuberidtRequestDTO;
import com.eridt.core.suberidt.dtos.SuberidtResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class SuberidtService {
    private final SuberidtRepository repo;
    private final SuberidtMembershipRepository membershipRepo;

    @Autowired
    public SuberidtService(SuberidtRepository repo, SuberidtMembershipRepository membershipRepo) {
        this.repo = repo;
        this.membershipRepo = membershipRepo;
    }

    @Transactional
    public SuberidtResponseDTO createSuberidt(SuberidtRequestDTO requestDTO, Long ownerId, String username) {
        if (repo.existsByName(requestDTO.name())) {
            throw new RuntimeException("Suberidt name already exists");
        }

        Suberidt saved = repo.save(new Suberidt(requestDTO.name(), requestDTO.topic()));
        membershipRepo.save(new SuberidtMembership(saved, ownerId, true));

        return new SuberidtResponseDTO(
                saved.getId(),
                saved.getName(),
                saved.getTopic(),
                username,
                ownerId,
                1L
        );
    }

    public void deleteSuberidt(Long id, Long requesterId) {
        Suberidt suberidt = repo.findById(id).orElseThrow(() -> new RuntimeException("Suberidt not found"));
        if (!membershipRepo.existsBySuberidtIdAndUserIdAndOwnerTrue(id, requesterId)) {
            throw new RuntimeException("Suberidt owner id does not match");
        }
        repo.delete(suberidt);
    }

    public List<SuberidtResponseDTO> getAllSuberidts() {
        return repo.findAll().stream().map(this::toResponse).toList();
    }

    public List<SuberidtResponseDTO> searchSuberidts(String query){
        return repo.findByNameContainingIgnoreCase(query).stream().map(this::toResponse).toList();
    }

    private SuberidtResponseDTO toResponse(Suberidt suberidt) {
        var owner = membershipRepo.findOwnerBySuberidtId(suberidt.getId());
        return new SuberidtResponseDTO(suberidt.getId(), suberidt.getName(), suberidt.getTopic(),
                owner.map(SuberidtMembershipRepository.CommunityOwner::getUsername).orElse(null),
                owner.map(SuberidtMembershipRepository.CommunityOwner::getUserId).orElse(null),
                membershipRepo.countBySuberidtId(suberidt.getId()));
    }

    public String joinOrLeaveSuberidt(Long suberidtId, Long userId) {
        Suberidt suberidt = repo.findById(suberidtId).orElseThrow(() -> new RuntimeException("Suberidt not found"));

        Optional<SuberidtMembership> membership =  membershipRepo.findBySuberidtIdAndUserId(suberidtId, userId);

        if (membership.isPresent()) {
            SuberidtMembership existing = membership.get();
            if (existing.isOwner()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "The community owner cannot leave");
            }
            membershipRepo.delete(existing);
            return "Successfully left " +  suberidt.getName();
        }
        membershipRepo.save(new SuberidtMembership(suberidt, userId, false));
        return "Successfully joined " + suberidt.getName();
    }

    public Boolean checkStatusMembership(Long suberidtId, Long userId) {
        return membershipRepo.findBySuberidtIdAndUserId(suberidtId, userId).isPresent();
    }
}
