package com.tallerwebi.item;

import java.util.List;
import java.util.UUID;

public interface ServicioItemSucursal {
    List<ItemMenuSucursal> obtenerMenuPorSucursal(UUID idSucursal, String emailDueno);
}
