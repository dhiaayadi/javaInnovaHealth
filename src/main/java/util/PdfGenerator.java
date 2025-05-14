package util;

import entities.RendezVous;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PdfGenerator {

    public static void generateRecuPdf(RendezVous rdv) {
        try (PDDocument document = new PDDocument()) {

            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            PDPageContentStream contentStream = new PDPageContentStream(document, page);

            float pageWidth = page.getMediaBox().getWidth();

            // ✅ Logo
            PDImageXObject logo = PDImageXObject.createFromFile("src/main/resources/logo_innova.png", document);
            contentStream.drawImage(logo, 180, 720, 220, 80);

            // ✅ Titre centré
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 16);
            float titleWidth = PDType1Font.HELVETICA_BOLD.getStringWidth("Reçu de Confirmation de Rendez-vous") / 1000 * 16;
            float titleX = (pageWidth - titleWidth) / 2;
            contentStream.newLineAtOffset(titleX, 690);
            contentStream.showText("Reçu de Confirmation de Rendez-vous");
            contentStream.endText();

            // ✅ Encadré
            contentStream.setStrokingColor(100);
            contentStream.addRect(45, 450, 500, 220);
            contentStream.stroke();

            // ✅ Détails du RDV
            SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE d MMMM yyyy 'à' HH:mm", Locale.FRENCH);
            String startFormatted = dateFormat.format(new Date(rdv.getStart().getTime()));
            String endFormatted = dateFormat.format(new Date(rdv.getEnd().getTime()));

            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA, 12);
            contentStream.setLeading(20f);
            contentStream.newLineAtOffset(60, 650);
            contentStream.showText("Nom du patient : " + rdv.getNomClient());
            contentStream.newLine();
            contentStream.showText("Service : " + rdv.getTitle());
            contentStream.newLine();
            contentStream.showText("Lieu : " + rdv.getLieu());
            contentStream.newLine();
            contentStream.showText("Adresse : " + rdv.getAdresse());
            contentStream.newLine();
            contentStream.showText("Début : " + startFormatted);
            contentStream.newLine();
            contentStream.showText("Fin : " + endFormatted);
            contentStream.newLine();
            contentStream.showText("Téléphone : " + rdv.getTelephone());
            contentStream.newLine();
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
            contentStream.newLine();
            contentStream.showText("Merci pour votre confiance.");
            contentStream.endText();

            // ✅ Pied de page
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA_OBLIQUE, 10);
            contentStream.setLeading(14f);
            contentStream.newLineAtOffset(50, 80);
            String now = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date());
            contentStream.showText("Document généré automatiquement le " + now);
            contentStream.newLine();
            contentStream.showText("InnovaHealth - www.innova.tn");
            contentStream.endText();

            contentStream.close();

            // ✅ Nom du fichier PDF
            String patient = rdv.getNomClient().replaceAll("\\s+", "_");
            String date = new SimpleDateFormat("yyyy-MM-dd_HH-mm").format(new Date());
            String fileName = "Recu_" + patient + "_" + date + ".pdf";
            File pdfFile = new File(fileName);
            document.save(pdfFile);

            // ✅ Ouvrir automatiquement
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(pdfFile);
            }

            System.out.println("✅ PDF généré sans QR : " + fileName);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}