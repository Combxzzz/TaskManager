package com.combos.TaskManager.controller;

import com.combos.TaskManager.dto.TaskDTO.TaskRequestDTO;
import com.combos.TaskManager.dto.TaskDTO.TaskResponseDTO;
import com.combos.TaskManager.dto.TaskDTO.TaskStatusUpdateDTO;
import com.combos.TaskManager.dto.TaskDTO.TaskUpdateDTO;
import com.combos.TaskManager.entity.enums.TaskStatus;
import com.combos.TaskManager.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/tasks")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(
            @RequestHeader("X-User-Id") Long requesterId,
            @RequestBody @Valid TaskRequestDTO request,
            @PathVariable Long projectId
    ) {
        TaskResponseDTO created = taskService.createTask(request, requesterId, projectId);
        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(uri).body(created);
    }

    @GetMapping
    public List<TaskResponseDTO> findByProjectId(
            @PathVariable Long projectId
    ) {
        return taskService.findAllByProjectId(projectId);
    }

    @GetMapping("/{id}")
    public TaskResponseDTO findById(
            @PathVariable Long projectId,
            @PathVariable Long id
    ) {
        return taskService.findById(projectId, id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> updateTask(
            @RequestHeader("X-User-Id") Long requesterId,
            @RequestBody @Valid TaskUpdateDTO request,
            @PathVariable Long projectId,
            @PathVariable Long id
    ) {
        TaskResponseDTO updated = taskService.updateTask(request, requesterId, projectId, id);

        return ResponseEntity.ok().body(updated);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponseDTO> updateTaskStatus(
            @RequestHeader("X-User-Id") Long requesterId,
            @PathVariable Long id,
            @PathVariable Long projectId,
            @RequestBody TaskStatusUpdateDTO request
    ) {
        TaskResponseDTO updated = taskService.updateTaskStatus(request.status(), requesterId, projectId, id);

        return ResponseEntity.ok().body(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(
            @RequestHeader("X-User-Id") Long requesterId,
            @PathVariable Long projectId,
            @PathVariable Long id
    ) {
        taskService.deleteById(requesterId, projectId, id);

        return ResponseEntity.noContent().build();
    }
}
