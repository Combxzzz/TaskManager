package com.combos.TaskManager.service;

import com.combos.TaskManager.dto.ProjectDTO.ProjectRequestDTO;
import com.combos.TaskManager.dto.ProjectDTO.ProjectResponseDTO;
import com.combos.TaskManager.dto.ProjectDTO.ProjectUpdateDTO;
import com.combos.TaskManager.entity.Project;
import com.combos.TaskManager.entity.ProjectMember;
import com.combos.TaskManager.entity.User;
import com.combos.TaskManager.entity.enums.ProjectRole;
import com.combos.TaskManager.exception.InvalidOperationException;
import com.combos.TaskManager.exception.ResourceNotFoundException;
import com.combos.TaskManager.exception.UnauthorizedException;
import com.combos.TaskManager.mapper.ProjectMapper;
import com.combos.TaskManager.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;

    public ProjectService(ProjectRepository projectRepository, UserRepository userRepository,
                          ProjectMemberRepository projectMemberRepository, CommentRepository commentRepository, TaskRepository taskRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.commentRepository = commentRepository;
        this.taskRepository = taskRepository;
    }

    private Project findProjectById(Long id) {
        return projectRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Project", "id", id)
        );
    }

    private User findUserById(Long id) {
        return userRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("User", "id", id)
        );
    }

    private ProjectMember findMembershipByProjectAndUser(Long projectId, Long userId) {
        return projectMemberRepository.findByProjectIdAndUserId(projectId, userId).orElseThrow(
                () -> new UnauthorizedException(
                        "access project",
                        "You must be a member of this project"
                )
        );
    }

    private boolean canManageProject(ProjectRole role) {
        return role == ProjectRole.OWNER || role == ProjectRole.ADMIN;
    }

    private boolean isProjectOwner(ProjectRole role) {
        return role == ProjectRole.OWNER;
    }

    @Transactional
    public ProjectResponseDTO createProject(Long requesterUserId, ProjectRequestDTO dto) {
        User user = findUserById(requesterUserId);

        Project project = ProjectMapper.toEntity(dto);
        project = projectRepository.save(project);

        ProjectMember member = new ProjectMember();
        member.setUser(user);
        member.setProject(project);
        member.setRole(ProjectRole.OWNER);
        projectMemberRepository.save(member);

        return ProjectMapper.toDTO(project);
    }

    public List<ProjectResponseDTO> findAll() {
        return projectRepository.findAll().stream()
                .map(ProjectMapper::toDTO)
                .toList();
    }

    public ProjectResponseDTO findById(Long id) {
        Project project = findProjectById(id);

        return ProjectMapper.toDTO(project);
    }

    public List<ProjectResponseDTO> findAllByUserId(Long userId) {
        findUserById(userId);
        return projectRepository.findByMembers_User_Id(userId).stream()
                .map(ProjectMapper::toDTO)
                .toList();
    }

    @Transactional
    public ProjectResponseDTO updateProject(Long requesterUserId, Long projectId, ProjectUpdateDTO dto) {
        Project project = findProjectById(projectId);
        ProjectMember requester = findMembershipByProjectAndUser(projectId, requesterUserId);

        if (!canManageProject(requester.getRole())) {
            throw new UnauthorizedException("update project", "Only owners or admins can update this project");
        }

        if (dto.name() != null) {
            if (dto.name().isBlank()) {
                throw new InvalidOperationException("update project", "Name cannot be blank");
            }
            project.setName(dto.name());
        }

        if (dto.description() != null) {
            if (dto.description().isBlank()) {
                throw new InvalidOperationException("update project", "Description cannot be blank");
            }
            project.setDescription(dto.description());
        }

        project = projectRepository.save(project);

        return ProjectMapper.toDTO(project);
    }

    @Transactional
    public void deleteById(Long requesterUserId, Long projectId) {
        findProjectById(projectId);
        ProjectMember requester = findMembershipByProjectAndUser(projectId, requesterUserId);

        if (!isProjectOwner(requester.getRole())) {
            throw new UnauthorizedException("delete project", "Only owners can delete this project");
        }

        commentRepository.deleteByProjectId(projectId);
        taskRepository.deleteByProjectId(projectId);
        projectMemberRepository.deleteByProjectId(projectId);
        projectRepository.deleteById(projectId);
    }
}
