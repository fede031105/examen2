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

    // MÉTODO 1: Enviar Factura
    public void enviarFacturaConPdf(String destinatario, byte[] pdfArchivo, Long folioFactura) {
        try {
            MimeMessage mensaje = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, true);

            helper.setTo(destinatario);
            helper.setSubject("Tu Comprobante Médico - Gestión Clínica (Folio #" + folioFactura + ")");
            helper.setText("Hola,\n\nAdjuntamos el comprobante de tu reciente visita y pago en nuestra clínica.\n\nGracias por tu preferencia.\nSaludos,\nEl equipo de Gestión Clínica.");

            helper.addAttachment("Comprobante_Clinico_" + folioFactura + ".pdf", new ByteArrayResource(pdfArchivo));

            mailSender.send(mensaje);
            System.out.println("¡Correo enviado con éxito a " + destinatario + "!");

        } catch (Exception e) {
            System.out.println("Error al enviar el correo: " + e.getMessage());
        }
    }

    // MÉTODO 2: Enviar Recuperación de Contraseña
    public void enviarRecuperacion(String destinatario, String password, String nombre) {
        try {
            MimeMessage mensaje = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, false);

            helper.setTo(destinatario);
            helper.setSubject("Recuperación de Contraseña - Gestión Clínica");
            helper.setText("Hola " + nombre + ",\n\nHas solicitado recuperar tu acceso.\nTu contraseña actual es: " + password + "\n\nTe recomendamos guardarla en un lugar seguro.\n\nSaludos,\nEl equipo de Gestión Clínica.");

            mailSender.send(mensaje);
            System.out.println("Correo de recuperación enviado a " + destinatario);

        } catch (Exception e) {
            System.out.println("Error al enviar correo de recuperación: " + e.getMessage());
        }
    }
}