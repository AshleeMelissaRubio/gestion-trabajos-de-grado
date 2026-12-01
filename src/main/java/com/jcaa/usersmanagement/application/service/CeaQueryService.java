package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.service.dto.query.CeaQueryResultDto;
import com.jcaa.usersmanagement.application.port.out.CeaQueryRepositoryPort;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CeaQueryService {

    private static final Set<String> VALID_STATUSES = Set.of("PROPOSED", "APPROVED", "REJECTED");

    private final CeaQueryRepositoryPort repositoryPort;

    public CeaQueryResultDto getTfcsByStatus(final String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Status cannot be empty.");
        }
        final String normalized = status.trim().toUpperCase();
        if (!VALID_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException(
                    "Invalid status. Allowed values: " + VALID_STATUSES);
        }
        return repositoryPort.findTfcsByStatus(normalized);
    }

    public CeaQueryResultDto getTfcsByStartYear(final int year) {
        if (year < 2000 || year > 2100) {
            throw new IllegalArgumentException("Year must be between 2000 and 2100.");
        }
        return repositoryPort.findTfcsByStartYear(year);
    }

    public CeaQueryResultDto getTfcsByTeacherDni(final String dni) {
        if (dni == null || dni.isBlank()) {
            throw new IllegalArgumentException("Teacher DNI cannot be empty.");
        }
        return repositoryPort.findTfcsWithAdvisorByTeacherDni(dni.trim());
    }

    public CeaQueryResultDto getTfcCountPerTeacher() {
        return repositoryPort.countTfcsByTeacher();
    }

    public CeaQueryResultDto getTeachersWithMoreThanNTfcs(final int minTfcs) {
        if (minTfcs < 0) {
            throw new IllegalArgumentException("Minimum TFC count cannot be negative.");
        }
        return repositoryPort.findTeachersWithMoreThanNTfcs(minTfcs);
    }

    public List<String> availableStatuses() {
        return List.of("PROPOSED", "APPROVED", "REJECTED");
    }
}