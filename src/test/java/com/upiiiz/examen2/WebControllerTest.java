package com.upiiiz.examen2;

import com.upiiiz.examen2.controllers.WebController;
import com.upiiiz.examen2.entities.Usuario;
import com.upiiiz.examen2.repositories.*;
import com.upiiiz.examen2.services.*;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WebController.class)
public class WebControllerTest {

    @Autowired
    private MockMvc mockMvc; // Simula las peticiones HTTP del navegador

    // Simulamos todas las dependencias del controlador para no tocar la BD real
    @MockBean private UsuarioRepository usuarioRepository;
    @MockBean private FacturaService facturaService;
    @MockBean private FacturaRepository facturaRepository;
    @MockBean private ServicioMedicoRepository servicioMedicoRepository;
    @MockBean private PacienteRepository pacienteRepository;
    @MockBean private EmailService emailService;

    @Test
    public void alHacerLoginCorrecto_deberiaRedirigirAlDashboard() throws Exception {
        // 1. Preparamos nuestro dato "falso" en memoria
        Usuario mockUser = new Usuario();
        mockUser.setNombre("Federico Sanchez");
        mockUser.setEmail("admin@upiiz.ipn.mx");
        mockUser.setPassword("admin123");

        // 2. Le decimos a Mockito qué responder cuando el controlador busque en la base de datos
        Mockito.when(usuarioRepository.findByEmail("admin@upiiz.ipn.mx"))
                .thenReturn(Optional.of(mockUser));

        // 3. Ejecutamos la petición POST como si fueras tú llenando el formulario web
        mockMvc.perform(post("/login")
                        .param("email", "admin@upiiz.ipn.mx")
                        .param("password", "admin123"))
                // 4. Verificamos que el sistema haga la redirección (3xx) al dashboard
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }
}