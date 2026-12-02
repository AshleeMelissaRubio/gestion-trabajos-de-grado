package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.out.ReportExportStrategy;
import com.jcaa.usersmanagement.application.service.dto.query.CeaQueryResultDto;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ReportExportService {

    private static final Path DEFAULT_OUTPUT_DIR = Paths.get("reports");

    private final Map<String, ReportExportStrategy> strategies;

    public ReportExportService(final List<ReportExportStrategy> strategyList) {
        this.strategies =
                strategyList.stream()
                        .collect(
                                Collectors.toUnmodifiableMap(
                                        s -> s.formatKey().toUpperCase(), Function.identity()));
    }

    public Path exportReport(final CeaQueryResultDto result, final String format) {
        if (result == null) {
            throw new IllegalStateException("No query result available to export. Run a query first.");
        }
        if (format == null || format.isBlank()) {
            throw new IllegalArgumentException("Export format cannot be empty.");
        }
        final ReportExportStrategy strategy = strategies.get(format.trim().toUpperCase());
        if (strategy == null) {
            throw new IllegalArgumentException(
                    "Unsupported export format '" + format + "'. Available: " + strategies.keySet());
        }

        try {
            Files.createDirectories(DEFAULT_OUTPUT_DIR);
        } catch (final IOException e) {
            throw new IllegalStateException(
                    "Could not create reports output directory: " + e.getMessage(), e);
        }

        return strategy.export(result, DEFAULT_OUTPUT_DIR);
    }
}