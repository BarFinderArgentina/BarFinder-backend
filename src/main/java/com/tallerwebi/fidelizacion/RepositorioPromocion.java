package com.tallerwebi.fidelizacion;

import java.util.List;
import java.util.UUID;

/**
 * Puerto del repositorio del dominio Promocion.
 */
public interface RepositorioPromocion {

    Promocion guardar(Promocion promocion);

    Promocion buscarPorId(UUID id);

    List<Promocion> listarTodas();

    Promocion modificar(Promocion promocion);

    void eliminar(UUID id);
}
