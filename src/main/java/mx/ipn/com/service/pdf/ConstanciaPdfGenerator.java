package mx.ipn.com.service.pdf;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.geom.Rectangle;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfDocumentInfo;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.LineSeparator;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Text;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;

import mx.ipn.com.model.enums.Modalidad;

/**
 * Genera con iText la constancia de asistencia predeterminada (A4 horizontal).
 * Se usa cuando el organizador no sube su propio PDF.
 */
@Component
public class ConstanciaPdfGenerator {

    private static final Locale ES_MX = Locale.forLanguageTag("es-MX");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", ES_MX);
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm", ES_MX);

    // Colores de la marca (los mismos del front)
    private static final Color NAVY = new DeviceRgb(14, 36, 64);
    private static final Color TEAL = new DeviceRgb(23, 150, 166);
    private static final Color GRIS = new DeviceRgb(90, 99, 112);
    private static final Color GRIS_CLARO = new DeviceRgb(140, 148, 158);
    private static final Color ORO = new DeviceRgb(196, 154, 60);

    private final byte[] logo;

    public ConstanciaPdfGenerator() {
        try (InputStream in = new ClassPathResource("pdf/logo-bitacora.png").getInputStream()) {
            this.logo = in.readAllBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("No se encontro el logo de la constancia (pdf/logo-bitacora.png)", e);
        }
    }

    /** Escalas que se prueban en orden hasta que la constancia cabe en una hoja (textos muy largos). */
    private static final float[] ESCALAS = {1f, 0.85f, 0.72f, 0.6f, 0.5f};

    public byte[] generar(DatosConstancia d) {
        Resultado resultado = null;
        for (float escala : ESCALAS) {
            resultado = generar(d, escala);
            if (resultado.paginas() == 1) {
                break;
            }
        }
        return resultado.pdf();
    }

    private record Resultado(byte[] pdf, int paginas) {
    }

    /** {@code e} escala la letra y los espacios verticales (1 = tamano normal). */
    private Resultado generar(DatosConstancia d, float e) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        int paginas;
        try (PdfDocument pdf = new PdfDocument(new PdfWriter(salida));
             // immediateFlush=false: las paginas siguen abiertas para dibujar el marco al final
             Document doc = new Document(pdf, PageSize.A4.rotate(), false)) {

            PdfDocumentInfo info = pdf.getDocumentInfo();
            info.setTitle("Constancia de asistencia - " + d.evento());
            info.setAuthor("BitAcora");
            info.setSubject("Constancia de asistencia de " + d.alumno());
            info.setCreator("BitAcora");

            PdfFont regular = PdfFontFactory.createFont(StandardFonts.HELVETICA);
            PdfFont negritas = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            PdfFont cursiva = PdfFontFactory.createFont(StandardFonts.HELVETICA_OBLIQUE);
            doc.setFont(regular).setFontColor(NAVY);
            doc.setMargins(46 * e, 90, 60, 90);

            ImageData imagen = ImageDataFactory.create(logo);
            doc.add(new Image(imagen).setWidth(78 * e).setHorizontalAlignment(HorizontalAlignment.CENTER)
                    .setMarginBottom(4 * e));

            doc.add(centrado("Sistema Web de Gestión, Bitácora y Gamificación de Eventos Estudiantiles", regular, 9)
                    .setFontColor(GRIS_CLARO).setCharacterSpacing(0.4f).setMarginBottom(14 * e));

            doc.add(centrado("CONSTANCIA DE ASISTENCIA", negritas, 26 * e).setCharacterSpacing(3f * e)
                    .setMarginBottom(6 * e));
            doc.add(linea(TEAL, 2f, 110).setMarginBottom(18 * e));

            doc.add(centrado("Se otorga la presente constancia a", regular, 12 * e).setFontColor(GRIS));
            doc.add(centrado(d.alumno(), negritas, tamanoSegunLargo(d.alumno(), 30, 40) * e)
                    .setMarginTop(4 * e).setMarginBottom(2 * e));
            doc.add(linea(ORO, 0.8f, 340).setMarginBottom(12 * e));

            doc.add(centrado("por su asistencia al evento", regular, 12 * e).setFontColor(GRIS));
            doc.add(centrado(d.evento(), negritas, tamanoSegunLargo(d.evento(), 19, 60) * e)
                    .setFontColor(TEAL).setMarginTop(4 * e).setMarginBottom(10 * e));

            doc.add(new Paragraph(detalle(d))
                    .setFont(regular).setFontSize(11.5f * e).setFontColor(GRIS)
                    .setTextAlignment(TextAlignment.CENTER).setMultipliedLeading(1.35f)
                    .setWidth(UnitValue.createPercentValue(80)).setHorizontalAlignment(HorizontalAlignment.CENTER)
                    .setMarginBottom(6 * e));

            doc.add(new Paragraph()
                    .add(new Text("Asistencia verificada mediante ").setFont(regular))
                    .add(new Text(d.metodoVerificacion()).setFont(cursiva))
                    .add(new Text(" el " + d.fechaAsistencia().format(FECHA) + ".").setFont(regular))
                    .setFontSize(10 * e).setFontColor(GRIS_CLARO).setTextAlignment(TextAlignment.CENTER));

            // Firma
            doc.add(linea(NAVY, 0.6f, 210).setMarginTop(38 * e));
            doc.add(centrado("Comité organizador", negritas, 10 * e).setMarginTop(4 * e).setMarginBottom(0));
            doc.add(centrado(d.evento(), regular, 9 * e).setFontColor(GRIS_CLARO));

            // Pie de pagina y marco en cada pagina
            paginas = pdf.getNumberOfPages();
            for (int n = 1; n <= paginas; n++) {
                Rectangle pagina = pdf.getPage(n).getPageSize();
                doc.showTextAligned(new Paragraph()
                                .add(new Text("Folio " + d.folio()).setFont(negritas))
                                .add(new Text("  ·  Emitida el " + d.fechaEmision().format(FECHA)
                                        + "  ·  Documento generado automáticamente por BitAcora").setFont(regular))
                                .setFontSize(8).setFontColor(GRIS_CLARO),
                        pagina.getWidth() / 2, 36, n, TextAlignment.CENTER, VerticalAlignment.BOTTOM, 0);
                marco(new PdfCanvas(pdf.getPage(n)), pagina);
            }
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudo generar la constancia en PDF", ex);
        }
        return new Resultado(salida.toByteArray(), paginas);
    }

    /** "realizado el 15 de enero de 2027, de 16:00 a 19:00 h (3 horas), en Laboratorio 3, en modalidad presencial." */
    static String detalle(DatosConstancia d) {
        StringBuilder sb = new StringBuilder("realizado ");
        if (d.inicio().toLocalDate().equals(d.fin().toLocalDate())) {
            sb.append("el ").append(d.inicio().format(FECHA))
                    .append(", de ").append(d.inicio().format(HORA)).append(" a ").append(d.fin().format(HORA)).append(" h");
        } else {
            sb.append("del ").append(d.inicio().format(FECHA)).append(" (").append(d.inicio().format(HORA)).append(" h)")
                    .append(" al ").append(d.fin().format(FECHA)).append(" (").append(d.fin().format(HORA)).append(" h)");
        }
        String duracion = duracion(d);
        if (duracion != null) {
            sb.append(", con una duración de ").append(duracion);
        }
        if (StringUtils.hasText(d.lugar())) {
            sb.append(", en ").append(d.lugar().trim());
        }
        if (d.modalidad() != null) {
            sb.append(", en modalidad ").append(modalidad(d.modalidad()));
        }
        return sb.append('.').toString();
    }

    private static String duracion(DatosConstancia d) {
        long minutos = Duration.between(d.inicio(), d.fin()).toMinutes();
        if (minutos <= 0) {
            return null;
        }
        long horas = minutos / 60;
        long resto = minutos % 60;
        if (horas == 0) {
            return resto + " minutos";
        }
        String texto = horas + (horas == 1 ? " hora" : " horas");
        return resto == 0 ? texto : texto + " " + resto + " minutos";
    }

    private static String modalidad(Modalidad m) {
        return switch (m) {
            case PRESENCIAL -> "presencial";
            case VIRTUAL -> "virtual";
            case HIBRIDA -> "híbrida";
        };
    }

    /** Reduce la letra de textos largos (nombres de hasta 200 caracteres) para que todo quepa en una hoja. */
    static float tamanoSegunLargo(String texto, float normal, int largoNormal) {
        int largo = texto.length();
        if (largo <= largoNormal) {
            return normal;
        }
        if (largo <= largoNormal * 2) {
            return normal * 0.75f;
        }
        return normal * 0.55f;
    }

    private static Paragraph centrado(String texto, PdfFont fuente, float tamano) {
        return new Paragraph(texto).setFont(fuente).setFontSize(tamano)
                .setTextAlignment(TextAlignment.CENTER).setMargin(0);
    }

    private static LineSeparator linea(Color color, float grosor, float ancho) {
        SolidLine linea = new SolidLine(grosor);
        linea.setColor(color);
        return (LineSeparator) new LineSeparator(linea)
                .setWidth(UnitValue.createPointValue(ancho))
                .setHorizontalAlignment(HorizontalAlignment.CENTER);
    }

    /** Doble marco: uno navy grueso y uno teal delgado por dentro. */
    private static void marco(PdfCanvas canvas, Rectangle pagina) {
        canvas.saveState()
                .setStrokeColor(NAVY).setLineWidth(3.5f)
                .rectangle(22, 22, pagina.getWidth() - 44, pagina.getHeight() - 44).stroke()
                .setStrokeColor(TEAL).setLineWidth(0.8f)
                .rectangle(30, 30, pagina.getWidth() - 60, pagina.getHeight() - 60).stroke()
                .restoreState();
        canvas.release();
    }
}
