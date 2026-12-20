package com.combos.TaskManager.controller;

import com.combos.TaskManager.dto.ProjectDTO.ProjectRequestDTO;
import com.combos.TaskManager.dto.ProjectDTO.ProjectResponseDTO;
import com.combos.TaskManager.dto.ProjectDTO.ProjectUpdateDTO;
import com.combos.TaskManager.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    public ResponseEntity<ProjectResponseDTO> createProject(
            @RequestHeader("X-User-Id") Long requesterId ,
            @RequestBody @Valid ProjectRequestDTO request
    ) {
        ProjectResponseDTO created = projectService.createProject(requesterId, request);
        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(uri).body(created);
    }

    @GetMapping
    public List<ProjectResponseDTO> findAll() {
        return projectService.findAll();
    }

    @GetMapping("/{id}")
    public ProjectResponseDTO findById(@PathVariable Long id) {
        return projectService.findById(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> updateProject(
            @RequestHeader("X-User-Id") Long requesterId,
            @PathVariable("id") Long projectId,
            @RequestBody @Valid ProjectUpdateDTO request
    ) {
        ProjectResponseDTO updated = projectService.updateProject(requesterId, projectId, request);

        return ResponseEntity.ok().body(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(
            @RequestHeader("X-User-Id") Long requesterId,
            @PathVariable Long id
    ) {
        projectService.deleteById(requesterId, id);

        return ResponseEntity.noContent().build();
    }
}
