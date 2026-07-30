package com.tallerwebi.sucursal;

import com.tallerwebi.item.ItemMenuSucursal;
import com.tallerwebi.local.Local;

import java.util.List;
import java.util.UUID;

/**
 * Contrato del repositorio de Sucursal.
 * Solo depende de tipos dentro del mismo paquete ({@code sucursal}) o de {@code item}.
 */
public interface RepositorioSucursal {

    Sucursal guardar(Sucursal sucursal);

    Sucursal modificar(Sucursal sucursal);

    Sucursal buscarPorId(UUID id);

    List<Sucursal> obtenerTodasLasSucursales();

    List<Sucursal> obtenerPorLocal(Local local);

    /**
     * Recupera el menú completo activo de una sucursal (ítems + precios).
     * Candidato principal a {@code @Cacheable} en la implementación.
     */
    List<ItemMenuSucursal> obtenerMenuPorSucursal(UUID idSucursal);

    /**
     * Busca ítems de menú de sucursales por coincidencia de nombre o descripción,
     * ordenados descendentemente por la calificación promedio del ítem.
     */
    List<ItemMenuSucursal> buscarPorItemOrdenadoPorCalificacion(String query);
}
