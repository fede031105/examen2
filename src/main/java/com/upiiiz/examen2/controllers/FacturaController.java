package com.upiiiz.examen2.controllers;

import com.upiiiz.examen2.entities.Factura;
import com.upiiiz.examen2.entities.Paciente;
import com.upiiiz.examen2.entities.ServicioMedico;
import com.upiiiz.examen2.services.FacturaService;
import com.upiiiz.examen2.services.ServicioMedicoService;
import com.upiiiz.examen2.services.PacienteService;
import com.upiiiz.examen2.services.PdfService;
import com.upiiiz.examen2.services.EmailService;
import com.upiiiz.examen2.repositories.FacturaRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/facturas")
public class FacturaController {

    @Autowired private FacturaService facturaService;
    @Autowired private ServicioMedicoService servicioMedicoService;
    @Autowired private PacienteService pacienteService;
    @Autowired private FacturaRepository facturaRepository;

    // NUEVAS HERRAMIENTAS
    @Autowired private PdfService pdfService;
    @Autowired private EmailService emailService;

    @GetMapping
    public String listarFacturas(Model model) {
        model.addAttribute("facturas", facturaService.obtenerTodas());
        return "facturas/listado";
    }

    @GetMapping("/nueva")
    public String nuevaFactura(Model model) {
        model.addAttribute("factura", new Factura());
        model.addAttribute("servicios", servicioMedicoService.obtenerTodos());
        model.addAttribute("pacientes", pacienteService.obtenerTodos());
        return "facturas/formulario";
    }

    @PostMapping("/guardar")
    public String guardarFactura(@ModelAttribute Factura factura) {
        factura.setPagada(false);
        facturaService.guardarFactura(factura);
        return "redirect:/facturas";
    }

    @GetMapping("/ver/{id}")
    public String verDetalle(@PathVariable Long id, Model model) {
        Factura factura = facturaService.obtenerPorId(id).orElseThrow();
        model.addAttribute("factura", factura);
        model.addAttribute("servicio", servicioMedicoService.obtenerPorId(factura.getServicioId()).get());
        return "invoice";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarFactura(@PathVariable Long id) {
        facturaRepository.deleteById(id);
        return "redirect:/facturas";
    }

    // --- ACCIÓN: REGISTRAR PAGO Y ENVIAR CORREO ---
    @GetMapping("/pagar/{id}")
    public String registrarPago(@PathVariable Long id, HttpSession session) {
        Factura factura = facturaService.obtenerPorId(id).orElseThrow();
        ServicioMedico servicio = servicioMedicoService.obtenerPorId(factura.getServicioId()).get();
        String nombreMedico = (String) session.getAttribute("nombreUsuario");

        // 1. Marcamos como pagada
        factura.setPagada(true);
        facturaRepository.save(factura);

        // 2. Buscamos el email del paciente
        String emailPaciente = "";
        for (Paciente p : pacienteService.obtenerTodos()) {
            if (p.getNombre().equals(factura.getClienteNombre())) {
                emailPaciente = p.getEmail();
                break;
            }
        }

        // 3. Generamos el PDF y lo enviamos (solo si tiene correo)
        if (!emailPaciente.isEmpty()) {
            byte[] archivoPdf = pdfService.generarFacturaPdf(factura, servicio, nombreMedico);
            emailService.enviarFacturaConPdf(emailPaciente, archivoPdf, factura.getId());
        }

        return "redirect:/facturas/ver/" + id + "?pagado=true";
    }

    // --- ACCIÓN: DESCARGAR/VER PDF DESDE EL NAVEGADOR ---
    @GetMapping("/pdf/{id}")
    public ResponseEntity<byte[]> generarPDF(@PathVariable Long id, HttpSession session) {
        Factura factura = facturaService.obtenerPorId(id).orElseThrow();
        ServicioMedico servicio = servicioMedicoService.obtenerPorId(factura.getServicioId()).get();
        String nombreMedico = (String) session.getAttribute("nombreUsuario");

        byte[] archivoPdf = pdfService.generarFacturaPdf(factura, servicio, nombreMedico);

        // Le decimos al navegador que es un archivo PDF para que lo muestre correctamente
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("inline", "Factura_" + id + ".pdf");

        return ResponseEntity.ok().headers(headers).body(archivoPdf);
    }
}