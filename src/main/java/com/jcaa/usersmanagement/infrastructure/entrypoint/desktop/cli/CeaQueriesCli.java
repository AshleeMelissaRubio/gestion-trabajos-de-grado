package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli;

import com.jcaa.usersmanagement.application.service.ReportExportService;
import com.jcaa.usersmanagement.application.service.ReportNotificationService;
import com.jcaa.usersmanagement.application.service.dto.query.CeaQueryResultDto;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.CeaQueryController;
import java.nio.file.Path;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class CeaQueriesCli {

    private static final String BORDER =
            "  ============================================================";

    private final CeaQueryController controller;
    private final ReportExportService exportService;
    private final ReportNotificationService notificationService;
    private final ConsoleIO console;

    private CeaQueryResultDto lastResult;
    private String lastExportedFormat;

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            final int choice = console.readInt("\n  Select a query option: ");

            try {
                switch (choice) {
                    case 1 -> executeQuery1ByStatus();
                    case 2 -> executeQuery2ByYear();
                    case 3 -> executeQuery3ByTeacherDni();
                    case 4 -> executeQuery4CountPerTeacher();
                    case 5 -> executeQuery5TeachersMoreThanN();
                    case 6 -> exportLastResult();
                    case 7 -> notifyLastExportedReport();
                    case 0 -> {
                        console.println("  Returning to Main Menu...");
                        running = false;
                    }
                    default -> console.println("  Invalid option. Please try again.");
                }
            } catch (final IllegalArgumentException | IllegalStateException e) {
                console.println("  [Notice] " + e.getMessage());
            } catch (final RuntimeException e) {
                console.println("  [System Error] Could not complete operation: " + e.getMessage());
                console.println("  Returning safely to CEA Queries menu...");
            }
        }
    }

    private void executeQuery1ByStatus() {
        final String status =
                console.readRequired("  Enter TFC status (PROPOSED / APPROVED / REJECTED): ");
        renderResult(controller.findTfcsByStatus(status));
    }

    private void executeQuery2ByYear() {
        final int year = console.readInt("  Enter start year (e.g., 2026): ");
        renderResult(controller.findTfcsByStartYear(year));
    }

    private void executeQuery3ByTeacherDni() {
        final String dni = console.readRequired("  Enter Teacher DNI (e.g., 1047456123): ");
        renderResult(controller.findTfcsByTeacherDni(dni));
    }

    private void executeQuery4CountPerTeacher() {
        renderResult(controller.countTfcsByTeacher());
    }

    private void executeQuery5TeachersMoreThanN() {
        final int minTfcs = console.readInt("  Enter minimum TFC threshold N (e.g., 1): ");
        renderResult(controller.findTeachersWithMoreThanNTfcs(minTfcs));
    }

    private void exportLastResult() {
        if (lastResult == null) {
            console.println("  [Notice] Execute at least one query (options 1-5) before exporting.");
            return;
        }
        final String format = console.readRequired("  Enter export format (JSON / EXCEL / PDF): ");
        final Path exportedPath = exportService.exportReport(lastResult, format);
        this.lastExportedFormat = format.trim().toUpperCase();

        console.println();
        console.println("  [Export Status] SUCCESS -> File saved at: " + exportedPath);

        final String sendMail =
                console.readRequired("  Do you want to send an email notification now? (Y/N): ");
        if ("Y".equalsIgnoreCase(sendMail.trim()) || "S".equalsIgnoreCase(sendMail.trim())) {
            sendNotificationSafely(lastResult, lastExportedFormat);
        } else {
            console.println("  [Notification Status] SKIPPED -> Exported file preserved.");
        }
    }

    private void notifyLastExportedReport() {
        if (lastResult == null || lastExportedFormat == null) {
            console.println(
                    "  [Notice] Run a query (1-5) and export it (6) before sending a notification.");
            return;
        }
        sendNotificationSafely(lastResult, lastExportedFormat);
    }

    private void sendNotificationSafely(final CeaQueryResultDto result, final String format) {
        final String recipient =
                console.readRequired("  Enter recipient email address for notification: ");
        try {
            notificationService.notifyReportGenerated(recipient, result, format);
            console.println(
                    "  [Notification Status] SUCCESS -> Email sent to: " + recipient.trim());
        } catch (final RuntimeException e) {
            console.println(
                    "  [Notification Status] FAILED -> Could not send email ("
                            + e.getMessage()
                            + ").");
            console.println(
                    "  [Recovery] Your exported report file was preserved safely in reports/.");
        }
    }

    private void renderResult(final CeaQueryResultDto result) {
        this.lastResult = result;
        this.lastExportedFormat = null;
        console.println();
        console.println(BORDER);
        console.println("  REPORT: " + result.queryTitle());
        console.println("  Total records found: " + result.totalRecords());
        console.println(BORDER);

        if (result.rows().isEmpty()) {
            console.println("  No records matched the given criteria.");
            console.println(BORDER);
            return;
        }

        console.println("  " + String.join(" | ", result.headers()));
        console.println("  ------------------------------------------------------------");
        for (final List<String> row : result.rows()) {
            console.println("  " + String.join(" | ", row));
        }
        console.println(BORDER);
    }

    private void printMenu() {
        console.println();
        console.println(BORDER);
        console.println("    CEA Analytical Queries & Report Export (TFC & Teachers)");
        console.println(BORDER);
        console.println("    [1] Query 1: TFCs by status (PROPOSED / APPROVED / REJECTED)");
        console.println("    [2] Query 2: TFCs by start year");
        console.println("    [3] Query 3: TFCs with advisor details by teacher DNI (JOIN)");
        console.println("    [4] Query 4: Total TFCs supervised per teacher (LEFT JOIN + COUNT)");
        console.println("    [5] Query 5: Teachers supervising more than N TFCs (HAVING)");
        console.println("    [6] Export last query result (JSON / EXCEL / PDF)");
        console.println("    [7] Notify last exported report via SMTP email");
        console.println("    [0] Back to Main Menu");
        console.println(BORDER);
    }
}