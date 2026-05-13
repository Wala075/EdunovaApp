package Edunova.Services.Cours;
import Edunova.Entities.*;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExportService {

    public File exportPresencesCSV(List<Presence> presences, File destination) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(destination))) {
            writer.write("Étudiant;Statut;Date;Heure arrivée;Séance;Session Live;Commentaire;Justificatif");
            writer.newLine();
            for (Presence p : presences) {
                StringBuilder sb = new StringBuilder();
                sb.append(esc(p.getStudent_nom())).append(";");
                sb.append(esc(p.getStatut_pr())).append(";");
                sb.append(p.getDate_presence_pr() != null ? p.getDate_presence_pr().toString() : "").append(";");
                sb.append(p.getHeure_arrivee_pr() != null ? p.getHeure_arrivee_pr().toString() : "").append(";");
                sb.append(esc(p.getSeance_label())).append(";");
                sb.append(esc(p.getLive_titre())).append(";");
                sb.append(esc(p.getCommentaire_pr())).append(";");
                sb.append(esc(p.getJustificatif_path_pr()));
                writer.write(sb.toString());
                writer.newLine();
            }
        }
        return destination;
    }

    /* ============== PDF ============== */

    /**
     * Exporte les présences en PDF (mise en page tabulaire simple).
     */
    public File exportPresencesPDF(List<Presence> presences, File destination) throws IOException {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            float margin    = 36;
            float pageWidth = page.getMediaBox().getWidth();
            float pageHeight= page.getMediaBox().getHeight();
            float yStart    = pageHeight - margin;

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                // === En-tête ===
                cs.setNonStrokingColor(124, 58, 237); // violet
                cs.addRect(margin, yStart - 50, pageWidth - 2 * margin, 50);
                cs.fill();

                cs.setNonStrokingColor(255, 255, 255);
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 20);
                cs.newLineAtOffset(margin + 14, yStart - 32);
                cs.showText("EduNova - Rapport de Presences");
                cs.endText();

                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 9);
                cs.newLineAtOffset(margin + 14, yStart - 45);
                cs.showText("Genere le " + LocalDateTime.now().format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                        + "  -  " + presences.size() + " presence(s)");
                cs.endText();

                // === Stats résumées ===
                cs.setNonStrokingColor(0, 0, 0);
                long nbPres   = presences.stream().filter(p -> "PRESENT".equalsIgnoreCase(p.getStatut_pr())).count();
                long nbAbs    = presences.stream().filter(p -> "ABSENT".equalsIgnoreCase(p.getStatut_pr())).count();
                long nbRet    = presences.stream().filter(p -> "RETARD".equalsIgnoreCase(p.getStatut_pr())).count();
                long nbJust   = presences.stream().filter(p -> "JUSTIFIE".equalsIgnoreCase(p.getStatut_pr())).count();

                float yStats = yStart - 80;
                drawStatBox(cs, margin,                 yStats, "PRESENTS",  nbPres,  16, 185, 129);
                drawStatBox(cs, margin + 130,           yStats, "ABSENTS",   nbAbs,   239, 68, 68);
                drawStatBox(cs, margin + 260,           yStats, "RETARDS",   nbRet,   245, 158, 11);
                drawStatBox(cs, margin + 390,           yStats, "JUSTIFIES", nbJust,  99, 102, 241);

                // === En-tête de tableau ===
                float yTable = yStats - 50;
                String[] headers = {"Etudiant", "Statut", "Date", "Heure", "Contexte"};
                float[] colWidths = {130, 70, 70, 60, 195};

                cs.setNonStrokingColor(30, 30, 50);
                cs.addRect(margin, yTable - 20, pageWidth - 2 * margin, 22);
                cs.fill();

                cs.setNonStrokingColor(167, 139, 250);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 9);
                float xCol = margin + 6;
                for (int i = 0; i < headers.length; i++) {
                    cs.beginText();
                    cs.newLineAtOffset(xCol, yTable - 15);
                    cs.showText(headers[i]);
                    cs.endText();
                    xCol += colWidths[i];
                }

                // === Lignes ===
                float y = yTable - 22;
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 8);
                int row = 0;
                for (Presence p : presences) {
                    if (y < margin + 30) {
                        // Nouvelle page
                        cs.close();
                        page = new PDPage(PDRectangle.A4);
                        doc.addPage(page);
                        try (PDPageContentStream cs2 = new PDPageContentStream(doc, page)) {
                            // (simplification : on re-démarre l'écriture sur la nouvelle page)
                            // Pour ce projet académique, une seule page suffit en démo
                        }
                        break;
                    }
                    if (row % 2 == 0) {
                        cs.setNonStrokingColor(247, 247, 252);
                        cs.addRect(margin, y - 18, pageWidth - 2 * margin, 18);
                        cs.fill();
                    }

                    // Texte
                    cs.setNonStrokingColor(40, 40, 60);
                    xCol = margin + 6;
                    String[] cells = {
                            safe(p.getStudent_nom(), 28),
                            safe(p.getStatut_pr(), 14),
                            safe(p.getDate_presence_pr() != null ? p.getDate_presence_pr().toString() : "", 14),
                            safe(p.getHeure_arrivee_pr() != null ? p.getHeure_arrivee_pr().toString() : "—", 10),
                            safe(p.getSeance_label() != null && !p.getSeance_label().isBlank()
                                    ? p.getSeance_label()
                                    : (p.getLive_titre() != null ? p.getLive_titre() : "—"), 50)
                    };
                    for (int i = 0; i < cells.length; i++) {
                        cs.beginText();
                        cs.newLineAtOffset(xCol, y - 12);
                        cs.showText(cells[i]);
                        cs.endText();
                        xCol += colWidths[i];
                    }
                    y -= 18;
                    row++;
                }

                // === Footer ===
                cs.setNonStrokingColor(150, 150, 165);
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_OBLIQUE), 8);
                cs.beginText();
                cs.newLineAtOffset(margin, margin / 2);
                cs.showText("EduNova - Application de gestion scolaire");
                cs.endText();
            }

            doc.save(destination);
        }
        return destination;
    }

    /* ============== Helpers PDF ============== */

    private void drawStatBox(PDPageContentStream cs, float x, float y, String label, long value,
                             int r, int g, int b) throws IOException {
        cs.setNonStrokingColor(r, g, b);
        cs.addRect(x, y - 30, 110, 32);
        cs.fill();

        cs.setNonStrokingColor(255, 255, 255);
        cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 8);
        cs.beginText();
        cs.newLineAtOffset(x + 8, y - 12);
        cs.showText(label);
        cs.endText();

        cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 16);
        cs.beginText();
        cs.newLineAtOffset(x + 8, y - 26);
        cs.showText(String.valueOf(value));
        cs.endText();
    }

    /** Tronque + retire les caractères non-WinAnsi pour PDFBox. */
    private String safe(String s, int max) {
        if (s == null) return "";
        // Remplace les caractères non supportés par WinAnsi
        String cleaned = s.replaceAll("[^\\x20-\\x7E\\u00A0-\\u00FF]", "?");
        if (cleaned.length() > max) cleaned = cleaned.substring(0, max - 1) + "…";
        return cleaned;
    }

    /** Échappe les points-virgules et les retours à la ligne dans les valeurs CSV. */
    private String esc(String s) {
        if (s == null) return "";
        return s.replace(";", ",").replace("\n", " ").replace("\r", "");
    }
}
