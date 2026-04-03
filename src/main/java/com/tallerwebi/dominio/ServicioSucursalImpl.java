package com.tallerwebi.dominio;

import com.tallerwebi.presentacion.SucursalViewModel;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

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
    public void crearSucursal(SucursalViewModel sucursal, String emailDueno) {
        // 1. Buscamos el local del Dueño
        UsuarioDueno dueno = (UsuarioDueno) repositorioUsuario.buscarPorEmail(emailDueno);
        if (dueno == null || dueno.getLocal() == null) {
            throw new RuntimeException("No se encontró un local matriz asociado a tu cuenta.");
        }

        Sucursal nuevaSucursal = new Sucursal();
        nuevaSucursal.setNombre(sucursal.getNombre());
        nuevaSucursal.setCapacidad(sucursal.getCapacidad());
        nuevaSucursal.setAceptaReservas(sucursal.isAceptaReservas());

        DireccionSucursal direccion = new DireccionSucursal();
        direccion.setDireccionTexto(sucursal.getDireccionTexto());
        direccion.setLocalidad(sucursal.getLocalidad());
        direccion.setLatitud(sucursal.getLatitud());
        direccion.setLongitud(sucursal.getLongitud());
        nuevaSucursal.setLocal(dueno.getLocal());
        nuevaSucursal.setDireccion(direccion);

        String emailEncargado = sucursal.getEmailEncargado();

        // 2. NUEVO: Lógica de vinculación del Encargado
        // Validamos que el mail no venga nulo ni vacío (por si decide asignarlo después)
        if (emailEncargado != null && !emailEncargado.trim().isEmpty()) {
            Usuario usuarioAsignado = repositorioUsuario.buscarPorEmail(emailEncargado);

            // Validaciones de negocio estrictas
            if (usuarioAsignado == null) {
                throw new RuntimeException("No se encontró ninguna cuenta registrada con el email: " + emailEncargado);
            }
            if (usuarioAsignado.getRol() != RolUsuario.ENCARGADO) {
                throw new RuntimeException("El correo ingresado pertenece a un " + usuarioAsignado.getRol() + ", no a una cuenta de Staff.");
            }

            // Si todo está bien, lo vinculamos
            nuevaSucursal.setEncargado((UsuarioEncargado) usuarioAsignado);
        }

        // 3. Guardamos la sucursal (ahora con su dirección y su encargado)
        repositorioSucursal.guardar(nuevaSucursal);
    }

    @Override
    public List<SucursalViewModel> obtenerSucursales(String emailDueno) {
        UsuarioDueno dueno = (UsuarioDueno) repositorioUsuario.buscarPorEmail(emailDueno);

        if (dueno == null || dueno.getLocal() == null) {
            return new ArrayList<>();
        }

        List<Sucursal> sucursalesReales = dueno.getLocal().getSucursales();
        List<SucursalViewModel> dtos = new ArrayList<>();

        for (Sucursal s : sucursalesReales) {
            SucursalViewModel dto = new SucursalViewModel();
            dto.setId(s.getId());
            dto.setNombre(s.getNombre());
            dto.setCapacidad(s.getCapacidad());
            dto.setAceptaReservas(s.getAceptaReservas());

            // Mapeo de dirección con check de nulidad
            if (s.getDireccion() != null) {
                dto.setDireccionTexto(s.getDireccion().getDireccionTexto());
                dto.setLocalidad(s.getDireccion().getLocalidad());
                dto.setLatitud(s.getDireccion().getLatitud());
                dto.setLongitud(s.getDireccion().getLongitud());
            }

            // Mapeo del encargado
            if (s.getEncargado() != null) {
                dto.setEmailEncargado(s.getEncargado().getEmail());
                dto.setNombreEncargado(s.getEncargado().getNombre());
            }

            dtos.add(dto);
        }

        return dtos;
    }
}
