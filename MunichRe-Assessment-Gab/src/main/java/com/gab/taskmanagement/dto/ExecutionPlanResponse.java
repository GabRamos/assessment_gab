package com.gab.taskmanagement.dto;

import java.util.List;

public record ExecutionPlanResponse(
        int availableMinutes,
        int usedMinutes,
        int remainingMinutes,
        List<TaskResponse> tasks
) {
}
