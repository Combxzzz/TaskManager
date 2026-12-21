package com.combos.TaskManager.service;

import com.combos.TaskManager.dto.TaskDTO.TaskRequestDTO;
import com.combos.TaskManager.dto.TaskDTO.TaskResponseDTO;
import com.combos.TaskManager.dto.TaskDTO.TaskUpdateDTO;
import com.combos.TaskManager.entity.ProjectMember;
import com.combos.TaskManager.entity.Task;
import com.combos.TaskManager.entity.enums.ProjectRole;
import com.combos.TaskManager.entity.enums.TaskStatus;
import com.combos.TaskManager.exception.InvalidOperationException;
import com.combos.TaskManager.exception.ResourceNotFoundException;
import com.combos.TaskManager.exception.UnauthorizedException;
import com.combos.TaskManager.mapper.TaskMapper;
import com.combos.TaskManager.repository.CommentRepository;
import com.combos.TaskManager.repository.ProjectMemberRepository;
import com.combos.TaskManager.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TaskService {
    private final TaskRepository taskRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final CommentRepository commentRepository;

    public TaskService(TaskRepository taskRepository, ProjectMemberRepository projectMemberRepository, CommentRepository commentRepository) {
        this.taskRepository = taskRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.commentRepository = commentRepository;
    }

    private Task findTaskById(Long id, Long projectId) {
        Task task = taskRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Task", "id", id)
        );

        if (!task.getProject().getId().equals(projectId)) {
            throw new ResourceNotFoundException("Task", "id", id);
        }

        return task;
    }

    private boolean canModifyTask(Task task, Long requesterUserId) {
        boolean isOwner;
        if (task.getMember() != null) {
            isOwner = task.getMember().getUser().getId().equals(requesterUserId);
        } else {
            isOwner = false;
        }

        boolean isProjectManager = projectMemberRepository
                .findByProjectIdAndUserId(task.getProject().getId(), requesterUserId)
                .map(m -> m.getRole() == ProjectRole.ADMIN || m.getRole() == ProjectRole.OWNER)
                .orElse(false);

        return isOwner || isProjectManager;
    }

    @Transactional
    public TaskResponseDTO createTask(
            TaskRequestDTO dto,
            Long requesterUserId,
            Long projectId
    ) {
        ProjectMember member = projectMemberRepository
                .findByProjectIdAndUserId(projectId, requesterUserId)
                .orElseThrow(() -> new UnauthorizedException(
                        "create task",
                        "You must be a member of this project"
                ));

        Task task = TaskMapper.toEntity(dto);

        task.setMember(member);
        task.setProject(member.getProject());

        task = taskRepository.save(task);

        return TaskMapper.toDTO(task);
    }

    public List<TaskResponseDTO> findAllByProjectId(Long projectId) {
        return taskRepository.findByProjectId(projectId).stream()
                .map(TaskMapper::toDTO)
                .toList();
    }

    public TaskResponseDTO findById(Long projectId, Long id) {
        Task task = findTaskById(id, projectId);

        return TaskMapper.toDTO(task);
    }

    @Transactional
    public TaskResponseDTO updateTask(
            TaskUpdateDTO dto,
            Long requesterUserId,
            Long projectId,
            Long id
    ) {
        Task task = findTaskById(id, projectId);

        if (!canModifyTask(task, requesterUserId)) {
            throw new UnauthorizedException(
                    "update task",
                    "Only the task creator, project owner, or project admins can modify tasks"
            );
        }

        if (dto.name() != null) {
            if (dto.name().isBlank()) {
                throw new InvalidOperationException("update task", "Name cannot be blank");
            }
            task.setName(dto.name());
        }

        if (dto.description() != null) {
            if (dto.description().isBlank()) {
                throw new InvalidOperationException("update task", "Description cannot be blank");
            }
            task.setDescription(dto.description());
        }

        task = taskRepository.save(task);

        return TaskMapper.toDTO(task);
    }

    @Transactional
    public TaskResponseDTO updateTaskStatus(
            TaskStatus newStatus,
            Long requesterUserId,
            Long projectId,
            Long id
    ) {
        Task task = findTaskById(id, projectId);

        if (!canModifyTask(task, requesterUserId)) {
            throw new UnauthorizedException(
                    "update task status",
                    "Only the task creator, project owner, or project admins can modify this task"
            );
        }

        if (newStatus == null) {
            throw new InvalidOperationException("update task status", "Task status cannot be null");
        }

        task.setStatus(newStatus);

        task = taskRepository.save(task);

        return TaskMapper.toDTO(task);
    }

    @Transactional
    public void deleteById(
            Long requesterUserId,
            Long projectId,
            Long id
    ) {
        Task task = findTaskById(id, projectId);

        if (!canModifyTask(task, requesterUserId)) {
            throw new UnauthorizedException(
                    "delete task",
                    "Only the task creator, project owner, or project admins can delete this task"
            );
        }

        commentRepository.deleteByTaskId(id);
        taskRepository.delete(task);
    }
}
