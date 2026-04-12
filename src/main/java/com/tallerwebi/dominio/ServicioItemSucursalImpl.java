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
    public List<ItemMenuSucursal> obtenerMenuPorSucursal(Long idSucursal, String emailDueno) {
        Sucursal sucursal = repositorioSucursal.buscarPorId(idSucursal);

        // 1. Siempre validamos que exista primero
        if (sucursal == null) {
            throw new RuntimeException("La sucursal solicitada no existe.");
        }

        // 2. ESCUDO ANTI-IDOR: Si NO es el dueño, lanzamos la excepción y cortamos todo
        if (!sucursal.getLocal().getDuenio().getEmail().equals(emailDueno)) {
            throw new RuntimeException("Acceso denegado: El dueño no tiene acceso a esta sucursal.");
        }

        // 3. Si superó las dos validaciones anteriores, es el dueño real. Devolvemos la info.
        return repositorioSucursal.obtenerMenuPorSucursal(idSucursal);
    }
}
