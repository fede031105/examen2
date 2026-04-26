package com.upiiiz.examen2;

import com.upiiiz.examen2.controllers.FacturaController;
import com.upiiiz.examen2.services.EmailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class Examen2ApplicationTests {

    @Autowired
    private FacturaController facturaController;

    @Autowired
    private EmailService emailService;

    @Test
    void elContextoDeLaAplicacionCargaCorrectamente() {
        // Esta es la prueba de integración más importante.
        // Si la aplicación levanta sin crashear y puede inyectar los controladores,
        // significa que Aiven, Thymeleaf y tus configuraciones están bien enlazadas.

        assertThat(facturaController).isNotNull();
        assertThat(emailService).isNotNull();
    }
}