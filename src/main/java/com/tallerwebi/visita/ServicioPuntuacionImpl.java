package com.tallerwebi.visita;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementación del servicio de negocio para el dominio Puntuacion.
 */
@Service("servicioPuntuacion")
@Transactional
public class ServicioPuntuacionImpl implements ServicioPuntuacion {

    private final RepositorioPuntuacion repositorioPuntuacion;

    @Autowired
    public ServicioPuntuacionImpl(RepositorioPuntuacion repositorioPuntuacion) {
        this.repositorioPuntuacion = repositorioPuntuacion;
    }

    @Override
    public Puntuacion registrarPuntuacion(Puntuacion puntuacion) {
        Puntuacion guardada = repositorioPuntuacion.guardar(puntuacion);
        if (guardada != null && guardada.getItemMenuSucursal() != null) {
            Double nuevoPromedio = repositorioPuntuacion.calcularPromedioPorItemMenuSucursal(
                    guardada.getItemMenuSucursal().getId());
            guardada.getItemMenuSucursal().setPromedio(nuevoPromedio);
        }
        return guardada;
    }

    @Override
    public Puntuacion buscarPorId(Long id) {
        return repositorioPuntuacion.buscarPorId(id);
    }

    @Override
    public List<Puntuacion> listarTodas() {
        return repositorioPuntuacion.listarTodas();
    }

    @Override
    public Puntuacion modificarPuntuacion(Long id, Puntuacion puntuacion) {
        Puntuacion existente = repositorioPuntuacion.buscarPorId(id);
        if (existente == null) {
            throw new RuntimeException("La puntuacion con id " + id + " no existe.");
        }
        return repositorioPuntuacion.modificar(puntuacion);
    }

    @Override
    public void eliminarPuntuacion(Long id) {
        repositorioPuntuacion.eliminar(id);
    }
}
