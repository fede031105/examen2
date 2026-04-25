package com.upiiiz.examen2.controllers;

import com.upiiiz.examen2.entities.ServicioMedico;
import com.upiiiz.examen2.services.ServicioMedicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/servicios")
public class ServicioMedicoController {

    @Autowired
    private ServicioMedicoService servicioMedicoService;

    // LISTAR: Ver todos los servicios
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("servicios", servicioMedicoService.obtenerTodos());
        return "servicios/listado";
    }

    // MOSTRAR FORMULARIO: Crear nuevo
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("servicio", new ServicioMedico());
        return "servicios/formulario";
    }

    // GUARDAR: Procesa la creación o edición
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute ServicioMedico servicio) {
        servicioMedicoService.guardar(servicio);
        return "redirect:/servicios";
    }

    // EDITAR: Carga los datos en el formulario
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        model.addAttribute("servicio", servicioMedicoService.obtenerPorId(id).get());
        return "servicios/formulario";
    }

    // NUEVO: ELIMINAR SERVICIO
    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        servicioMedicoService.eliminar(id);
        return "redirect:/servicios";
    }
}