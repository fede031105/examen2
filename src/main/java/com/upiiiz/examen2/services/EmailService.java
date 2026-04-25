package com.upiiiz.examen2.services;

import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void enviarFacturaConPdf(String destinatario, byte[] pdfArchivo, Long folioFactura) {
        try {
            MimeMessage mensaje = mailSender.createMimeMessage();
            // El 'true' indica que el correo lleva archivos adjuntos (multipart)
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, true);

            helper.setTo(destinatario);
            helper.setSubject("Tu Comprobante Médico - Gestión Clínica (Folio #" + folioFactura + ")");
            helper.setText("Hola,\n\nAdjuntamos el comprobante de tu reciente visita y pago en nuestra clínica.\n\nGracias por tu preferencia.\nSaludos,\nEl equipo de Gestión Clínica.");

            // Adjuntamos el PDF en memoria
            helper.addAttachment("Comprobante_Clinico_" + folioFactura + ".pdf", new ByteArrayResource(pdfArchivo));

            mailSender.send(mensaje);
            System.out.println("¡Correo enviado con éxito a " + destinatario + "!");

        } catch (Exception e) {
            System.out.println("Error al enviar el correo: " + e.getMessage());
        }
    }
}