package com.tallerwebi.visita;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementación del servicio de negocio para el dominio Visita.
 */
@Service("servicioVisita")
@Transactional
public class ServicioVisitaImpl implements ServicioVisita {

    private final RepositorioVisita repositorioVisita;

    @Autowired
    public ServicioVisitaImpl(RepositorioVisita repositorioVisita) {
        this.repositorioVisita = repositorioVisita;
    }

    @Override
    public Visita registrarVisita(Visita visita) {
        return repositorioVisita.guardar(visita);
    }

    @Override
    public Visita buscarPorId(Long id) {
        return repositorioVisita.buscarPorId(id);
    }

    @Override
    public List<Visita> listarTodas() {
        return repositorioVisita.listarTodas();
    }

    @Override
    public Visita modificarVisita(Long id, Visita visita) {
        Visita existente = repositorioVisita.buscarPorId(id);
        if (existente == null) {
            throw new RuntimeException("La visita con id " + id + " no existe.");
        }
        return repositorioVisita.modificar(visita);
    }

    @Override
    public void eliminarVisita(Long id) {
        repositorioVisita.eliminar(id);
    }
}
