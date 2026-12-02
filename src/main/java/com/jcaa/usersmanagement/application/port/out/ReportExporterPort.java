package com.jcaa.usersmanagement.application.port.out;

import java.io.IOException;
import java.nio.file.Path;

import com.jcaa.usersmanagement.application.model.ReportData;

public interface ReportExporterPort {

    String getFormat();

    Path export(ReportData reportData, Path outputPath) throws IOException;
}