package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.application.service.dto.query.CeaQueryResultDto;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ReportNotificationService {

    private static final DateTimeFormatter DISPLAY_TS =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final EmailSenderPort emailSenderPort;

    public void notifyReportGenerated(
            final String recipientEmail,
            final CeaQueryResultDto result,
            final String exportFormat) {
        if (recipientEmail == null || recipientEmail.isBlank() || !recipientEmail.contains("@")) {
            throw new IllegalArgumentException("A valid recipient email address is required.");
        }
        if (result == null) {
            throw new IllegalStateException("No query result available to notify.");
        }
        if (exportFormat == null || exportFormat.isBlank()) {
            throw new IllegalArgumentException("Export format cannot be empty.");
        }

        final String normalizedFormat = exportFormat.trim().toUpperCase();
        final String generatedAt = LocalDateTime.now().format(DISPLAY_TS);
        final String subject =
                "Reporte CEA Generado: " + result.queryTitle() + " [" + normalizedFormat + "]";

        final String htmlBody =
                """
                <html>
                  <body style="font-family: Arial, sans-serif; color: #222;">
                    <h2 style="color: #294172;">Notificación de Generación de Reporte CEA</h2>
                    <p>Se ha generado un nuevo reporte analítico desde el sistema de consola:</p>
                    <table border="1" cellpadding="8" cellspacing="0" style="border-collapse: collapse;">
                      <tr>
                        <th align="left" style="background-color: #f2f4f8;">Consulta</th>
                        <td>%s (%s)</td>
                      </tr>
                      <tr>
                        <th align="left" style="background-color: #f2f4f8;">Fecha de generación</th>
                        <td>%s</td>
                      </tr>
                      <tr>
                        <th align="left" style="background-color: #f2f4f8;">Formato exportado</th>
                        <td>%s</td>
                      </tr>
                      <tr>
                        <th align="left" style="background-color: #f2f4f8;">Cantidad de registros</th>
                        <td>%d</td>
                      </tr>
                    </table>
                    <p style="font-size: 12px; color: #666; margin-top: 16px;">
                      Este mensaje fue enviado automáticamente sin incluir credenciales ni información sensible.
                    </p>
                  </body>
                </html>
                """
                        .formatted(
                                escapeHtml(result.queryTitle()),
                                escapeHtml(result.queryCode()),
                                generatedAt,
                                escapeHtml(normalizedFormat),
                                result.totalRecords());

        final EmailDestinationModel destination =
                new EmailDestinationModel(
                        recipientEmail.trim(), "Destinatario Reporte CEA", subject, htmlBody);

        emailSenderPort.send(destination);
    }

    private static String escapeHtml(final String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}