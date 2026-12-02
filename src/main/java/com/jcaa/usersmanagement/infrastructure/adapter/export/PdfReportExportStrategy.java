package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExportStrategy;
import com.jcaa.usersmanagement.application.service.dto.query.CeaQueryResultDto;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PdfReportExportStrategy implements ReportExportStrategy {

    private static final DateTimeFormatter FILE_TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    @Override
    public String formatKey() {
        return "PDF";
    }

    @Override
    public String fileExtension() {
        return "pdf";
    }

    @Override
    public Path export(final CeaQueryResultDto result, final Path outputDirectory) {
        final String timestamp = LocalDateTime.now().format(FILE_TS);
        final Path targetFile =
                outputDirectory.resolve(result.queryCode().toLowerCase() + "_" + timestamp + ".pdf");

        final Document document = new Document(PageSize.A4.rotate());
        try (FileOutputStream out = new FileOutputStream(targetFile.toFile())) {
            PdfWriter.getInstance(document, out);
            document.open();

            final Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            final Font metaFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
            final Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
            final Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 9);

            document.add(new Paragraph(result.queryTitle(), titleFont));
            document.add(
                    new Paragraph(
                            "Generated at: "
                                    + LocalDateTime.now()
                                    + " | Total records: "
                                    + result.totalRecords(),
                            metaFont));
            document.add(new Paragraph(" "));

            final PdfPTable table = new PdfPTable(result.headers().size());
            table.setWidthPercentage(100);

            for (final String header : result.headers()) {
                final PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
                cell.setBackgroundColor(new Color(41, 65, 114));
                cell.setPadding(6);
                table.addCell(cell);
            }

            for (final List<String> row : result.rows()) {
                for (final String value : row) {
                    final PdfPCell cell = new PdfPCell(new Phrase(value, bodyFont));
                    cell.setPadding(5);
                    table.addCell(cell);
                }
            }

            document.add(table);
            document.close();
            return targetFile.toAbsolutePath();
        } catch (final DocumentException | IOException e) {
            throw new IllegalStateException("Error generating PDF report: " + e.getMessage(), e);
        }
    }
}