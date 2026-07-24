package com.tallerwebi.item;

import java.util.List;

public interface ServicioItemSucursal {
    List<ItemMenuSucursal> obtenerMenuPorSucursal(Long idSucursal, String emailDueno);
}
