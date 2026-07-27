package com.tallerwebi.fidelizacion;

import java.util.List;
import java.util.UUID;

/**
 * Puerto del repositorio del dominio Canje.
 */
public interface RepositorioCanje {

    Canje guardar(Canje canje);

    Canje buscarPorId(UUID id);

    List<Canje> listarTodas();

    List<Canje> listarPorCliente(UUID idCliente);

    Canje modificar(Canje canje);

    void eliminar(UUID id);
}
