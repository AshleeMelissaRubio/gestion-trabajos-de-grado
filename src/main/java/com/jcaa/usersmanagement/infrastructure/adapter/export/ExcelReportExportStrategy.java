package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExportStrategy;
import com.jcaa.usersmanagement.application.service.dto.query.CeaQueryResultDto;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelReportExportStrategy implements ReportExportStrategy {

    private static final DateTimeFormatter FILE_TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    @Override
    public String formatKey() {
        return "EXCEL";
    }

    @Override
    public String fileExtension() {
        return "xlsx";
    }

    @Override
    public Path export(final CeaQueryResultDto result, final Path outputDirectory) {
        final String timestamp = LocalDateTime.now().format(FILE_TS);
        final Path targetFile =
                outputDirectory.resolve(result.queryCode().toLowerCase() + "_" + timestamp + ".xlsx");

        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream out = new FileOutputStream(targetFile.toFile())) {

            final Sheet sheet = workbook.createSheet("CEA Report");

            final CellStyle headerStyle = workbook.createCellStyle();
            final Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // Fila 0: Título del reporte
            final Row titleRow = sheet.createRow(0);
            final Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue(result.queryTitle() + " (Records: " + result.totalRecords() + ")");
            titleCell.setCellStyle(headerStyle);

            // Fila 2: Encabezados de tabla
            final Row headerRow = sheet.createRow(2);
            for (int col = 0; col < result.headers().size(); col++) {
                final Cell cell = headerRow.createCell(col);
                cell.setCellValue(result.headers().get(col));
                cell.setCellStyle(headerStyle);
            }

            // Filas de datos
            int rowIdx = 3;
            for (final List<String> dataRow : result.rows()) {
                final Row row = sheet.createRow(rowIdx++);
                for (int col = 0; col < dataRow.size(); col++) {
                    row.createCell(col).setCellValue(dataRow.get(col));
                }
            }

            for (int col = 0; col < result.headers().size(); col++) {
                sheet.autoSizeColumn(col);
            }

            workbook.write(out);
            return targetFile.toAbsolutePath();
        } catch (final IOException e) {
            throw new IllegalStateException("Error generating Excel report: " + e.getMessage(), e);
        }
    }
}