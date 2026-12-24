package com.combos.TaskManager.dto.ProjectMemberDTO;

import com.combos.TaskManager.entity.enums.ProjectRole;
import jakarta.validation.constraints.NotNull;

public record ProjectMemberUpdateDTO(
        @NotNull ProjectRole role
) {
}
