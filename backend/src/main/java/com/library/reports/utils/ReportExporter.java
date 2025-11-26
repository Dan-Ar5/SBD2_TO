package com.library.reports.utils;

import com.library.reports.dto.BookReportDTO;
import com.library.reports.dto.UserReportDTO;
import com.library.reports.dto.StatsReportDTO;

import java.io.FileOutputStream;
import java.util.List;

// Apache POI
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

// iText7
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.property.TextAlignment;
import com.itextpdf.layout.property.UnitValue;

// Usaremos nombres completamente calificados para Table de iText7
// import com.itextpdf.layout.element.Table; <-- no usar para evitar ambigüedad

public class ReportExporter {

    private ReportExporter() { }

    // ================= Excel ================= //

    public static void exportBooksToExcel(List<BookReportDTO> books, String filePath) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Top Libros");

            // Header
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("ID");
            header.createCell(1).setCellValue("Titulo");
            header.createCell(2).setCellValue("Autor");
            header.createCell(3).setCellValue("Veces Prestado");

            // Data
            int rowNum = 1;
            for (BookReportDTO book : books) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(book.getBookId());
                row.createCell(1).setCellValue(book.getTitle());
                row.createCell(2).setCellValue(book.getAuthor());
                row.createCell(3).setCellValue(book.getBorrowCount());
            }

            for (int i = 0; i < 4; i++) sheet.autoSizeColumn(i);

            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void exportUsersToExcel(List<UserReportDTO> users, String filePath) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Usuarios Activos");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("ID");
            header.createCell(1).setCellValue("Nombre");
            header.createCell(2).setCellValue("Prestamos");

            int rowNum = 1;
            for (UserReportDTO user : users) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(user.getUserId());
                row.createCell(1).setCellValue(user.getFullName());
                row.createCell(2).setCellValue(user.getLoansCount());
            }

            for (int i = 0; i < 3; i++) sheet.autoSizeColumn(i);

            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void exportStatsToExcel(List<StatsReportDTO> stats, String filePath) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Estadisticas por Categoria");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Categoria");
            header.createCell(1).setCellValue("Prestamos Totales");

            int rowNum = 1;
            for (StatsReportDTO stat : stats) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(stat.getCategory());
                row.createCell(1).setCellValue(stat.getTotalLoans());
            }

            for (int i = 0; i < 2; i++) sheet.autoSizeColumn(i);

            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= PDF ================= //

    public static void exportBooksToPDF(List<BookReportDTO> books, String filePath) {
        try (PdfWriter writer = new PdfWriter(filePath);
             PdfDocument pdf = new PdfDocument(writer);
             Document document = new Document(pdf)) {

            document.add(new Paragraph("Top Libros Más Prestados")
                    .setTextAlignment(TextAlignment.CENTER)
                    .setBold()
                    .setFontSize(18));

            float[] columnWidths = {50F, 200F, 150F, 100F};
            com.itextpdf.layout.element.Table table = 
                    new com.itextpdf.layout.element.Table(UnitValue.createPercentArray(columnWidths))
                    .useAllAvailableWidth();

            table.addHeaderCell("ID");
            table.addHeaderCell("Titulo");
            table.addHeaderCell("Autor");
            table.addHeaderCell("Veces Prestado");

            for (BookReportDTO book : books) {
                table.addCell(String.valueOf(book.getBookId()));
                table.addCell(book.getTitle());
                table.addCell(book.getAuthor());
                table.addCell(String.valueOf(book.getBorrowCount()));
            }

            document.add(table);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void exportUsersToPDF(List<UserReportDTO> users, String filePath) {
        try (PdfWriter writer = new PdfWriter(filePath);
             PdfDocument pdf = new PdfDocument(writer);
             Document document = new Document(pdf)) {

            document.add(new Paragraph("Usuarios Más Activos")
                    .setTextAlignment(TextAlignment.CENTER)
                    .setBold()
                    .setFontSize(18));

            float[] columnWidths = {50F, 200F, 100F};
            com.itextpdf.layout.element.Table table = 
                    new com.itextpdf.layout.element.Table(UnitValue.createPercentArray(columnWidths))
                    .useAllAvailableWidth();

            table.addHeaderCell("ID");
            table.addHeaderCell("Nombre");
            table.addHeaderCell("Prestamos");

            for (UserReportDTO user : users) {
                table.addCell(String.valueOf(user.getUserId()));
                table.addCell(user.getFullName());
                table.addCell(String.valueOf(user.getLoansCount()));
            }

            document.add(table);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void exportStatsToPDF(List<StatsReportDTO> stats, String filePath) {
        try (PdfWriter writer = new PdfWriter(filePath);
             PdfDocument pdf = new PdfDocument(writer);
             Document document = new Document(pdf)) {

            document.add(new Paragraph("Estadísticas por Categoría")
                    .setTextAlignment(TextAlignment.CENTER)
                    .setBold()
                    .setFontSize(18));

            float[] columnWidths = {200F, 100F};
            com.itextpdf.layout.element.Table table = 
                    new com.itextpdf.layout.element.Table(UnitValue.createPercentArray(columnWidths))
                    .useAllAvailableWidth();

            table.addHeaderCell("Categoria");
            table.addHeaderCell("Prestamos Totales");

            for (StatsReportDTO stat : stats) {
                table.addCell(stat.getCategory());
                table.addCell(String.valueOf(stat.getTotalLoans()));
            }

            document.add(table);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
