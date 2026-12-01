package com.jcaa.usersmanagement.application.service.dto.query;

import java.util.List;

public record CeaQueryResultDto(
        String queryCode,
        String queryTitle,
        List<String> headers,
        List<List<String>> rows) {

    public int totalRecords() {
        return rows == null ? 0 : rows.size();
    }
}