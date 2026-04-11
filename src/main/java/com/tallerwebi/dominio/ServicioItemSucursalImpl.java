package com.tallerwebi.dominio;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("servicioItemSucursal")
@Transactional
public class ServicioItemSucursalImpl implements ServicioItemSucursal {

    private final RepositorioItem repositorioItem;
    private final RepositorioSucursal repositorioSucursal;
    private final RepositorioLocal repositorioLocal;

    @Autowired
    public ServicioItemSucursalImpl(RepositorioItem repositorioItem, RepositorioSucursal repositorioSucursal, RepositorioLocal repositorioLocal) {
        this.repositorioItem = repositorioItem;
        this.repositorioSucursal = repositorioSucursal;
        this.repositorioLocal = repositorioLocal;
    }

    @Override
    public List<ItemMenuSucursal> obtenerMenuPorSucursal(Long idSucursal) {
        return repositorioSucursal.obtenerMenuPorSucursal(idSucursal);
    }
}
