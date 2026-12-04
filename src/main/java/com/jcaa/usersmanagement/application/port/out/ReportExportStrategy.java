
package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.QueryResult;

import java.io.IOException;
import java.nio.file.Path;

public interface ReportExportStrategy {

    String extension();

    void export(QueryResult result, Path destination)
            throws IOException;
}
