package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.command.RunCeaQueryCommand;
import com.jcaa.usersmanagement.domain.model.QueryResultModel;

public interface RunCeaQueryUseCase {
  QueryResultModel execute(RunCeaQueryCommand command);
}
