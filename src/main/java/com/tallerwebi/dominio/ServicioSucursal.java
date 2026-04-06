package com.tallerwebi.dominio;

import com.tallerwebi.presentacion.EdicionMenuViewModel;
import com.tallerwebi.presentacion.SucursalViewModel;

import java.util.List;

public interface ServicioSucursal {
    void crearSucursal(SucursalViewModel sucursal, String emailDueno);
    List<SucursalViewModel> obtenerSucursales(String emailDueno);

    EdicionMenuViewModel obtenerMenuParaEdicion(Long sucursalId, String emailDueno);

    void guardarMenuSucursal(EdicionMenuViewModel menuEditado, String emailDueno);
}
