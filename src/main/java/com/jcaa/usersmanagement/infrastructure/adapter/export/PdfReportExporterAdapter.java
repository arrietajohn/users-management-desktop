package com.jcaa.usersmanagement.infrastructure.adapter.export;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import com.jcaa.usersmanagement.application.model.ReportData;
import com.jcaa.usersmanagement.application.port.out.ReportExporterPort;

public final class PdfReportExporterAdapter implements ReportExporterPort {

    private static final float MARGIN = 35;
    private static final float FONT_SIZE = 8;
    private static final float TITLE_SIZE = 15;
    private static final float CELL_PADDING = 5;
    private static final float LINE_HEIGHT = 11;

    @Override
    public String getFormat() {
        return "PDF";
    }

    @Override
    public Path export(
            final ReportData reportData,
            final Path outputPath
    ) throws IOException {

        if (reportData == null) {
            throw new IllegalArgumentException(
                    "Los datos del reporte no pueden ser nulos"
            );
        }

        if (outputPath == null) {
            throw new IllegalArgumentException(
                    "La ruta del archivo no puede ser nula"
            );
        }

        final Path parent = outputPath.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (PDDocument document = new PDDocument()) {

            final PDRectangle pageSize = new PDRectangle(
                    PDRectangle.A4.getHeight(),
                    PDRectangle.A4.getWidth()
            );

            final float pageWidth = pageSize.getWidth();
            final float pageHeight = pageSize.getHeight();
            final float tableWidth = pageWidth - (MARGIN * 2);

            final int columnCount = reportData.headers().size();

            if (columnCount == 0) {
                throw new IllegalArgumentException(
                        "El reporte debe contener al menos una columna"
                );
            }

            final float columnWidth = tableWidth / columnCount;

            PDPage page = createPage(document, pageSize);
            PDPageContentStream content = new PDPageContentStream(
                    document, page
            );

            float y = pageHeight - MARGIN;

            try {
                y = drawTitle(
                        content,
                        reportData.title(),
                        y
                );

                y = drawHeader(
                        content,
                        reportData.headers(),
                        columnWidth,
                        tableWidth,
                        y
                );

                for (List<Object> row : reportData.rows()) {

                    final List<String> values = row.stream()
                            .map(value -> value == null
                                    ? ""
                                    : value.toString())
                            .toList();

                    final List<List<String>> wrappedValues =
                            new ArrayList<>();

                    int maxLines = 1;

                    for (String value : values) {
                        final List<String> lines = wrapText(
                                value,
                                columnWidth - (CELL_PADDING * 2),
                                PDType1Font.HELVETICA,
                                FONT_SIZE
                        );

                        wrappedValues.add(lines);
                        maxLines = Math.max(maxLines, lines.size());
                    }

                    final float rowHeight =
                            (maxLines * LINE_HEIGHT) + (CELL_PADDING * 2);

                    if (y - rowHeight < MARGIN) {

                        content.close();

                        page = createPage(document, pageSize);
                        content = new PDPageContentStream(
                                document, page
                        );

                        y = pageHeight - MARGIN;

                        y = drawHeader(
                                content,
                                reportData.headers(),
                                columnWidth,
                                tableWidth,
                                y
                        );
                    }

                    drawRow(
                            content,
                            wrappedValues,
                            columnWidth,
                            tableWidth,
                            rowHeight,
                            y
                    );

                    y -= rowHeight;
                }

            } finally {
                content.close();
            }

            document.save(outputPath.toFile());
        }

        return outputPath;
    }

    private static PDPage createPage(
            final PDDocument document,
            final PDRectangle pageSize
    ) {

        final PDPage page = new PDPage(pageSize);
        document.addPage(page);

        return page;
    }

    private static float drawTitle(
            final PDPageContentStream content,
            final String title,
            final float y
    ) throws IOException {

        content.beginText();
        content.setFont(PDType1Font.HELVETICA_BOLD, TITLE_SIZE);
        content.newLineAtOffset(MARGIN, y);
        content.showText(sanitizeText(title));
        content.endText();

        return y - 35;
    }

    private static float drawHeader(
            final PDPageContentStream content,
            final List<String> headers,
            final float columnWidth,
            final float tableWidth,
            final float y
    ) throws IOException {

        final float rowHeight = 25;

        content.setLineWidth(0.5f);
        content.addRect(
                MARGIN,
                y - rowHeight,
                tableWidth,
                rowHeight
        );
        content.stroke();

        for (int column = 0; column < headers.size(); column++) {

            final float x = MARGIN + (column * columnWidth);

            content.beginText();
            content.setFont(PDType1Font.HELVETICA_BOLD, FONT_SIZE);
            content.newLineAtOffset(
                    x + CELL_PADDING,
                    y - 16
            );
            content.showText(
                    sanitizeText(headers.get(column))
            );
            content.endText();

            if (column > 0) {
                content.moveTo(x, y);
                content.lineTo(x, y - rowHeight);
                content.stroke();
            }
        }

        return y - rowHeight;
    }

    private static void drawRow(
            final PDPageContentStream content,
            final List<List<String>> values,
            final float columnWidth,
            final float tableWidth,
            final float rowHeight,
            final float y
    ) throws IOException {

        content.setLineWidth(0.5f);

        content.addRect(
                MARGIN,
                y - rowHeight,
                tableWidth,
                rowHeight
        );
        content.stroke();

        for (int column = 0; column < values.size(); column++) {

            final float x = MARGIN + (column * columnWidth);

            if (column > 0) {
                content.moveTo(x, y);
                content.lineTo(x, y - rowHeight);
                content.stroke();
            }

            final List<String> lines = values.get(column);

            for (int line = 0; line < lines.size(); line++) {

                content.beginText();
                content.setFont(PDType1Font.HELVETICA, FONT_SIZE);
                content.newLineAtOffset(
                        x + CELL_PADDING,
                        y - CELL_PADDING - FONT_SIZE
                                - (line * LINE_HEIGHT)
                );
                content.showText(
                        sanitizeText(lines.get(line))
                );
                content.endText();
            }
        }
    }

    private static List<String> wrapText(
            final String text,
            final float maxWidth,
            final PDType1Font font,
            final float fontSize
    ) throws IOException {

        final List<String> lines = new ArrayList<>();
        final String[] words = sanitizeText(text).split("\\s+");

        StringBuilder currentLine = new StringBuilder();

        for (String word : words) {

            final String candidate = currentLine.isEmpty()
                    ? word
                    : currentLine + " " + word;

            final float width =
                    font.getStringWidth(candidate) / 1000 * fontSize;

            if (width > maxWidth && !currentLine.isEmpty()) {
                lines.add(currentLine.toString());
                currentLine = new StringBuilder(word);
            } else {
                currentLine = new StringBuilder(candidate);
            }
        }

        if (!currentLine.isEmpty()) {
            lines.add(currentLine.toString());
        }

        if (lines.isEmpty()) {
            lines.add("");
        }

        return lines;
    }

    private static String sanitizeText(final String text) {

        final StringBuilder result = new StringBuilder();

        for (char character : text.toCharArray()) {

            if (character == '\n' || character == '\r'
                    || character == '\t') {
                result.append(' ');
            } else if (character >= 32 && character <= 255) {
                result.append(character);
            } else {
                result.append('?');
            }
        }

        return result.toString();
    }
}