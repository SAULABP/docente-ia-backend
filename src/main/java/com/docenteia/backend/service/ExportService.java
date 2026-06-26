package com.docenteia.backend.service;
import com.lowagie.text.Document;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import com.docenteia.backend.model.Trabajo;
import com.docenteia.backend.repository.TrabajoRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

@Service
public class ExportService {

    private final TrabajoRepository trabajoRepo;

    private static final Map<String, String> LABEL_ESTADO = Map.of(
            "PENDIENTE", "Pendiente",
            "PROCESANDO", "Procesando",
            "COMPLETADO", "Completado",
            "REQUIERE_REVISION", "Requiere revisión"
    );

    public ExportService(TrabajoRepository trabajoRepo) {
        this.trabajoRepo = trabajoRepo;
    }

    // Genera un archivo Excel (.xlsx) con todos los trabajos
    @Transactional(readOnly = true)
    public byte[] generarExcel() throws Exception {
        List<Trabajo> trabajos = trabajoRepo.findAllConCursoYEvaluacion();

        try (Workbook wb = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = wb.createSheet("Trabajos");

            // Estilo de cabecera (negrita)
            CellStyle headerStyle = wb.createCellStyle();
            Font bold = wb.createFont();
            bold.setBold(true);
            headerStyle.setFont(bold);

            // Fila de cabecera
            String[] columnas = {"Alumno", "Documento", "Curso", "Fecha", "Tipo", "Estado", "Nota", "Confianza IA"};
            Row header = sheet.createRow(0);
            for (int i = 0; i < columnas.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(columnas[i]);
                cell.setCellStyle(headerStyle);
            }

            // Filas de datos
            int fila = 1;
            for (Trabajo t : trabajos) {
                Row row = sheet.createRow(fila++);
                row.createCell(0).setCellValue(t.getAlumno());
                row.createCell(1).setCellValue(t.getDocumento());
                row.createCell(2).setCellValue(t.getCurso() != null ? t.getCurso().getNombre() : "");
                row.createCell(3).setCellValue(t.getFechaEntrega() != null ? t.getFechaEntrega() : "");
                row.createCell(4).setCellValue(t.getTipoArchivo() != null ? t.getTipoArchivo().name() : "");
                row.createCell(5).setCellValue(
                        t.getEstado() != null ? LABEL_ESTADO.getOrDefault(t.getEstado().name(), t.getEstado().name()) : "");
                if (t.getNotaSugerida() != null) row.createCell(6).setCellValue(t.getNotaSugerida());
                if (t.getConfianzaIA() != null) row.createCell(7).setCellValue(t.getConfianzaIA());
            }

            // Autoajustar columnas
            for (int i = 0; i < columnas.length; i++) {
                sheet.autoSizeColumn(i);
            }

            wb.write(out);
            return out.toByteArray();
        }
    }
    // Genera un PDF con la tabla de trabajos
    @Transactional(readOnly = true)
    public byte[] generarPDF() throws Exception {
        List<Trabajo> trabajos = trabajoRepo.findAll();

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4);
            PdfWriter.getInstance(doc, out);
            doc.open();

            // Título
            com.lowagie.text.Font tituloFont =
                    new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 18, com.lowagie.text.Font.BOLD);
            Paragraph titulo = new Paragraph("Docente IA", tituloFont);
            doc.add(titulo);

            com.lowagie.text.Font subFont =
                    new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 11, com.lowagie.text.Font.NORMAL, Color.GRAY);
            doc.add(new Paragraph("Reporte de trabajos", subFont));
            doc.add(new Paragraph("Generado: " + java.time.LocalDate.now(), subFont));
            doc.add(new Paragraph(" "));

            // Tabla
            PdfPTable tabla = new PdfPTable(5);
            tabla.setWidthPercentage(100);
            tabla.setWidths(new float[]{3, 4, 2.5f, 1.5f, 2});

            // Cabecera
            String[] columnas = {"Alumno", "Documento", "Estado", "Nota", "Confianza"};
            com.lowagie.text.Font headerFont =
                    new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 10, com.lowagie.text.Font.BOLD, Color.WHITE);
            for (String col : columnas) {
                PdfPCell cell = new PdfPCell(new Phrase(col, headerFont));
                cell.setBackgroundColor(new Color(59, 111, 237));
                cell.setPadding(6);
                tabla.addCell(cell);
            }

            // Filas
            com.lowagie.text.Font celdaFont =
                    new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 9);
            for (Trabajo t : trabajos) {
                tabla.addCell(new Phrase(t.getAlumno(), celdaFont));
                tabla.addCell(new Phrase(t.getDocumento(), celdaFont));
                tabla.addCell(new Phrase(
                        t.getEstado() != null
                                ? LABEL_ESTADO.getOrDefault(t.getEstado().name(), t.getEstado().name())
                                : "", celdaFont));
                tabla.addCell(new Phrase(
                        t.getNotaSugerida() != null ? t.getNotaSugerida().toString() : "—", celdaFont));
                tabla.addCell(new Phrase(
                        t.getConfianzaIA() != null ? t.getConfianzaIA() + "%" : "—", celdaFont));
            }

            doc.add(tabla);
            doc.close();
            return out.toByteArray();
        }
    }
}