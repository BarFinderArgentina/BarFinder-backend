package com.tallerwebi.item;

import java.util.List;

/**
 * Contrato del repositorio que gestiona la configuración del menú
 * de cada ítem en cada sucursal (ItemMenuSucursal).
 */
public interface RepositorioMenu {
    ItemMenuSucursal buscarPorSucursalYItem(Long sucursalId, Long itemId);
    void guardarOActualizar(ItemMenuSucursal itemMenu);
    List<ItemMenuSucursal> buscarPorSucursal(Long sucursalId);
}
