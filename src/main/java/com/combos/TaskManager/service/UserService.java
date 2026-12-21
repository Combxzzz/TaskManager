package com.combos.TaskManager.service;

import com.combos.TaskManager.dto.UserDTO.UserRequestDTO;
import com.combos.TaskManager.dto.UserDTO.UserResponseDTO;
import com.combos.TaskManager.dto.UserDTO.UserUpdateDTO;
import com.combos.TaskManager.entity.ProjectMember;
import com.combos.TaskManager.entity.User;
import com.combos.TaskManager.entity.enums.ProjectRole;
import com.combos.TaskManager.exception.DuplicateResourceException;
import com.combos.TaskManager.exception.InvalidOperationException;
import com.combos.TaskManager.exception.ResourceNotFoundException;
import com.combos.TaskManager.exception.UnauthorizedException;
import com.combos.TaskManager.mapper.UserMapper;
import com.combos.TaskManager.repository.CommentRepository;
import com.combos.TaskManager.repository.ProjectMemberRepository;
import com.combos.TaskManager.repository.TaskRepository;
import com.combos.TaskManager.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository repository;
    private final TaskRepository taskRepository;
    private final CommentRepository commentRepository;
    private final ProjectMemberRepository projectMemberRepository;

    public UserService(
            UserRepository repository,
            TaskRepository taskRepository,
            CommentRepository commentRepository,
            ProjectMemberRepository projectMemberRepository
    ) {
        this.repository = repository;
        this.taskRepository = taskRepository;
        this.commentRepository = commentRepository;
        this.projectMemberRepository = projectMemberRepository;
    }

    private User findUserById(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("User", "id", id)
        );
    }

    @Transactional
    public UserResponseDTO createUser(UserRequestDTO dto) {
        if (repository.existsByEmail(dto.email())) {
            throw new DuplicateResourceException("User", "email", dto.email());
        }

        if (repository.existsByNickname(dto.nickname())) {
            throw new DuplicateResourceException("User", "nickname", dto.nickname());
        }

        User user = UserMapper.toEntity(dto);
        user = repository.save(user);

        return UserMapper.toDTO(user);
    }

    public List<UserResponseDTO> findAll() {
        return repository.findAll().stream()
                .map(UserMapper::toDTO)
                .toList();
    }

    public UserResponseDTO findById(Long id) {
        User user = findUserById(id);

        return UserMapper.toDTO(user);
    }

    @Transactional
    public UserResponseDTO updateUser(Long requesterUserId, Long id, UserUpdateDTO dto) {
        User user = findUserById(id);

        if (!user.getId().equals(requesterUserId)) {
            throw new UnauthorizedException("update user", "You can only update your own account");
        }

        if (dto.name() != null) {
            if (dto.name().isBlank()) {
                throw new InvalidOperationException("update user", "Name cannot be blank");
            }
            user.setName(dto.name());
        }

        if (dto.nickname() != null) {
            if (dto.nickname().isBlank()) {
                throw new InvalidOperationException("update user", "Nickname cannot be blank");
            }
            if (!dto.nickname().equals(user.getNickname())) {
                if (repository.existsByNickname(dto.nickname())) {
                    throw new DuplicateResourceException("User", "nickname", dto.nickname());
                }

                user.setNickname(dto.nickname());
            }
        }

        if (dto.email() != null) {
            if (dto.email().isBlank()) {
                throw new InvalidOperationException("update user", "Email cannot be blank");
            }
            if (!dto.email().equals(user.getEmail())) {
                if (repository.existsByEmail(dto.email())) {
                    throw new DuplicateResourceException("User", "email", dto.email());
                }

                user.setEmail(dto.email());
            }
        }

        if (dto.password() != null) {
            if (dto.password().isBlank()) {
                throw new InvalidOperationException("update user", "Password cannot be blank");
            }
            user.setPassword(dto.password()); // TODO: Password encoder here
        }

        user = repository.save(user);

        return UserMapper.toDTO(user);
    }

    @Transactional
    public void deleteById(Long requesterUserId, Long id) {
        User user = findUserById(id);

        if (!user.getId().equals(requesterUserId)) {
            throw new UnauthorizedException("delete user", "You can only delete your own account");
        }

        List<ProjectMember> membership = user.getMemberships();

        boolean ownsAnyProject = membership.stream()
                .anyMatch(m -> m.getRole() == ProjectRole.OWNER);
        if (ownsAnyProject) {
            throw new InvalidOperationException(
                    "delete user",
                    "You must delete your owned projects before deleting your account"
            );
        }

        for (ProjectMember member : membership) {
            taskRepository.clearMemberFromTask(member.getId());
            commentRepository.clearMemberFromComments(member.getId());
        }

        projectMemberRepository.deleteAll(membership);
        repository.delete(user);
    }
}
