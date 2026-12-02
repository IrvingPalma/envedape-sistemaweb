package org.inicio.sistemaweb.services;

import com.aspose.words.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@Service
public class ReportService {

    @Autowired
    private StorageService storageService;

    private static final Logger logger = Logger.getLogger(ReportService.class.getName());

    public byte[] generatePdfFromTemplate(Map<String, Object> data, String templatePath, boolean isMultaReport) {
        try {
            // Descargar la plantilla desde el almacenamiento
            File templateFile = storageService.downloadTemplate(templatePath);

            // Cargar el documento de la plantilla
            Document doc = new Document(templateFile.getAbsolutePath());
            DocumentBuilder builder = new DocumentBuilder(doc);

            // Reemplazar los campos simples en la plantilla
            replaceSimpleFields(doc, data);

            // Mover el cursor al final del documento
            builder.moveToDocumentEnd();

            // Añadir el contenido dinámico al final del documento según el tipo de reporte
            if (isMultaReport) {
                addDynamicContentMultas(builder, data);
            } else {
                addDynamicContentInspecciones(builder, data);
            }

            // Convertir el documento de Word a PDF
            byte[] pdfBytes = convertDocxToPdf(doc);

            // Verificar si la conversión a PDF fue exitosa
            if (pdfBytes == null || pdfBytes.length == 0) {
                logger.severe("La conversión a PDF falló.");
                return null;
            }

            return pdfBytes;
        } catch (Exception e) {
            e.printStackTrace();
            logger.severe("Error al generar el PDF: " + e.getMessage());
            return null;
        }
    }

    private void replaceSimpleFields(Document doc, Map<String, Object> data) throws Exception {
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            if (!(entry.getValue() instanceof List)) {
                doc.getRange().replace("{{" + entry.getKey() + "}}", entry.getValue().toString(), false, false);
            }
        }
    }

    private void addDynamicContentMultas(DocumentBuilder builder, Map<String, Object> data) throws Exception {
        builder.getFont().setName("Calibri");
        builder.getFont().setColor(java.awt.Color.decode("#00008B")); // Azul oscuro

        List<Map<String, Object>> embarcaciones = (List<Map<String, Object>>) data.get("embarcaciones");
        for (Map<String, Object> embarcacion : embarcaciones) {
            builder.getFont().setBold(true);
            builder.getFont().setSize(23);
            builder.writeln("Multas de la embarcación " + embarcacion.get("nombres") + " - Matricula: " + embarcacion.get("matricula") + " - Contacto: " + embarcacion.get("celular"));
            builder.getFont().setBold(false);
            builder.getFont().setSize(18);

            List<Map<String, Object>> multas = (List<Map<String, Object>>) embarcacion.get("multas");
            for (Map<String, Object> multa : multas) {
                builder.getFont().setUnderline(Underline.SINGLE);
                builder.writeln("Multa " + multa.get("codigo") + " registrada el " + multa.get("fechaEmision"));
                builder.writeln();
                builder.getFont().setUnderline(Underline.NONE);
                builder.writeln("Monto registrado: " + multa.get("monto"));
                builder.writeln("Motivo de la multa: " + multa.get("motivo"));
                builder.writeln("Hora de emisión: " + multa.get("horaEmision"));
                builder.writeln("Peso de la pesca infractora (kilogramos): " + multa.get("peso"));
                builder.writeln("DNI de inspector responsable: " + multa.get("DNI"));

                if (multa.get("fotoUrl") != null) {
                    builder.writeln("Evidencia:");
                    builder.insertImage(multa.get("fotoUrl").toString(), 350, 350); // Ajusta el tamaño según sea necesario
                    builder.writeln(); // Espacio después de la imagen
                }

                builder.writeln(); // Espacio entre multas
            }
            builder.writeln(); // Espacio entre embarcaciones
        }
    }

    private void addDynamicContentInspecciones(DocumentBuilder builder, Map<String, Object> data) throws Exception {
        builder.getFont().setName("Calibri");
        builder.getFont().setColor(java.awt.Color.decode("#00008B")); // Azul oscuro

        if (data.containsKey("inspectores") && data.get("inspectores") instanceof List) {
            List<Map<String, Object>> inspectores = (List<Map<String, Object>>) data.get("inspectores");

            for (Map<String, Object> inspector : inspectores) {
                builder.getFont().setBold(true);
                builder.getFont().setSize(23);
                builder.writeln("Inspecciones del inspector " + inspector.get("nombres") + " " + inspector.get("apellidoPaterno") + " " + inspector.get("apellidoMaterno") + " – DNI: " + inspector.get("DNI"));
                builder.getFont().setBold(false);
                builder.getFont().setSize(18);

                List<Map<String, Object>> inspecciones = (List<Map<String, Object>>) inspector.get("inspecciones");
                for (Map<String, Object> inspeccion : inspecciones) {
                    builder.getFont().setUnderline(Underline.SINGLE);
                    builder.writeln("Inspección registrada el " + inspeccion.get("fechaInspeccion"));
                    builder.getFont().setUnderline(Underline.NONE);
                    builder.writeln();
                    builder.writeln("Resultado: " + inspeccion.get("resultado"));
                    builder.writeln("Matrícula de embarcación: " + inspeccion.get("matricula"));
                    builder.writeln("Nombre de la embarcación: " + inspeccion.get("nombreEmbarcacion"));
                    builder.writeln("Contacto de embarcación: " + inspeccion.get("celularEmbarcacion"));
                    builder.writeln("Ubicación: " + inspeccion.get("ubicacionInspeccion"));
                    builder.writeln();
                    builder.getFont().setBold(true);
                    builder.writeln("Pescas inspeccionadas:");
                    builder.getFont().setBold(false);

                    List<Map<String, Object>> pescas = (List<Map<String, Object>>) inspeccion.get("pescas");
                    for (Map<String, Object> pesca : pescas) {
                        builder.writeln("Pesca de " + pesca.get("pesoPesca") + " kilogramos. " + pesca.get("estadoVeda"));

                        List<Map<String, String>> fotos = (List<Map<String, String>>) pesca.get("fotos");
                        for (Map<String, String> foto : fotos) {
                            builder.insertImage(foto.get("fotoPesca"), 350, 350); // Ajusta el tamaño según sea necesario
                            builder.writeln(); // Espacio después de la imagen
                        }
                    }
                    builder.writeln(); // Espacio entre inspecciones
                }
                builder.writeln(); // Espacio entre inspectores
            }
        } else {
            builder.writeln("No se encontraron inspectores para el rango de fechas proporcionado.");
        }
    }

    private byte[] convertDocxToPdf(Document doc) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        doc.save(baos, SaveFormat.PDF);
        return baos.toByteArray();
    }
}
