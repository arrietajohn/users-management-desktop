
package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExportStrategy;
import com.jcaa.usersmanagement.domain.model.QueryResult;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class PdfExporter implements ReportExportStrategy {

    @Override
    public String extension() {
        return "pdf";
    }

    @Override
    public void export(QueryResult result, Path destination)
            throws IOException {

        List<String> lines = new ArrayList<>();

        addLine(lines, "UNIVERSIDAD DE CARTAGENA");
        addLine(lines, "INGENIERIA DE SOFTWARE");
        addLine(lines, "CEA - SERVICIO MILITAR");
        addLine(lines, "");

        addLine(lines, "Consulta: " + result.name());
        addLine(lines, "Fecha: " + LocalDateTime.now());
        addLine(lines, "Total de registros: " + result.rowCount());
        addLine(lines, "");

        int recordNumber = 1;

        for (List<Object> row : result.rows()) {

            addLine(lines, "REGISTRO " + recordNumber++);
            addLine(lines, "----------------------------------------");

            for (int i = 0; i < result.columns().size(); i++) {

                addLine(lines,
                        result.columns().get(i)
                        + ": "
                        + String.valueOf(row.get(i)));
            }

            addLine(lines, "");
        }

        if (result.isEmpty()) {
            addLine(lines, "No se encontraron registros.");
        }

        try (PDDocument document = new PDDocument()) {

            PDType1Font font = new PDType1Font(
                    Standard14Fonts.FontName.COURIER);

            int linesPerPage = 45;

            for (int start = 0;
                 start < lines.size();
                 start += linesPerPage) {

                PDPage page = new PDPage(PDRectangle.A4);

                document.addPage(page);

                try (PDPageContentStream content =
                             new PDPageContentStream(document, page)) {

                    content.beginText();
                    content.setFont(font, 10);
                    content.setLeading(15);
                    content.newLineAtOffset(45, 790);

                    int end = Math.min(
                            start + linesPerPage, lines.size());

                    for (int i = start; i < end; i++) {

                        content.showText(
                                supportedText(lines.get(i), font));

                        content.newLine();
                    }

                    content.endText();
                }
            }

            document.save(destination.toFile());
        }
    }

    private void addLine(List<String> lines, String text) {

        String clean = text.replaceAll("[\\r\\n\\t]", " ");

        if (clean.isEmpty()) {
            lines.add("");
            return;
        }

        for (int start = 0; start < clean.length(); start += 80) {

            lines.add(clean.substring(
                    start,
                    Math.min(start + 80, clean.length())));
        }
    }

    private String supportedText(String text, PDType1Font font)
            throws IOException {

        StringBuilder safe = new StringBuilder();

        for (int cp : text.codePoints().toArray()) {

            String character = new String(Character.toChars(cp));

            try {
                font.getStringWidth(character);
                safe.append(character);
            } catch (IllegalArgumentException e) {
                safe.append("?");
            }
        }

        return safe.toString();
    }
}
