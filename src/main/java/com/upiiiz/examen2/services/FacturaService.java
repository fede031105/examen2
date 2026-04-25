package com.upiiiz.examen2.services;

import com.upiiiz.examen2.entities.Factura;
import com.upiiiz.examen2.entities.ServicioMedico;
import com.upiiiz.examen2.repositories.FacturaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class FacturaService {

    @Autowired
    private FacturaRepository facturaRepository;

    @Autowired
    private ServicioMedicoService servicioMedicoService;

    // LEER: Obtener todas las facturas
    public Iterable<Factura> obtenerTodas() {
        return facturaRepository.findAll();
    }

    // CREAR: Guardar factura y calcular el total automáticamente
    public void guardarFactura(Factura factura) {
        // Buscamos el precio del servicio para calcular el total
        ServicioMedico servicio = servicioMedicoService.obtenerPorId(factura.getServicioId()).get();
        factura.setTotal(servicio.getPrecio() * factura.getCantidad());
        facturaRepository.save(factura);
    }

    // LEER (NUEVO PARA EL INVOICE): Obtener una factura específica por su ID
    public Optional<Factura> obtenerPorId(Long id) {
        return facturaRepository.findById(id);
    }
}