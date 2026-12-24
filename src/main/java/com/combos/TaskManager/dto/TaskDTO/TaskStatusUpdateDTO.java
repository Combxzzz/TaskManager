package com.combos.TaskManager.dto.TaskDTO;

import com.combos.TaskManager.entity.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TaskStatusUpdateDTO(
        @NotNull TaskStatus status
) {
}
