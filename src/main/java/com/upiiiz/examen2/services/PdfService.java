package com.upiiiz.examen2.services;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.upiiiz.examen2.entities.Factura;
import com.upiiiz.examen2.entities.ServicioMedico;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.awt.Color;
import java.time.format.DateTimeFormatter;

@Service
public class PdfService {

    public byte[] generarFacturaPdf(Factura factura, ServicioMedico servicio, String nombreMedico) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Document documento = new Document(PageSize.A4);

        try {
            PdfWriter.getInstance(documento, salida);
            documento.open();

            // 1. Título del Documento
            Font fuenteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, Color.BLUE);
            documento.add(new Paragraph("SISTEMA DE GESTIÓN CLÍNICA", fuenteTitulo));
            documento.add(new Paragraph("Comprobante de Servicio Médico\n\n"));

            // 2. Datos Generales
            Font fuenteNormal = FontFactory.getFont(FontFactory.HELVETICA, 12);
            Font fuenteNegrita = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);

            documento.add(new Paragraph("Folio de Venta: #" + factura.getId(), fuenteNegrita));
            documento.add(new Paragraph("Fecha: " + factura.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), fuenteNormal));
            documento.add(new Paragraph("Médico Emisor: Dr(a). " + nombreMedico, fuenteNormal));
            documento.add(new Paragraph("Paciente: " + factura.getClienteNombre() + "\n\n", fuenteNormal));

            // 3. Tabla de Conceptos
            PdfPTable tabla = new PdfPTable(4);
            tabla.setWidthPercentage(100);
            tabla.setWidths(new float[]{1f, 4f, 2f, 2f}); // Tamaños de las columnas

            // Encabezados de tabla
            String[] encabezados = {"Cant.", "Servicio", "Precio Unitario", "Subtotal"};
            for (String encabezado : encabezados) {
                PdfPCell celda = new PdfPCell(new Phrase(encabezado, fuenteNegrita));
                celda.setBackgroundColor(Color.LIGHT_GRAY);
                celda.setPadding(5);
                tabla.addCell(celda);
            }

            // Datos de la tabla
            tabla.addCell(String.valueOf(factura.getCantidad()));
            tabla.addCell(servicio.getNombre());
            tabla.addCell("$" + servicio.getPrecio());
            tabla.addCell("$" + factura.getTotal());

            documento.add(tabla);

            // 4. Totales y Estado
            documento.add(new Paragraph("\nTotal Final: $" + factura.getTotal(), fuenteNegrita));

            String estado = factura.isPagada() ? "PAGADO CON ÉXITO" : "PENDIENTE DE PAGO";
            Font fuenteEstado = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, factura.isPagada() ? Color.GREEN : Color.RED);
            documento.add(new Paragraph("\nESTADO: " + estado, fuenteEstado));

            documento.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return salida.toByteArray(); // Devuelve el PDF en formato de bytes
    }
}