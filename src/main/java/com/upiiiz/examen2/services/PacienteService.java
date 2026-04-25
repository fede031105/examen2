package com.upiiiz.examen2.services;
import com.upiiiz.examen2.entities.Paciente;
import com.upiiiz.examen2.repositories.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PacienteService {
    @Autowired private PacienteRepository repository;
    public Iterable<Paciente> obtenerTodos() { return repository.findAll(); }
    public Paciente guardar(Paciente paciente) { return repository.save(paciente); }
    public void eliminar(Long id) { repository.deleteById(id); }
}