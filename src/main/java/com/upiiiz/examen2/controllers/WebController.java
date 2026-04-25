package com.upiiiz.examen2.controllers;

import com.upiiiz.examen2.entities.Usuario;
import com.upiiiz.examen2.entities.Factura;
import com.upiiiz.examen2.repositories.UsuarioRepository;
import com.upiiiz.examen2.repositories.FacturaRepository;
import com.upiiiz.examen2.repositories.ServicioMedicoRepository;
import com.upiiiz.examen2.repositories.PacienteRepository;
import com.upiiiz.examen2.services.FacturaService;
import com.upiiiz.examen2.services.EmailService; // IMPORTANTE
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class WebController {

    @Autowired private FacturaService facturaService;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private FacturaRepository facturaRepository;
    @Autowired private ServicioMedicoRepository servicioMedicoRepository;
    @Autowired private PacienteRepository pacienteRepository;
    @Autowired private EmailService emailService; // IMPORTANTE

    @GetMapping("/")
    public String index() { return "redirect:/login"; }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/register")
    public String register() { return "register"; }

    @PostMapping("/login")
    public String loginUsuario(@RequestParam String email, @RequestParam String password, HttpSession session, Model model) {
        Optional<Usuario> userOpt = usuarioRepository.findByEmail(email);
        if (userOpt.isPresent() && userOpt.get().getPassword().equals(password)) {
            session.setAttribute("nombreUsuario", userOpt.get().getNombre());
            return "redirect:/dashboard";
        }
        model.addAttribute("error", "Correo o contraseña incorrectos");
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    // --- RUTAS DE RECUPERACIÓN DE CONTRASEÑA ---
    @GetMapping("/recuperar")
    public String mostrarRecuperar() {
        return "recuperar";
    }

    @PostMapping("/recuperar")
    public String procesarRecuperacion(@RequestParam String email, Model model) {
        Optional<Usuario> userOpt = usuarioRepository.findByEmail(email);

        if (userOpt.isPresent()) {
            Usuario user = userOpt.get();
            emailService.enviarRecuperacion(user.getEmail(), user.getPassword(), user.getNombre());
            model.addAttribute("exito", "¡Listo! Te hemos enviado tu contraseña por correo.");
        } else {
            model.addAttribute("error", "No encontramos ninguna cuenta con ese correo.");
        }
        return "recuperar";
    }
    // -------------------------------------------

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (session.getAttribute("nombreUsuario") == null) return "redirect:/login";

        long totalPacientes = pacienteRepository.count();
        long totalServicios = servicioMedicoRepository.count();
        long totalFacturas = facturaRepository.count();

        double ingresos = 0.0;
        for (Factura f : facturaService.obtenerTodas()) {
            if (f.isPagada() && f.getTotal() != null) {
                ingresos += f.getTotal();
            }
        }

        model.addAttribute("numPacientes", totalPacientes);
        model.addAttribute("numServicios", totalServicios);
        model.addAttribute("numFacturas", totalFacturas);
        model.addAttribute("ingresos", ingresos);

        return "dashboard";
    }
}