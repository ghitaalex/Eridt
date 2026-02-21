package com.eridt.core.suberidt;

import com.eridt.core.suberidt.dtos.SuberidtRequestDTO;
import com.eridt.core.suberidt.dtos.SuberidtResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SuberidtService {
    private final SuberidtRepository repo;

    @Autowired
    public SuberidtService(SuberidtRepository repo) {
        this.repo = repo;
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
                ownerId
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
                suberidt.getOwnerId()
                )).toList();
    }
}
