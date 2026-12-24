package com.combos.TaskManager.service;

import com.combos.TaskManager.dto.ProjectMemberDTO.ProjectMemberRequestDTO;
import com.combos.TaskManager.dto.ProjectMemberDTO.ProjectMemberResponseDTO;
import com.combos.TaskManager.dto.ProjectMemberDTO.ProjectMemberUpdateDTO;
import com.combos.TaskManager.entity.*;
import com.combos.TaskManager.entity.enums.ProjectRole;
import com.combos.TaskManager.exception.DuplicateResourceException;
import com.combos.TaskManager.exception.InvalidOperationException;
import com.combos.TaskManager.exception.ResourceNotFoundException;
import com.combos.TaskManager.exception.UnauthorizedException;
import com.combos.TaskManager.mapper.ProjectMemberMapper;
import com.combos.TaskManager.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProjectMemberService {

    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final CommentRepository commentRepository;


    public ProjectMemberService(ProjectMemberRepository projectMemberRepository,
                                UserRepository userRepository,
                                ProjectRepository projectRepository, TaskRepository taskRepository, CommentRepository commentRepository) {
        this.projectMemberRepository = projectMemberRepository;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.commentRepository = commentRepository;
    }

    private User findUserById(Long id) {
        return userRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("User", "id", id)
        );
    }

    private Project findProjectById(Long id) {
        return projectRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Project", "id", id)
        );
    }

    private ProjectMember findMembershipByProjectAndUser(Long projectId, Long userId) {
        return projectMemberRepository.findByProjectIdAndUserId(projectId, userId).orElseThrow(
                () -> new UnauthorizedException(
                        "access project members",
                        "You must be a member of this project"
                )
        );
    }

    private ProjectMember findByProjectIdAndId(Long projectId, Long memberId) {
        return projectMemberRepository.findByProjectIdAndId(projectId, memberId).orElseThrow(
                () -> new ResourceNotFoundException(
                        String.format(
                                "ProjectMember with id: %s not found in Project with id: %s",
                                memberId, projectId
                        )
                )
        );
    }

    private boolean canManageMembers(ProjectRole role) {
        return role == ProjectRole.OWNER || role == ProjectRole.ADMIN;
    }

    private void checkIfCanRemoveMember(ProjectMember requester, ProjectMember target) {
        if (requester.getId().equals(target.getId())) {
            throw new InvalidOperationException(
                    "remove member",
                    "Cannot remove yourself"
            );
        }

        switch (requester.getRole()) {
            case OWNER -> {
                if (target.getRole() == ProjectRole.OWNER) {
                    throw new UnauthorizedException(
                            "remove member",
                            "Cannot remove another owner"
                    );
                }
            }
            case ADMIN -> {
                if (target.getRole() != ProjectRole.MEMBER) {
                    throw new UnauthorizedException(
                            "remove member",
                            "Admins can only remove members"
                    );
                }
            }
            case MEMBER ->
                throw new UnauthorizedException(
                        "remove member",
                        "Only the owner or the admins of the project have permission to remove members"
                );
        }
    }

    @Transactional
    public ProjectMemberResponseDTO addMember(Long requesterUserId, ProjectMemberRequestDTO dto) {
        User user = findUserById(dto.userId());
        Project project = findProjectById(dto.projectId());
        ProjectMember requester = findMembershipByProjectAndUser(dto.projectId(), requesterUserId);

        if (!canManageMembers(requester.getRole())) {
            throw new UnauthorizedException(
                    "add member",
                    "Only owners or admins can add members to this project"
            );
        }

        if (projectMemberRepository.existsByUserAndProject(user, project)) {
            throw new DuplicateResourceException("ProjectMember", "userId", dto.userId());
        }

        ProjectMember member = ProjectMemberMapper.toEntity(dto, project, user);

        member = projectMemberRepository.save(member);

        return ProjectMemberMapper.toDTO(member);
    }

    public List<ProjectMemberResponseDTO> findAllByProjectId(Long projectId) {
        return projectMemberRepository.findByProjectId(projectId).stream()
                .map(ProjectMemberMapper::toDTO)
                .toList();
    }

    public ProjectMemberResponseDTO findByProjectIdAndMemberId(Long projectId, Long memberId) {
        ProjectMember member = findByProjectIdAndId(projectId, memberId);

        return ProjectMemberMapper.toDTO(member);
    }

    @Transactional
    public ProjectMemberResponseDTO updateMemberRole(
            Long requesterUserId,
            Long memberId,
            Long projectId,
            ProjectMemberUpdateDTO request
    ) {
        ProjectMember requester = findMembershipByProjectAndUser(projectId, requesterUserId);
        ProjectMember member = findByProjectIdAndId(projectId, memberId);

        if (requester.getRole() != ProjectRole.OWNER) {
            throw new UnauthorizedException(
                    "update project member",
                    "Requester must be a project owner"
            );
        }

        if (requester.getId().equals(member.getId())) {
            throw new InvalidOperationException(
                    "update project member",
                    "Cannot update your own role"
            );
        }

        if (request.role() == member.getRole()) {
            throw new InvalidOperationException(
                    "update project member",
                    "Member already has this role"
            );
        }

        if (request.role() == ProjectRole.OWNER) {
            throw new InvalidOperationException(
                    "update project member",
                    "Project must have only one owner"
            );
        }

        member.setRole(request.role());

        member = projectMemberRepository.save(member);

        return ProjectMemberMapper.toDTO(member);
    }

    @Transactional
    public void deleteMemberById(Long requesterUserId, Long memberId, Long projectId) {
        ProjectMember requester = findMembershipByProjectAndUser(projectId, requesterUserId);
        ProjectMember member = findByProjectIdAndId(projectId, memberId);

        checkIfCanRemoveMember(requester, member);

        taskRepository.clearMemberFromTask(member.getId());
        commentRepository.clearMemberFromComments(member.getId());
        projectMemberRepository.delete(member);
    }
}
