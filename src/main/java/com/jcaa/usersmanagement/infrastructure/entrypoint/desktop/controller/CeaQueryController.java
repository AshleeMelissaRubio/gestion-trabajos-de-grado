package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller;

import com.jcaa.usersmanagement.application.service.dto.query.CeaQueryResultDto;
import com.jcaa.usersmanagement.application.service.CeaQueryService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CeaQueryController {

    private final CeaQueryService queryService;

    public CeaQueryResultDto findTfcsByStatus(final String status) {
        return queryService.getTfcsByStatus(status);
    }

    public CeaQueryResultDto findTfcsByStartYear(final int year) {
        return queryService.getTfcsByStartYear(year);
    }

    public CeaQueryResultDto findTfcsByTeacherDni(final String dni) {
        return queryService.getTfcsByTeacherDni(dni);
    }

    public CeaQueryResultDto countTfcsByTeacher() {
        return queryService.getTfcCountPerTeacher();
    }

    public CeaQueryResultDto findTeachersWithMoreThanNTfcs(final int minTfcs) {
        return queryService.getTeachersWithMoreThanNTfcs(minTfcs);
    }
}