package com.tallerwebi.dominio;

import java.util.List;

public interface ServicioItemSucursal {
    List<ItemMenuSucursal> obtenerMenuPorSucursal(Long idSucursal, String emailDueno);
}
