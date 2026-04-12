package com.tallerwebi.dominio;

import java.util.List;

public interface RepositorioSucursal {

    List<ItemMenuSucursal> obtenerMenuPorSucursal(Long idSucursal);

    Sucursal modificar(Sucursal sucursalOriginal);

    Sucursal guardar(Sucursal sucursal);

    Sucursal buscarPorId(Long id);

    List<Sucursal> obtenerTodasLasSucursales();

    List<Sucursal> obtenerPorLocal(Local local);

}
