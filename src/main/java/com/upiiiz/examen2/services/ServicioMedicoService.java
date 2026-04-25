package com.upiiiz.examen2.services;

import com.upiiiz.examen2.entities.ServicioMedico;
import com.upiiiz.examen2.repositories.ServicioMedicoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ServicioMedicoService {

    @Autowired
    private ServicioMedicoRepository repository;

    // ACTUALIZADO: Ahora devuelve la lista ordenada alfabéticamente
    public Iterable<ServicioMedico> obtenerTodos() {
        return repository.findAllByOrderByNombreAsc();
    }

    // Los demás métodos se quedan igual
    public Optional<ServicioMedico> obtenerPorId(Long id) {
        return repository.findById(id);
    }

    public ServicioMedico guardar(ServicioMedico servicio) {
        return repository.save(servicio);
    }

    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}