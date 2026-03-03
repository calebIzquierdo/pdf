package codefive.pdf.service;

import codefive.pdf.dto.Estudiante;
import codefive.pdf.dto.LetterRequest;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.File;
import java.io.IOException;
import java.awt.Color;
import java.util.List;

@Service
public class LetterService {
    private static final Logger logger = LoggerFactory.getLogger(LetterService.class);

    @Value("${pdf.output.dir}")
    private String outputDir;

    // Clase interna para el footer
    static class FooterPageEvent extends PdfPageEventHelper {
        private final Font smallFont = FontFactory.getFont(FontFactory.HELVETICA, 8);
        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();
            String linea1 = "Jr. Los Mártires 340, Urb. Santa Lucía, Morales (Carretera Fernando Belaúnde Terry Km. 1.5)";
            String linea2 = "Cel. 943773577 Fax: (042) 521414. E-mail: secretariafia.tpp@upeu.edu.pe – www.upeu.edu.pe";
            Phrase footer1 = new Phrase(linea1, smallFont);
            Phrase footer2 = new Phrase(linea2, smallFont);
            float x = (document.right() - document.left()) / 2 + document.leftMargin();
            float y = document.bottom() - 15;
            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER, footer1, x, y, 0);
            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER, footer2, x, y - 10, 0);
        }
    }

    public String generateLetter(LetterRequest request) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = null;
        String fullPath = null;

        try {
            // Crear directorio si no existe
            File dir = new File(outputDir);
            if (!dir.exists()) {
                if (dir.mkdirs()) {
                    logger.info("Directorio creado: {}", outputDir);
                } else {
                    logger.warn("No se pudo crear el directorio: {}", outputDir);
                }
            }

            // Crear documento y generar PDF
            document = new Document(PageSize.A4, 60, 60, 40, 40);
            PdfWriter writer = PdfWriter.getInstance(document, baos);
            writer.setPageEvent(new FooterPageEvent());
            document.open();

            // Fuentes
            Font bold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font cursiva = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 12);
            Font boldItalic = FontFactory.getFont(FontFactory.HELVETICA_BOLDOBLIQUE, 12);
            Color headerColor = new Color(0x1a, 0x36, 0x5d);

            // === LOGO + Encabezado ===
            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1, 2});
            Image logo = Image.getInstance(new ClassPathResource("static/logo.png").getURL());
            logo.scaleToFit(135, 135);
            PdfPCell logoCell = new PdfPCell(logo);
            logoCell.setBorder(Rectangle.NO_BORDER);
            table.addCell(logoCell);
            PdfPCell textCell = new PdfPCell(new Phrase(request.getFacultad(), headerFont(headerColor)));
            textCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            textCell.setBorder(Rectangle.NO_BORDER);
            textCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            table.addCell(textCell);
            document.add(table);

            // === Lema ===
            document.add(Chunk.NEWLINE);
            Paragraph nombreanio = new Paragraph(request.getNombreanio(), boldItalic);
            nombreanio.setAlignment(Element.ALIGN_CENTER);
            nombreanio.setSpacingBefore(15f);
            document.add(nombreanio);
            document.add(Chunk.NEWLINE);

            // === Fecha ===
            Paragraph fecha = new Paragraph(request.getFecha(), cursiva);
            fecha.setAlignment(Element.ALIGN_RIGHT);
            document.add(fecha);
            document.add(Chunk.NEWLINE);

            // === Número de carta ===
            Paragraph numeroCarta = new Paragraph();
            Chunk cartaChunk = new Chunk(request.getNumeroCarta(), bold);
            cartaChunk.setUnderline(0.8f, -2f);
            numeroCarta.add(cartaChunk);
            document.add(numeroCarta);

            // === Destinatario ===
            document.add(new Paragraph(request.getDestinatarioNombre(), bold));
            document.add(new Paragraph(request.getDestinatarioCargo(), bold));
            document.add(new Paragraph(request.getDestinatarioEmpresa(), bold));
            document.add(new Paragraph(request.getDestinatarioCiudad(), bold));
            document.add(Chunk.NEWLINE);

            // === Saludo ===
            document.add(new Paragraph(request.getSaludo(), cursiva));
            document.add(Chunk.NEWLINE);

            // === Cuerpo ===
            addParagraph(request.getCuerpo1(), cursiva, document);

            // === Tabla de estudiantes (si es grupal) ===
            List<Estudiante> estudiantes = request.getEstudiantes();
            if (estudiantes != null && !estudiantes.isEmpty()) {
                addParagraphCompact(request.getCuerpo2(), cursiva, document);
                addEstudiantesTable(estudiantes, bold, cursiva, document);
            } else {
                addParagraph(request.getCuerpo2(), cursiva, document);
            }

            addParagraph(request.getCuerpo3(), cursiva, document);

            // === Despedida ===
            document.add(new Paragraph(request.getDespedida(), cursiva));

            boolean esGrupal = estudiantes != null && !estudiantes.isEmpty();

            if (!esGrupal) {
                document.add(Chunk.NEWLINE);
            }

            // === Firma con imagen ===
            Image firmaImg = Image.getInstance(new ClassPathResource("static/firma.png").getURL());
            if (esGrupal) {
                firmaImg.scaleToFit(190, 120);
            } else {
                firmaImg.scaleToFit(300, 230);
            }
            firmaImg.setAlignment(Image.ALIGN_CENTER);
            document.add(firmaImg);

            // === Nombre y cargo ===
            Paragraph firma = new Paragraph(request.getFirmaNombre(), bold);
            firma.setAlignment(Element.ALIGN_CENTER);
            document.add(firma);
            Paragraph cargo = new Paragraph(request.getFirmaCargo(), bold);
            cargo.setAlignment(Element.ALIGN_CENTER);
            document.add(cargo);

            document.close();

            // Guardar en ruta externa y obtener la ruta completa
            String fileName = "carta_" + System.currentTimeMillis() + ".pdf";
            fullPath = outputDir + File.separator + fileName;

            try (FileOutputStream fos = new FileOutputStream(fullPath)) {
                fos.write(baos.toByteArray());
                logger.info("Archivo guardado en: {}", fullPath);
            } catch (IOException e) {
                logger.error("Error al guardar el PDF en disco", e);
                throw new RuntimeException("Error al guardar el archivo PDF", e);
            }
            return fullPath; // devolver la ruta completa
        } catch (Exception e) {
            logger.error("Error generando PDF dinámico", e);
            throw new RuntimeException("Error generando PDF dinámico", e);
        } finally {
            if (document != null && document.isOpen()) {
                document.close();
            }
        }
    }

    private Font headerFont(Color color) {
        return FontFactory.getFont(FontFactory.HELVETICA_BOLD, 17, color);
    }

    private void addParagraph(String text, Font font, Document document) throws DocumentException {
        if (text != null && !text.trim().isEmpty()) {
            Paragraph p = new Paragraph(text, font);
            p.setAlignment(Element.ALIGN_JUSTIFIED);
            document.add(p);
            document.add(Chunk.NEWLINE);
        }
    }

    private void addParagraphCompact(String text, Font font, Document document) throws DocumentException {
        if (text != null && !text.trim().isEmpty()) {
            Paragraph p = new Paragraph(text, font);
            p.setAlignment(Element.ALIGN_JUSTIFIED);
            p.setSpacingAfter(6f);
            document.add(p);
        }
    }

    private void addEstudiantesTable(List<Estudiante> estudiantes, Font boldFont, Font normalFont, Document document) throws DocumentException {
        PdfPTable tabla = new PdfPTable(3);
        tabla.setWidthPercentage(90);
        tabla.setWidths(new float[]{0.8f, 4f, 2.5f});
        tabla.setSpacingBefore(0f);
        tabla.setSpacingAfter(6f);

        Color headerBg = new Color(0x1a, 0x36, 0x5d);
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
        Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

        // Encabezados
        String[] headers = {"N°", "Nombre", "Código"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(5f);
            tabla.addCell(cell);
        }

        // Filas de datos
        for (int i = 0; i < estudiantes.size(); i++) {
            Estudiante est = estudiantes.get(i);

            PdfPCell numCell = new PdfPCell(new Phrase(String.valueOf(i + 1), cellFont));
            numCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            numCell.setPadding(4f);
            tabla.addCell(numCell);

            PdfPCell nombreCell = new PdfPCell(new Phrase(est.getNombre(), cellFont));
            nombreCell.setPadding(4f);
            tabla.addCell(nombreCell);

            PdfPCell codigoCell = new PdfPCell(new Phrase(est.getCodigo(), cellFont));
            codigoCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            codigoCell.setPadding(4f);
            tabla.addCell(codigoCell);
        }

        document.add(tabla);
    }
}