package com.upiiiz.examen2.controllers;

import com.upiiiz.examen2.entities.Usuario;
import com.upiiiz.examen2.entities.Factura;
import com.upiiiz.examen2.repositories.UsuarioRepository;
import com.upiiiz.examen2.repositories.FacturaRepository;
import com.upiiiz.examen2.repositories.ServicioMedicoRepository;
import com.upiiiz.examen2.repositories.PacienteRepository;
import com.upiiiz.examen2.services.FacturaService;
import com.upiiiz.examen2.services.EmailService;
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
    @Autowired private EmailService emailService;

    @GetMapping("/")
    public String index() { return "redirect:/login"; }

    @GetMapping("/login")
    public String login() { return "login"; }

    // Mostrar página de registro
    @GetMapping("/register")
    public String register() { return "register"; }

    // --- NUEVO: RECIBIR DATOS Y GUARDAR USUARIO ---
    @PostMapping("/register")
    public String registrarUsuario(@RequestParam String nombre, @RequestParam String email, @RequestParam String password, Model model) {

        // 1. Verificamos si el correo ya está registrado en Aiven
        Optional<Usuario> userOpt = usuarioRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            model.addAttribute("error", "Este correo ya está registrado. Por favor, inicia sesión.");
            return "register"; // Lo regresamos al registro con el error
        }

        // 2. Si no existe, creamos el nuevo usuario
        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setNombre(nombre);
        nuevoUsuario.setEmail(email);
        nuevoUsuario.setPassword(password);

        // 3. Lo guardamos en la base de datos
        usuarioRepository.save(nuevoUsuario);

        // 4. Lo mandamos al login para que entre con su cuenta recién creada
        return "redirect:/login";
    }
    // ----------------------------------------------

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