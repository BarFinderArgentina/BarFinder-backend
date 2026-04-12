package com.tallerwebi.dominio;

import java.util.List;

public interface RepositorioMenu {
    ItemMenuSucursal buscarPorSucursalYItem(Long sucursalId, Long itemId);

    void guardarOActualizar(ItemMenuSucursal itemMenu);

    List<ItemMenuSucursal> buscarPorSucursal(Long sucursalId);
}
