package com.tallerwebi.dominio;

import java.util.List;

public interface RepositorioSucursal {
    void guardar(Sucursal sucursal);

    List<ItemMenuSucursal> obtenerMenuPorSucursal(Long idSucursal);

    Sucursal buscarPorId(Long id);

    Sucursal modificar(Sucursal sucursalOriginal);
}
