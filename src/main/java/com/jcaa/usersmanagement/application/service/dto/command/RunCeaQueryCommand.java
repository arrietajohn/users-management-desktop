package com.jcaa.usersmanagement.application.service.dto.command;

import com.jcaa.usersmanagement.domain.enums.CeaQuery;
import jakarta.validation.constraints.NotNull;

public record RunCeaQueryCommand(
    @NotNull(message = "query must not be null") CeaQuery query, String parameter) {}
