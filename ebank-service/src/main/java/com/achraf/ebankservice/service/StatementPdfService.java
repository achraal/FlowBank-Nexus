package com.achraf.ebankservice.service;

import com.achraf.ebankservice.entities.BankStatement;
import com.achraf.ebankservice.entities.BankStatementLine;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Service
public class StatementPdfService {

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.systemDefault());

    public byte[] generatePdf(BankStatement st) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titleFont = new Font(Font.HELVETICA, 16, Font.BOLD, new Color(20, 45, 90));
            Font subtitleFont = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.DARK_GRAY);
            Font headerFont = new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE);
            Font cellFont = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.BLACK);
            Font boldCellFont = new Font(Font.HELVETICA, 9, Font.BOLD, Color.BLACK);

            // Titre
            Paragraph title = new Paragraph("Relevé Bancaire Mensuel", titleFont);
            title.setSpacingAfter(4);
            doc.add(title);

            Paragraph meta = new Paragraph(
                    "Période : " + st.getPeriod() + "   |   Compte : " + st.getAccountId()
                            + "   |   Opérations : " + st.getOperationCount(),
                    subtitleFont
            );
            meta.setSpacingAfter(14);
            doc.add(meta);

            // Tableau récapitulatif des soldes
            PdfPTable summary = new PdfPTable(4);
            summary.setWidthPercentage(100);
            summary.setSpacingAfter(16);

            addHeaderCell(summary, "Solde ouverture", headerFont);
            addHeaderCell(summary, "Total crédits", headerFont);
            addHeaderCell(summary, "Total débits", headerFont);
            addHeaderCell(summary, "Solde clôture", headerFont);

            addBodyCell(summary, String.format("%.2f MAD", st.getOpeningBalance()), boldCellFont, Element.ALIGN_RIGHT);
            addBodyCell(summary, String.format("+%.2f MAD", st.getTotalCredit()), boldCellFont, Element.ALIGN_RIGHT);
            addBodyCell(summary, String.format("-%.2f MAD", st.getTotalDebit()), boldCellFont, Element.ALIGN_RIGHT);
            addBodyCell(summary, String.format("%.2f MAD", st.getClosingBalance()), boldCellFont, Element.ALIGN_RIGHT);
            doc.add(summary);

            // Tableau des opérations
            Paragraph opsTitle = new Paragraph("Détail des opérations", new Font(Font.HELVETICA, 11, Font.BOLD));
            opsTitle.setSpacingAfter(6);
            doc.add(opsTitle);

            PdfPTable opsTable = new PdfPTable(new float[]{2.5f, 1.3f, 2f, 4.2f});
            opsTable.setWidthPercentage(100);

            addHeaderCell(opsTable, "Date", headerFont);
            addHeaderCell(opsTable, "Type", headerFont);
            addHeaderCell(opsTable, "Montant", headerFont);
            addHeaderCell(opsTable, "Description", headerFont);

            for (BankStatementLine line : st.getLines()) {
                String dateStr = line.getOperationDate() != null ? DATE_FMT.format(line.getOperationDate()) : "-";
                addBodyCell(opsTable, dateStr, cellFont, Element.ALIGN_LEFT);
                addBodyCell(opsTable, line.getType(), cellFont, Element.ALIGN_CENTER);
                addBodyCell(opsTable, String.format("%.2f MAD", line.getAmount()), cellFont, Element.ALIGN_RIGHT);
                addBodyCell(opsTable, line.getDescription() == null ? "" : line.getDescription(), cellFont, Element.ALIGN_LEFT);
            }

            doc.add(opsTable);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Erreur lors de la génération du PDF du relevé " + st.getId(), e);
        }
    }

    private void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new Color(20, 45, 90));
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    private void addBodyCell(PdfPTable table, String text, Font font, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        cell.setHorizontalAlignment(align);
        table.addCell(cell);
    }
}
