package com.eridt.core.suberidt;

import com.eridt.core.membership.SuberidtMembership;
import com.eridt.core.membership.SuberidtMembershipRepository;
import com.eridt.core.suberidt.dtos.SuberidtRequestDTO;
import com.eridt.core.suberidt.dtos.SuberidtResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

    public SuberidtResponseDTO createSuberidt(SuberidtRequestDTO requestDTO, Long ownerId, String username) {
        if (repo.existsByName(requestDTO.name())) {
            throw new RuntimeException("Suberidt name already exists");
        }

        Suberidt suberidt = new Suberidt();
        suberidt.setOwnerId(ownerId);
        suberidt.setName(requestDTO.name());
        suberidt.setTopic(requestDTO.topic());
        suberidt.setOwnerName(username);
        Suberidt saved = repo.save(suberidt);

        return new SuberidtResponseDTO(
                saved.getId(),
                saved.getName(),
                saved.getTopic(),
                saved.getOwnerName(),
                ownerId,
                0L
        );
    }

    public void deleteSuberidt(Long id, Long requesterId) {
        Suberidt suberidt = repo.findById(id).orElseThrow(() -> new RuntimeException("Suberidt not found"));
        if (!suberidt.getOwnerId().equals(requesterId)) {
            throw new RuntimeException("Suberidt owner id does not match");
        }
        repo.delete(suberidt);
    }

    public List<SuberidtResponseDTO> getAllSuberidts() {
        List<Suberidt> suberidts = repo.findAll();
        return suberidts.stream()
                .map(suberidt -> new SuberidtResponseDTO(
                suberidt.getId(),
                suberidt.getName(),
                suberidt.getTopic(),
                suberidt.getOwnerName(),
                suberidt.getOwnerId(),
                        membershipRepo.countBySuberidtId(suberidt.getId())
                )).toList();
    }

    public List<SuberidtResponseDTO> searchSuberidts(String query){
        List<Suberidt> suberidts = repo.findByNameContainingIgnoreCase(query);
        return suberidts.stream()
                .map(suberidt -> new SuberidtResponseDTO(
                        suberidt.getId(),
                        suberidt.getName(),
                        suberidt.getTopic(),
                        suberidt.getOwnerName(),
                        suberidt.getOwnerId(),
                        membershipRepo.countBySuberidtId(suberidt.getId())
                )).toList();
    }

    public String joinOrLeaveSuberidt(Long suberidtId, Long userId) {
        Suberidt suberidt = repo.findById(suberidtId).orElseThrow(() -> new RuntimeException("Suberidt not found"));

        Optional<SuberidtMembership> membership =  membershipRepo.findBySuberidtIdAndUserId(suberidtId, userId);

        if (membership.isPresent()) {
            membershipRepo.delete(membership.get());
            return "Successfully left " +  suberidt.getName();
        }
        else {
            SuberidtMembership membership1 = new SuberidtMembership(suberidt, userId);
            membershipRepo.save(membership1);
            return "Successfully joined " +  suberidt.getName();
        }
    }

    public Boolean checkStatusMembership(Long suberidtId, Long userId) {
        return membershipRepo.findBySuberidtIdAndUserId(suberidtId, userId).isPresent();
    }
}
