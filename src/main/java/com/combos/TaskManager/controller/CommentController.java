package com.combos.TaskManager.controller;

import com.combos.TaskManager.dto.CommentDTO.CommentRequestDTO;
import com.combos.TaskManager.dto.CommentDTO.CommentResponseDTO;
import com.combos.TaskManager.dto.CommentDTO.CommentUpdateDTO;
import com.combos.TaskManager.service.CommentService;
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
@RequestMapping("/api/projects/{projectId}/tasks/{taskId}/comments")
public class CommentController {
    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    public ResponseEntity<CommentResponseDTO> createComment(
            @RequestBody @Valid CommentRequestDTO request,
            @RequestHeader("X-User-Id") Long requesterUserId,
            @PathVariable Long projectId,
            @PathVariable Long taskId
    ) {
        CommentResponseDTO created = commentService.createComment(
                request,
                requesterUserId,
                projectId,
                taskId
        );

        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{commentId}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(uri).body(created);
    }

    @GetMapping
    public List<CommentResponseDTO> findAllByTaskId(
            @PathVariable Long projectId,
            @PathVariable Long taskId
    ) {
        return commentService.findAllByTaskId(projectId, taskId);
    }

    @GetMapping("/{commentId}")
    public CommentResponseDTO findById(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @PathVariable Long commentId
    ) {
        return commentService.findById(projectId, taskId, commentId);
    }

    @PutMapping("/{commentId}")
    public ResponseEntity<CommentResponseDTO> updateComment(
            @RequestBody @Valid CommentUpdateDTO request,
            @RequestHeader("X-User-Id") Long requesterUserId,
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @PathVariable Long commentId
    ) {
        CommentResponseDTO updated = commentService.updateComment(
                request,
                requesterUserId,
                projectId,
                taskId,
                commentId
        );

        return ResponseEntity.ok().body(updated);
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @RequestHeader("X-User-Id") Long requesterUserId,
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @PathVariable Long commentId
    ) {
        commentService.deleteComment(
                requesterUserId,
                projectId,
                taskId,
                commentId
        );

        return ResponseEntity.noContent().build();
    }
}
