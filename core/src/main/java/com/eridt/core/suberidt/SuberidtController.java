package com.eridt.core.suberidt;

import com.eridt.core.suberidt.dtos.SuberidtRequestDTO;
import com.eridt.core.suberidt.dtos.SuberidtResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.swing.text.html.parser.Entity;
import java.util.List;

@RestController
@RequestMapping("/suberidts")
public class SuberidtController {
    private final SuberidtService suberidtService;
    public SuberidtController(SuberidtService suberidtService) {
        this.suberidtService = suberidtService;
    }

    @PostMapping
    public ResponseEntity<SuberidtResponseDTO> createSuberidt(@RequestBody SuberidtRequestDTO suberidtRequestDTO,
                                                              @RequestHeader("X-Auth-User-Id") Long userId,
                                                              @RequestHeader("X-Auth-User") String username) {
        SuberidtResponseDTO responseDTO = suberidtService.createSuberidt(suberidtRequestDTO, userId, username);

        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteSuberidt(@PathVariable Long suberidtId, @RequestHeader("X-Auth-User-Id") Long requesterId) {
        suberidtService.deleteSuberidt(suberidtId, requesterId);
        return ResponseEntity.ok("Suberidt deleted successfully");
    }

    @GetMapping("/all")
    public ResponseEntity<List<SuberidtResponseDTO>> getAll(){
        return ResponseEntity.ok(suberidtService.getAllSuberidts());
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<String> joinSuberidt(@PathVariable Long id, @RequestHeader("X-Auth-User-Id") Long requesterId) {
        String response = suberidtService.joinOrLeaveSuberidt(id, requesterId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<Boolean> checkStatus(
            @PathVariable Long id,
            @RequestHeader(value = "X-Auth-User-Id", required = false) Long requesterId) {

        if (requesterId == null) {
            return ResponseEntity.ok(false);
        }

        return ResponseEntity.ok(suberidtService.checkStatusMembership(id, requesterId));
    }
}
