package com.tallerwebi.item;

import com.tallerwebi.sucursal.RepositorioSucursal;
import com.tallerwebi.sucursal.Sucursal;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service("servicioItemSucursal")
@Transactional
public class ServicioItemSucursalImpl implements ServicioItemSucursal {

    private final RepositorioSucursal repositorioSucursal;

    @Autowired
    public ServicioItemSucursalImpl(RepositorioSucursal repositorioSucursal) {
        this.repositorioSucursal = repositorioSucursal;
    }

    @Override
    public List<ItemMenuSucursal> obtenerMenuPorSucursal(UUID idSucursal, String emailDueno) {
        Sucursal sucursal = repositorioSucursal.buscarPorId(idSucursal);

        if (sucursal == null) {
            throw new RuntimeException("La sucursal solicitada no existe.");
        }

        if (!sucursal.getLocal().getDueno().getEmail().equals(emailDueno)) {
            throw new RuntimeException("Acceso denegado: El dueño no tiene acceso a esta sucursal.");
        }

        return repositorioSucursal.obtenerMenuPorSucursal(idSucursal);
    }
}
