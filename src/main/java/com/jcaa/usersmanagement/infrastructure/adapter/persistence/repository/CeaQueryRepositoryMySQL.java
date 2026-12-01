package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import com.jcaa.usersmanagement.application.service.dto.query.CeaQueryResultDto;
import com.jcaa.usersmanagement.application.port.out.CeaQueryRepositoryPort;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CeaQueryRepositoryMySQL implements CeaQueryRepositoryPort {

    private final Connection connection;

    @Override
    public CeaQueryResultDto findTfcsByStatus(final String status) {
        final String sql =
                """
                SELECT id, title, description, advisor_id, status, created_at
                FROM tfcs
                WHERE status = ?
                ORDER BY created_at DESC
                """;
        final List<String> headers =
                List.of("ID", "Title", "Description", "Advisor ID", "Status", "Created At");
        final List<List<String>> rows = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, status);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(
                            List.of(
                                    rs.getString("id"),
                                    rs.getString("title"),
                                    rs.getString("description"),
                                    rs.getString("advisor_id"),
                                    rs.getString("status"),
                                    formatTimestamp(rs.getTimestamp("created_at"))));
                }
            }
        } catch (final SQLException e) {
            throw new IllegalStateException(
                    "Database error executing Query 1 (TFCs by status): " + e.getMessage(), e);
        }

        return new CeaQueryResultDto(
                "Q1_TFCS_BY_STATUS", "TFCs Filtered by Status (" + status + ")", headers, rows);
    }

    @Override
    public CeaQueryResultDto findTfcsByStartYear(final int year) {
        final String sql =
                """
                SELECT id, title, description, status, created_at
                FROM tfcs
                WHERE YEAR(created_at) = ?
                ORDER BY created_at ASC
                """;
        final List<String> headers =
                List.of("ID", "Title", "Description", "Status", "Created At");
        final List<List<String>> rows = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, year);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(
                            List.of(
                                    rs.getString("id"),
                                    rs.getString("title"),
                                    rs.getString("description"),
                                    rs.getString("status"),
                                    formatTimestamp(rs.getTimestamp("created_at"))));
                }
            }
        } catch (final SQLException e) {
            throw new IllegalStateException(
                    "Database error executing Query 2 (TFCs by year): " + e.getMessage(), e);
        }

        return new CeaQueryResultDto(
                "Q2_TFCS_BY_YEAR", "TFCs Started in Year " + year, headers, rows);
    }

    @Override
    public CeaQueryResultDto findTfcsWithAdvisorByTeacherDni(final String teacherDni) {
        final String sql =
                """
                SELECT f.id AS tfc_id, f.title, f.status, t.dni AS teacher_dni, t.name AS teacher_name
                FROM tfcs f
                INNER JOIN teachers t ON f.advisor_id = t.id
                WHERE t.dni = ?
                ORDER BY f.id ASC
                """;
        final List<String> headers =
                List.of("TFC ID", "Title", "Status", "Teacher DNI", "Teacher Name");
        final List<List<String>> rows = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, teacherDni);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(
                            List.of(
                                    rs.getString("tfc_id"),
                                    rs.getString("title"),
                                    rs.getString("status"),
                                    rs.getString("teacher_dni"),
                                    rs.getString("teacher_name")));
                }
            }
        } catch (final SQLException e) {
            throw new IllegalStateException(
                    "Database error executing Query 3 (TFCs by teacher DNI): " + e.getMessage(), e);
        }

        return new CeaQueryResultDto(
                "Q3_TFCS_BY_TEACHER_DNI",
                "TFCs Supervised by Teacher DNI " + teacherDni,
                headers,
                rows);
    }

    @Override
    public CeaQueryResultDto countTfcsByTeacher() {
        final String sql =
                """
                SELECT t.id, t.dni, t.name, COUNT(f.id) AS total_tfcs
                FROM teachers t
                LEFT JOIN tfcs f ON t.id = f.advisor_id
                GROUP BY t.id, t.dni, t.name
                ORDER BY total_tfcs DESC, t.name ASC
                """;
        final List<String> headers = List.of("Teacher ID", "DNI", "Teacher Name", "Total TFCs");
        final List<List<String>> rows = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                rows.add(
                        List.of(
                                rs.getString("id"),
                                rs.getString("dni"),
                                rs.getString("name"),
                                String.valueOf(rs.getInt("total_tfcs"))));
            }
        } catch (final SQLException e) {
            throw new IllegalStateException(
                    "Database error executing Query 4 (TFC count per teacher): " + e.getMessage(),
                    e);
        }

        return new CeaQueryResultDto(
                "Q4_TFC_COUNT_PER_TEACHER", "Total TFCs Supervised per Teacher", headers, rows);
    }

    @Override
    public CeaQueryResultDto findTeachersWithMoreThanNTfcs(final int minTfcs) {
        final String sql =
                """
                SELECT t.id, t.dni, t.name, COUNT(f.id) AS total_tfcs
                FROM teachers t
                INNER JOIN tfcs f ON t.id = f.advisor_id
                GROUP BY t.id, t.dni, t.name
                HAVING COUNT(f.id) > ?
                ORDER BY total_tfcs DESC, t.name ASC
                """;
        final List<String> headers = List.of("Teacher ID", "DNI", "Teacher Name", "Total TFCs");
        final List<List<String>> rows = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, minTfcs);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(
                            List.of(
                                    rs.getString("id"),
                                    rs.getString("dni"),
                                    rs.getString("name"),
                                    String.valueOf(rs.getInt("total_tfcs"))));
                }
            }
        } catch (final SQLException e) {
            throw new IllegalStateException(
                    "Database error executing Query 5 (Teachers with > N TFCs): " + e.getMessage(),
                    e);
        }

        return new CeaQueryResultDto(
                "Q5_TEACHERS_MORE_THAN_N_TFCS",
                "Teachers Supervising More Than " + minTfcs + " TFC(s)",
                headers,
                rows);
    }

    private static String formatTimestamp(final Timestamp timestamp) {
        return timestamp == null ? "N/A" : timestamp.toLocalDateTime().toString();
    }
}