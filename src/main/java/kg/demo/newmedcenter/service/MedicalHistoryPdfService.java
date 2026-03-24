package kg.demo.newmedcenter.service;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import kg.demo.newmedcenter.entity.MedicalHistory;
import kg.demo.newmedcenter.entity.MedicalHistoryMedication;
import kg.demo.newmedcenter.entity.MedicationSchedule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicalHistoryPdfService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter COLUMN_FORMATTER = DateTimeFormatter.ofPattern("dd.MM");

    private static final String[] CYRILLIC_FONT_PATHS = {
            "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
            "/usr/share/fonts/truetype/liberation/LiberationSans-Regular.ttf",
            "/usr/share/fonts/truetype/noto/NotoSans-Regular.ttf",
            "/usr/share/fonts/truetype/freefont/FreeSans.ttf",
            "C:/Windows/Fonts/arial.ttf",
            "C:/Windows/Fonts/calibri.ttf"
    };

    public byte[] generateHistoryPdf(MedicalHistory history) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            String html = buildHtmlContent(history);

            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            loadCyrillicFont(builder);
            builder.withHtmlContent(html, null);
            builder.toStream(outputStream);
            builder.run();

            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при генерации PDF: " + e.getMessage(), e);
        }
    }

    private void loadCyrillicFont(PdfRendererBuilder builder) {
        for (String path : CYRILLIC_FONT_PATHS) {
            File fontFile = new File(path);
            if (fontFile.exists()) {
                try {
                    builder.useFont(fontFile, "CyrillicFont");
                    return;
                } catch (Exception ignored) {
                }
            }
        }
    }

    private String buildHtmlContent(MedicalHistory history) {
        List<LocalDate> dates = buildDateRange(history.getStartDate(), history.getEndDate());

        StringBuilder html = new StringBuilder(4096);
        appendHtmlHeader(html);
        appendPatientInfo(html, history);
        appendMedicationsTable(html, history, dates);
        html.append("</body></html>");

        return html.toString();
    }

    private List<LocalDate> buildDateRange(LocalDate start, LocalDate end) {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate current = start;
        while (!current.isAfter(end)) {
            dates.add(current);
            current = current.plusDays(1);
        }
        return dates;
    }

    private void appendHtmlHeader(StringBuilder html) {
        html.append("<!DOCTYPE html><html><head>")
                .append("<meta charset='UTF-8'></meta>")
                .append("<style>")
                .append("@page { size: A4 landscape; margin: 12mm 15mm; }")
                .append("body { font-family: 'CyrillicFont', 'DejaVu Sans', 'Liberation Sans', Arial, sans-serif;")
                .append("       font-size: 10px; color: #1a1a1a; }")
                .append("h2 { font-size: 15px; text-align: center; margin: 0 0 14px 0; font-weight: 700; color: #1a1a1a; }")
                .append(".info-block { background: #f0f4f8; border-radius: 6px; padding: 10px 14px; margin-bottom: 14px;")
                .append("              display: table; width: 100%; box-sizing: border-box; }")
                .append(".info-row { display: table-row; }")
                .append(".info-label { display: table-cell; font-weight: 700; color: #555; padding: 3px 12px 3px 0; white-space: nowrap; width: 1%; }")
                .append(".info-value { display: table-cell; padding: 3px 0; }")
                .append("table.meds { width: 100%; border-collapse: collapse; margin-top: 4px; }")
                .append("table.meds th { background: #d8ecf5; border: 1px solid #9ec7db; padding: 5px 3px;")
                .append("               text-align: center; font-weight: 700; font-size: 9px; }")
                .append("table.meds th.left { text-align: left; padding-left: 7px; }")
                .append("table.meds td { border: 1px solid #c8d8e0; padding: 5px 3px; text-align: center; font-size: 9px; }")
                .append("table.meds td.left { text-align: left; padding-left: 7px; font-weight: 500; }")
                .append("table.meds tr:nth-child(even) td { background: #f5fafd; }")
                .append(".check { color: #1a7f37; font-weight: 700; font-size: 10px; }")
                .append(".empty-box { color: #bbb; font-size: 10px; }")
                .append(".section-title { font-size: 11px; font-weight: 700; color: #444; margin: 0 0 6px 0; }")
                .append("</style>")
                .append("</head><body>");
    }

    private void appendPatientInfo(StringBuilder html, MedicalHistory history) {
        html.append("<h2>История болезни</h2>");

        html.append("<div class='info-block'>");
        appendInfoRow(html, "Пациент:", history.getPatient().getFullName());
        appendInfoRow(html, "Период лечения:",
                history.getStartDate().format(DATE_FORMATTER) + " — " + history.getEndDate().format(DATE_FORMATTER));
        appendInfoRow(html, "Врач:", history.getDoctor().getFullName());

        if (isNotEmpty(history.getDiagnosis())) {
            appendInfoRow(html, "Диагноз:", history.getDiagnosis());
        }
        if (isNotEmpty(history.getNotes())) {
            appendInfoRow(html, "Примечания:", history.getNotes());
        }
        html.append("</div>");
    }

    private void appendInfoRow(StringBuilder html, String label, String value) {
        html.append("<div class='info-row'>")
                .append("<span class='info-label'>").append(escapeHtml(label)).append("</span>")
                .append("<span class='info-value'>").append(escapeHtml(value)).append("</span>")
                .append("</div>");
    }

    private void appendMedicationsTable(StringBuilder html, MedicalHistory history, List<LocalDate> dates) {
        html.append("<p class='section-title'>Назначенные препараты</p>");
        html.append("<table class='meds'><thead><tr>");
        html.append("<th class='left' style='min-width:110px;'>Препарат</th>");
        html.append("<th style='min-width:70px;'>Кратность</th>");

        for (LocalDate date : dates) {
            html.append("<th style='min-width:28px;'>").append(date.format(COLUMN_FORMATTER)).append("</th>");
        }
        html.append("</tr></thead><tbody>");

        for (MedicalHistoryMedication med : history.getMedications()) {
            Set<LocalDate> scheduledDates = med.getSchedules().stream()
                    .map(MedicationSchedule::getScheduleDate)
                    .collect(Collectors.toSet());

            html.append("<tr>");
            html.append("<td class='left'>").append(escapeHtml(med.getMedication().getName())).append("</td>");
            html.append("<td>").append(escapeHtml(med.getFrequency())).append("</td>");

            for (LocalDate date : dates) {
                if (scheduledDates.contains(date)) {
                    html.append("<td class='check'>[X]</td>");
                } else {
                    html.append("<td class='empty-box'>[ ]</td>");
                }
            }
            html.append("</tr>");
        }

        html.append("</tbody></table>");
    }

    private boolean isNotEmpty(String value) {
        return value != null && !value.isBlank();
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;");
    }
}
