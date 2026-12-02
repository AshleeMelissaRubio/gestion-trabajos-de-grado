package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExportStrategy;
import com.jcaa.usersmanagement.application.service.dto.query.CeaQueryResultDto;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class JsonReportExportStrategy implements ReportExportStrategy {

    private static final DateTimeFormatter FILE_TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    @Override
    public String formatKey() {
        return "JSON";
    }

    @Override
    public String fileExtension() {
        return "json";
    }

    @Override
    public Path export(final CeaQueryResultDto result, final Path outputDirectory) {
        final String timestamp = LocalDateTime.now().format(FILE_TS);
        final Path targetFile =
                outputDirectory.resolve(result.queryCode().toLowerCase() + "_" + timestamp + ".json");

        final StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"queryCode\": \"").append(escapeJson(result.queryCode())).append("\",\n");
        json.append("  \"queryTitle\": \"").append(escapeJson(result.queryTitle())).append("\",\n");
        json.append("  \"generatedAt\": \"").append(LocalDateTime.now()).append("\",\n");
        json.append("  \"totalRecords\": ").append(result.totalRecords()).append(",\n");
        json.append("  \"records\": [\n");

        final List<List<String>> rows = result.rows();
        final List<String> headers = result.headers();

        for (int r = 0; r < rows.size(); r++) {
            final List<String> row = rows.get(r);
            json.append("    {\n");
            for (int c = 0; c < headers.size(); c++) {
                final String key = escapeJson(headers.get(c));
                final String val = c < row.size() ? escapeJson(row.get(c)) : "";
                json.append("      \"").append(key).append("\": \"").append(val).append("\"");
                if (c < headers.size() - 1) {
                    json.append(",");
                }
                json.append("\n");
            }
            json.append("    }");
            if (r < rows.size() - 1) {
                json.append(",");
            }
            json.append("\n");
        }

        json.append("  ]\n");
        json.append("}\n");

        try {
            Files.writeString(targetFile, json.toString(), StandardCharsets.UTF_8);
            return targetFile.toAbsolutePath();
        } catch (final IOException e) {
            throw new IllegalStateException("Error generating JSON report: " + e.getMessage(), e);
        }
    }

    private static String escapeJson(final String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}