package com.tallerwebi.item;

import java.util.List;
import java.util.UUID;

/**
 * Contrato del repositorio que gestiona la configuración del menú
 * de cada ítem en cada sucursal (ItemMenuSucursal).
 */
public interface RepositorioMenu {
    ItemMenuSucursal buscarPorId(UUID id);
    ItemMenuSucursal buscarPorSucursalYItem(UUID sucursalId, UUID itemId);
    void guardarOActualizar(ItemMenuSucursal itemMenu);
    List<ItemMenuSucursal> buscarPorSucursal(UUID sucursalId);
}
