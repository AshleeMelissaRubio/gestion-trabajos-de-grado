package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.application.service.dto.query.CeaQueryResultDto;

public interface CeaQueryRepositoryPort {

    CeaQueryResultDto findTfcsByStatus(String status);

    CeaQueryResultDto findTfcsByStartYear(int year);

    CeaQueryResultDto findTfcsWithAdvisorByTeacherDni(String teacherDni);

    CeaQueryResultDto countTfcsByTeacher();

    CeaQueryResultDto findTeachersWithMoreThanNTfcs(int minTfcs);
}