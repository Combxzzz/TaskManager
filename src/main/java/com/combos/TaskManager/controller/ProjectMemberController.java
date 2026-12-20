package com.combos.TaskManager.controller;

import com.combos.TaskManager.dto.ProjectMemberDTO.ProjectMemberRequestDTO;
import com.combos.TaskManager.dto.ProjectMemberDTO.ProjectMemberResponseDTO;
import com.combos.TaskManager.service.ProjectMemberService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/project_members")
public class ProjectMemberController {
    private final ProjectMemberService projectMemberService;

    public ProjectMemberController(ProjectMemberService projectMemberService) {
        this.projectMemberService = projectMemberService;
    }

    @PostMapping
    public ResponseEntity<ProjectMemberResponseDTO> addMember(
            @RequestBody @Valid ProjectMemberRequestDTO request,
            @RequestHeader("X-User-Id") Long requesterId
    ) {
        ProjectMemberResponseDTO added = projectMemberService.addMember(requesterId, request);
        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{projectId}/members/{userId}")
                .buildAndExpand(request.projectId(), added.user().id())
                .toUri();

        return ResponseEntity.created(uri).body(added);
    }

    @GetMapping("/{projectId}/members")
    public List<ProjectMemberResponseDTO> findAllByProjectId(@PathVariable Long projectId) {
        return projectMemberService.findAllByProjectId(projectId);
    }

    @GetMapping("/{projectId}/members/{userId}")
    public ProjectMemberResponseDTO findByProjectIdAndUserId(
            @PathVariable Long projectId,
            @PathVariable Long userId
    ) {
        return projectMemberService.findByProjectIdAndUserId(projectId, userId);
    }

    @DeleteMapping("/{projectId}/members/{memberId}")
    public ResponseEntity<Void> deleteMemberById(
            @RequestHeader("X-User-Id") Long requesterId,
            @PathVariable Long projectId,
            @PathVariable Long memberId
    ) {
        projectMemberService.deleteMemberById(requesterId, memberId, projectId);

        return ResponseEntity.noContent().build();
    }
}
