package mx.ipn.com.service.pdf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.canvas.parser.PdfTextExtractor;

import mx.ipn.com.model.enums.Modalidad;

class ConstanciaPdfGeneratorTest {

    private final ConstanciaPdfGenerator generador = new ConstanciaPdfGenerator();

    @Test
    void generaUnaHojaConLosDatosDeLaAsistencia() throws IOException {
        DatosConstancia datos = new DatosConstancia(
                "Ana Martínez", "Hackathon IPN 2026",
                LocalDateTime.of(2026, 11, 20, 9, 0), LocalDateTime.of(2026, 11, 21, 9, 0),
                "Edificio de Gobierno, Zacatenco", Modalidad.HIBRIDA, "Código QR",
                LocalDate.of(2026, 11, 20), "BA-2026-000003", LocalDate.of(2026, 12, 14));

        byte[] pdf = generador.generar(datos);

        assertTrue(new String(pdf, 0, 5, StandardCharsets.US_ASCII).startsWith("%PDF-"));
        try (PdfDocument doc = new PdfDocument(new PdfReader(new ByteArrayInputStream(pdf)))) {
            assertEquals(1, doc.getNumberOfPages());
            // El texto extraido trae saltos de linea donde el parrafo se parte
            String texto = PdfTextExtractor.getTextFromPage(doc.getFirstPage()).replaceAll("\\s+", " ");
            assertTrue(texto.contains("CONSTANCIA DE ASISTENCIA"));
            assertTrue(texto.contains("Ana Martínez"));
            assertTrue(texto.contains("Hackathon IPN 2026"));
            assertTrue(texto.contains("con una duración de 24 horas"));
            assertTrue(texto.contains("modalidad híbrida"));
            assertTrue(texto.contains("Folio BA-2026-000003"));
            assertTrue(texto.contains("14 de diciembre de 2026"));
        }
    }

    @Test
    void textosAlMaximoPermitidoCabenEnUnaHoja() throws IOException {
        // Largos maximos de las columnas: nombre+apellido 100+100, evento 150, lugar 200, metodo 100
        DatosConstancia datos = new DatosConstancia(
                "N".repeat(100) + " " + "A".repeat(100), "Evento ".repeat(21).trim(),
                LocalDateTime.of(2026, 1, 1, 8, 0), LocalDateTime.of(2026, 1, 3, 18, 30),
                "Lugar ".repeat(33).trim(), Modalidad.PRESENCIAL, "M".repeat(100),
                LocalDate.of(2026, 1, 1), "BA-2026-999999", LocalDate.of(2026, 1, 4));

        try (PdfDocument doc = new PdfDocument(new PdfReader(new ByteArrayInputStream(generador.generar(datos))))) {
            assertEquals(1, doc.getNumberOfPages());
        }
    }

    @Test
    void detalleDeUnEventoDeUnSoloDia() {
        DatosConstancia datos = new DatosConstancia(
                "Luis", "Taller", LocalDateTime.of(2027, 1, 15, 16, 0), LocalDateTime.of(2027, 1, 15, 19, 30),
                null, Modalidad.VIRTUAL, "Lista", LocalDate.of(2027, 1, 15), "BA-2027-000001", LocalDate.of(2027, 1, 16));

        assertEquals("realizado el 15 de enero de 2027, de 16:00 a 19:30 h, con una duración de 3 horas 30 minutos, "
                + "en modalidad virtual.", ConstanciaPdfGenerator.detalle(datos));
    }
}
