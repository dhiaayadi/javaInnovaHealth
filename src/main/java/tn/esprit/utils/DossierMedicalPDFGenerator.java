package tn.esprit.utils;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import tn.esprit.entities.DossierMedicale;
import tn.esprit.entities.RapportMedicale;
import tn.esprit.services.RapportMedicaleService;

import java.io.File;
import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DossierMedicalPDFGenerator {

    private static final Font TITLE_FONT = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
    private static final Font SUBTITLE_FONT = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);
    private static final Font NORMAL_FONT = new Font(Font.FontFamily.HELVETICA, 12);
    private static final Font SMALL_FONT = new Font(Font.FontFamily.HELVETICA, 10);

    public static File generateDossierMedicalPDF(DossierMedicale dossier) throws Exception {
        // Créer un fichier temporaire
        File pdfFile = File.createTempFile("dossier_medical_", ".pdf");

        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(pdfFile));
        document.open();

        // Ajouter le titre
        Paragraph title = new Paragraph("DOSSIER MÉDICAL", TITLE_FONT);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        document.add(title);


        // Informations patient
        addPatientInfo(document, dossier);

        // Informations médicales
        addMedicalInfo(document, dossier);

        // Rapports médicaux
        addMedicalReports(document, dossier);

        document.close();
        return pdfFile;
    }

    private static void addPatientInfo(Document document, DossierMedicale dossier) throws DocumentException {
        Paragraph sectionTitle = new Paragraph("INFORMATIONS PATIENT", SUBTITLE_FONT);
        sectionTitle.setSpacingAfter(10);
        document.add(sectionTitle);

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setSpacingAfter(20);

        addTableRow(table, "Numéro dossier", String.valueOf(dossier.getId()));
        addTableRow(table, "Date création",
                dossier.getDatecreation().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        addTableRow(table, "Groupe sanguin", dossier.getGroupe_sanguin());

        document.add(table);
    }

    private static void addMedicalInfo(Document document, DossierMedicale dossier) throws DocumentException {
        Paragraph sectionTitle = new Paragraph("INFORMATIONS MÉDICALES", SUBTITLE_FONT);
        sectionTitle.setSpacingAfter(10);
        document.add(sectionTitle);

        addSection(document, "Allergies", dossier.getAllergies());
        addSection(document, "Antécédents médicaux", dossier.getAntecedents_medecaux());
        addSection(document, "Traitements actuels", dossier.getTraitements_actuels());
        addSection(document, "Notes supplémentaires", dossier.getNotes());
    }

    private static void addMedicalReports(Document document, DossierMedicale dossier) throws DocumentException {
        Paragraph sectionTitle = new Paragraph("RAPPORTS MÉDICAUX", SUBTITLE_FONT);
        sectionTitle.setSpacingAfter(10);
        document.add(sectionTitle);

        RapportMedicaleService service = new RapportMedicaleService();
        List<RapportMedicale> rapports = service.getByDossierId(dossier.getId());

        if (rapports.isEmpty()) {
            Paragraph noReports = new Paragraph("Aucun rapport médical disponible.", NORMAL_FONT);
            noReports.setSpacingAfter(20);
            document.add(noReports);
        } else {
            for (RapportMedicale rapport : rapports) {
                addReport(document, rapport);
            }
        }
    }

    private static void addReport(Document document, RapportMedicale rapport) throws DocumentException {
        Paragraph reportTitle = new Paragraph(
                "Rapport du " + rapport.getCreated().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.DARK_GRAY));
        reportTitle.setSpacingBefore(15);
        reportTitle.setSpacingAfter(5);
        document.add(reportTitle);

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(5);
        table.setSpacingAfter(15);

        addTableRow(table, "Diagnostic", rapport.getDiagnostic());
        addTableRow(table, "Prescription", rapport.getPrescription());
        addTableRow(table, "Notes médecin", rapport.getNotesMedcin());

        if (rapport.getFichierJoint() != null && !rapport.getFichierJoint().isEmpty()) {
            addTableRow(table, "Fichier joint", rapport.getFichierJoint());
        }

        document.add(table);
    }

    private static void addSection(Document document, String title, String content) throws DocumentException {
        if (content == null || content.isEmpty()) {
            content = "Non spécifié";
        }

        Paragraph section = new Paragraph();
        section.add(new Chunk(title + ": ", new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD)));
        section.add(new Chunk(content, NORMAL_FONT));
        section.setSpacingAfter(10);
        document.add(section);
    }

    private static void addTableRow(PdfPTable table, String label, String value) {
        if (value == null) {
            value = "Non spécifié";
        }

        PdfPCell labelCell = new PdfPCell(new Phrase(label, new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD)));
        labelCell.setBorder(Rectangle.NO_BORDER);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, SMALL_FONT));
        valueCell.setBorder(Rectangle.NO_BORDER);
        table.addCell(valueCell);
    }
}