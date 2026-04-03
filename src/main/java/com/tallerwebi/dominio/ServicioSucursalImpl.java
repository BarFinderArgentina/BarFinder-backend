package com.tallerwebi.dominio;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("servicioSucursal")
@Transactional
public class ServicioSucursalImpl implements ServicioSucursal {

    private final RepositorioSucursal repositorioSucursal;
    private final RepositorioUsuario repositorioUsuario;

    @Autowired
    public ServicioSucursalImpl(RepositorioSucursal repositorioSucursal, RepositorioUsuario repositorioUsuario) {
        this.repositorioSucursal = repositorioSucursal;
        this.repositorioUsuario = repositorioUsuario;
    }

    @Override
    public void crearSucursal(Sucursal sucursal, String emailDueno) {
        // 1. Buscamos al dueño en la base de datos
        UsuarioDueno dueno = (UsuarioDueno) repositorioUsuario.buscarPorEmail(emailDueno);

        // 2. Validación de seguridad y negocio
        if (dueno == null || dueno.getLocal() == null) {
            throw new RuntimeException("No se encontró un local matriz asociado a tu cuenta.");
        }

        // 3. Asociamos la sucursal al local del dueño
        sucursal.setLocal(dueno.getLocal());

        // 4. Guardamos la sucursal (al estar en true por defecto en AuditableEntity, ya queda activa)
        repositorioSucursal.guardar(sucursal);
    }
}
