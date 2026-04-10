package com.tallerwebi.dominio;

import java.util.List;

public interface RepositorioSucursal {
    Sucursal guardar(Sucursal sucursal);

    Sucursal modificar(Sucursal sucursalAlmacenada);

    Sucursal buscarPorId(Long id);

    List<Sucursal> obtenerTodasLasSucursales();

    List<Sucursal> obtenerPorLocal(Local local);
}
