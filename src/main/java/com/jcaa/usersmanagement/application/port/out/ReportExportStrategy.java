package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.application.service.dto.query.CeaQueryResultDto;
import java.nio.file.Path;

public interface ReportExportStrategy {

    String formatKey();

    String fileExtension();

    Path export(CeaQueryResultDto result, Path outputDirectory);
}