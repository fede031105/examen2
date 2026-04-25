package com.upiiiz.examen2.repositories;

import com.upiiiz.examen2.entities.ServicioMedico;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServicioMedicoRepository extends CrudRepository<ServicioMedico, Long> {

    // NUEVO: Método mágico de Spring para ordenar alfabéticamente de la A a la Z
    Iterable<ServicioMedico> findAllByOrderByNombreAsc();

}