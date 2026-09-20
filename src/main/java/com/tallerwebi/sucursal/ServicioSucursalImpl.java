package com.tallerwebi.sucursal;

import com.tallerwebi.item.Item;
import com.tallerwebi.item.ItemMenuSucursal;
import com.tallerwebi.item.RepositorioItem;
import com.tallerwebi.item.RepositorioMenu;
import com.tallerwebi.local.Local;
import com.tallerwebi.local.RepositorioLocal;
import com.tallerwebi.sucursal.dto.*;
import com.tallerwebi.usuario.Dueno;
import com.tallerwebi.usuario.Encargado;
import com.tallerwebi.usuario.RepositorioUsuario;
import com.tallerwebi.usuario.Usuario;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service("servicioSucursal")
@Transactional
public class ServicioSucursalImpl implements ServicioSucursal {

    private final RepositorioSucursal repositorioSucursal;
    private final RepositorioUsuario repositorioUsuario;
    private final RepositorioItem repositorioItem;
    private final RepositorioMenu repositorioMenu;
    private final RepositorioLocal repositorioLocal;

    @Autowired
    public ServicioSucursalImpl(RepositorioSucursal repositorioSucursal,
                                RepositorioUsuario repositorioUsuario,
                                RepositorioItem repositorioItem,
                                RepositorioMenu repositorioMenu,
                                RepositorioLocal repositorioLocal) {
        this.repositorioSucursal = repositorioSucursal;
        this.repositorioUsuario = repositorioUsuario;
        this.repositorioItem = repositorioItem;
        this.repositorioMenu = repositorioMenu;
        this.repositorioLocal = repositorioLocal;
    }

    @Override
    @CacheEvict(value = "sucursales", key = "#emailDueno")
    public SucursalResponseDTO crearSucursal(SucursalRequestDTO request, String emailDueno) {
        Dueno dueno = validarYObtenerDueno(emailDueno);
        Local local = repositorioLocal.buscarPorDuenio(dueno);
        if (local == null) {
            throw new RuntimeException("No tenés un local matriz registrado.");
        }

        Sucursal nuevaSucursal = new Sucursal();
        nuevaSucursal.setNombre(request.getNombre());
        nuevaSucursal.setCapacidad(request.getCapacidad());
        nuevaSucursal.setAceptaReservas(request.isAceptaReservas());
        if (request.getVibeTags() != null) {
            nuevaSucursal.setVibeTags(new ArrayList<>(request.getVibeTags()));
        }

        DireccionSucursal direccion = new DireccionSucursal();
        direccion.setDireccionTexto(request.getDireccionTexto());
        direccion.setLocalidad(request.getLocalidad());
        direccion.setLatitud(request.getLatitud());
        direccion.setLongitud(request.getLongitud());

        nuevaSucursal.setLocal(local);
        nuevaSucursal.setDireccion(direccion);

        String emailEncargado = request.getEmailEncargado();
        if (emailEncargado != null && !emailEncargado.trim().isEmpty()) {
            Encargado encargado = validarYObtenerEncargado(emailEncargado);
            nuevaSucursal.setEncargado(encargado);
        }

        Sucursal persistida = repositorioSucursal.guardar(nuevaSucursal);
        return mapearAResponseDTO(persistida);
    }

    @Override
    @Cacheable(value = "sucursales", key = "#emailDueno")
    public List<SucursalResponseDTO> obtenerSucursales(String emailDueno) {
        Dueno dueno = validarYObtenerDueno(emailDueno);
        Local local = repositorioLocal.buscarPorDuenio(dueno);

        if (local == null) {
            return new ArrayList<>();
        }

        List<Sucursal> sucursalesReales = repositorioSucursal.obtenerPorLocal(local);
        List<SucursalResponseDTO> dtos = new ArrayList<>();

        for (Sucursal s : sucursalesReales) {
            dtos.add(mapearAResponseDTO(s));
        }

        return dtos;
    }

    @Override
    @Cacheable(value = "menus", key = "#sucursalId")
    public List<MenuItemResponseDTO> obtenerMenuParaEdicion(UUID sucursalId, String emailDueno) {
        Dueno dueno = validarYObtenerDueno(emailDueno);
        Local local = repositorioLocal.buscarPorDuenio(dueno);
        if (local == null) {
            throw new RuntimeException("Local no encontrado.");
        }

        Sucursal sucursalActual = repositorioSucursal.buscarPorId(sucursalId);
        if (sucursalActual == null || sucursalActual.getLocal() == null || !sucursalActual.getLocal().getId().equals(local.getId())) {
            throw new RuntimeException("Sucursal no encontrada o no autorizada.");
        }

        List<Item> catalogoMaestro = repositorioItem.listarPorLocal(local);
        List<MenuItemResponseDTO> resultado = new ArrayList<>();

        for (Item itemMaestro : catalogoMaestro) {
            MenuItemResponseDTO fila = new MenuItemResponseDTO();
            fila.setNombre(itemMaestro.getNombre());
            fila.setCategoria(itemMaestro.getTipo() != null ? itemMaestro.getTipo().toString() : "");
            fila.setUrlImagen(itemMaestro.getUrlImagen());

            ItemMenuSucursal itemExistente = repositorioMenu.buscarPorSucursalYItem(sucursalId, itemMaestro.getId());

            if (itemExistente != null) {
                fila.setItemMenuId(itemExistente.getId());
                fila.setPrecio(itemExistente.getPrecio() != null ? itemExistente.getPrecio() : 0.0);
                fila.setActivo(itemExistente.isActivo());
                fila.setAgotado(itemExistente.isAgotado());
                fila.setPromedio(itemExistente.getPromedio() != null ? itemExistente.getPromedio() : 0.0);
            } else {
                fila.setPrecio(0.0);
                fila.setActivo(false);
                fila.setAgotado(false);
                fila.setPromedio(0.0);
            }

            resultado.add(fila);
        }

        return resultado;
    }

    @Override
    @CacheEvict(value = "sucursales", key = "#emailDueno")
    public SucursalResponseDTO editarSucursal(UUID id, SucursalRequestDTO request, String emailDueno) {
        Sucursal sucursalOriginal = repositorioSucursal.buscarPorId(id);

        if (sucursalOriginal == null) {
            throw new RuntimeException("La sucursal que intentás editar no existe en el sistema.");
        }

        if (sucursalOriginal.getLocal() == null || sucursalOriginal.getLocal().getDueno() == null ||
                !sucursalOriginal.getLocal().getDueno().getEmail().equals(emailDueno)) {
            throw new RuntimeException("Acceso denegado: No tenés permisos para modificar esta sucursal.");
        }

        sucursalOriginal.setNombre(request.getNombre());
        sucursalOriginal.setCapacidad(request.getCapacidad());
        sucursalOriginal.setAceptaReservas(request.isAceptaReservas());
        if (request.getVibeTags() != null) {
            sucursalOriginal.setVibeTags(new ArrayList<>(request.getVibeTags()));
        }

        DireccionSucursal direccion = sucursalOriginal.getDireccion();
        if (direccion == null) {
            direccion = new DireccionSucursal();
            sucursalOriginal.setDireccion(direccion);
        }
        direccion.setDireccionTexto(request.getDireccionTexto());
        direccion.setLocalidad(request.getLocalidad());
        direccion.setLatitud(request.getLatitud());
        direccion.setLongitud(request.getLongitud());

        String emailNuevoEncargado = request.getEmailEncargado();
        if (emailNuevoEncargado != null && !emailNuevoEncargado.trim().isEmpty()) {
            Encargado encargado = validarYObtenerEncargado(emailNuevoEncargado.trim());
            sucursalOriginal.setEncargado(encargado);
        } else {
            sucursalOriginal.setEncargado(null);
        }

        Sucursal actualizada = repositorioSucursal.modificar(sucursalOriginal);
        return mapearAResponseDTO(actualizada);
    }

    @Override
    @CacheEvict(value = "menus", key = "#sucursalId")
    public void guardarMenuSucursal(UUID sucursalId, MenuEdicionRequestDTO request, String emailDueno) {
        Dueno dueno = validarYObtenerDueno(emailDueno);
        Local local = repositorioLocal.buscarPorDuenio(dueno);
        if (local == null) {
            throw new RuntimeException("Local no encontrado.");
        }

        Sucursal sucursal = repositorioSucursal.buscarPorId(sucursalId);
        if (sucursal == null || sucursal.getLocal() == null || !sucursal.getLocal().getId().equals(local.getId())) {
            throw new RuntimeException("Sucursal no autorizada.");
        }

        for (MenuEdicionRequestDTO.MenuItemEdicionDTO fila : request.getItems()) {
            if (!fila.isActivo() && fila.getPrecio() <= 0) {
                continue;
            }

            ItemMenuSucursal itemMenu = repositorioMenu.buscarPorSucursalYItem(
                    sucursal.getId(), fila.getItemId());

            if (itemMenu == null) {
                itemMenu = new ItemMenuSucursal();
                itemMenu.setSucursal(sucursal);
                itemMenu.setItem(repositorioItem.buscarPorId(fila.getItemId()));
                itemMenu.setPromedio(0.0);
            }

            itemMenu.setPrecio(fila.getPrecio());
            itemMenu.setActivo(fila.isActivo());

            repositorioMenu.guardarOActualizar(itemMenu);
        }
    }

    @Override
    public List<ResultadoBusquedaItemDTO> buscarPorItemOrdenadoPorCalificacion(String query) {
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>();
        }
        List<ItemMenuSucursal> lista = repositorioSucursal.buscarPorItemOrdenadoPorCalificacion(query.trim());
        List<ResultadoBusquedaItemDTO> resultados = new ArrayList<>();

        for (ItemMenuSucursal ims : lista) {
            String direccionTexto = "";
            String localidad = "";
            if (ims.getSucursal() != null && ims.getSucursal().getDireccion() != null) {
                if (ims.getSucursal().getDireccion().getDireccionTexto() != null) {
                    direccionTexto = ims.getSucursal().getDireccion().getDireccionTexto();
                }
                if (ims.getSucursal().getDireccion().getLocalidad() != null) {
                    localidad = ims.getSucursal().getDireccion().getLocalidad();
                }
            }

            String urlImagen = ims.getItem() != null && ims.getItem().getUrlImagen() != null
                    ? ims.getItem().getUrlImagen()
                    : "";

            resultados.add(ResultadoBusquedaItemDTO.builder()
                    .idSucursal(ims.getSucursal() != null ? ims.getSucursal().getId() : null)
                    .nombreSucursal(ims.getSucursal() != null ? ims.getSucursal().getNombre() : "")
                    .direccion(direccionTexto)
                    .localidad(localidad)
                    .imagenUrl(urlImagen)
                    .idItem(ims.getItem() != null ? ims.getItem().getId() : null)
                    .nombreItem(ims.getItem() != null ? ims.getItem().getNombre() : "")
                    .descripcionItem(ims.getItem() != null ? ims.getItem().getDescripcion() : "")
                    .precioItem(ims.getPrecio() != null ? ims.getPrecio() : 0.0)
                    .promedioItem(ims.getPromedio() != null ? ims.getPromedio() : 0.0)
                    .promedioSucursal(0.0)
                    .build());
        }

        return resultados;
    }

    @Override
    @CacheEvict(value = "menus", allEntries = true)
    public MenuItemResponseDTO actualizarEstadoAgotado(UUID itemMenuId, boolean agotado, String emailUsuario) {
        Usuario usuario = repositorioUsuario.buscarPorEmail(emailUsuario);
        if (usuario == null) {
            throw new RuntimeException("Usuario no encontrado.");
        }

        ItemMenuSucursal itemMenu = repositorioMenu.buscarPorId(itemMenuId);
        if (itemMenu == null) {
            throw new RuntimeException("El ítem de menú especificado no existe.");
        }

        Sucursal sucursal = itemMenu.getSucursal();
        if (sucursal == null) {
            throw new RuntimeException("El ítem de menú no pertenece a ninguna sucursal válida.");
        }

        // Validar permisos: debe ser el Encargado asignado a la sucursal o el Dueño del local matriz
        boolean esEncargadoAsignado = sucursal.getEncargado() != null && sucursal.getEncargado().getEmail().equals(emailUsuario);
        boolean esDuenoDelLocal = sucursal.getLocal() != null && sucursal.getLocal().getDueno() != null && sucursal.getLocal().getDueno().getEmail().equals(emailUsuario);

        if (!esEncargadoAsignado && !esDuenoDelLocal) {
            throw new RuntimeException("Acceso denegado: No tenés autorización para modificar la disponibilidad en esta sucursal.");
        }

        itemMenu.setAgotado(agotado);
        repositorioMenu.guardarOActualizar(itemMenu);

        MenuItemResponseDTO response = new MenuItemResponseDTO();
        response.setItemMenuId(itemMenu.getId());
        response.setNombre(itemMenu.getItem() != null ? itemMenu.getItem().getNombre() : "");
        response.setCategoria(itemMenu.getItem() != null && itemMenu.getItem().getTipo() != null ? itemMenu.getItem().getTipo().toString() : "");
        response.setPrecio(itemMenu.getPrecio() != null ? itemMenu.getPrecio() : 0.0);
        response.setActivo(itemMenu.isActivo());
        response.setAgotado(itemMenu.isAgotado());
        response.setUrlImagen(itemMenu.getItem() != null ? itemMenu.getItem().getUrlImagen() : "");
        response.setPromedio(itemMenu.getPromedio() != null ? itemMenu.getPromedio() : 0.0);

        return response;
    }

    private Dueno validarYObtenerDueno(String emailDueno) {
        Usuario usuario = repositorioUsuario.buscarPorEmail(emailDueno);
        if (!(usuario instanceof Dueno dueno)) {
            throw new RuntimeException("Acceso Denegado: Esta acción es exclusiva para Dueños de Locales.");
        }
        return dueno;
    }

    private Encargado validarYObtenerEncargado(String emailEncargado) {
        Usuario usuarioAsignado = repositorioUsuario.buscarPorEmail(emailEncargado);
        if (usuarioAsignado == null) {
            throw new RuntimeException("No se encontró ninguna cuenta registrada con el email: " + emailEncargado);
        }
        if (!(usuarioAsignado instanceof Encargado encargado)) {
            throw new RuntimeException("El correo ingresado no pertenece a una cuenta de Encargado.");
        }
        return encargado;
    }

    private SucursalResponseDTO mapearAResponseDTO(Sucursal s) {
        SucursalResponseDTO dto = new SucursalResponseDTO();
        dto.setId(s.getId());
        dto.setNombre(s.getNombre());
        dto.setCapacidad(s.getCapacidad());
        if (s.getAceptaReservas() != null) {
            dto.setAceptaReservas(s.getAceptaReservas());
        }
        if (s.getVibeTags() != null) {
            dto.setVibeTags(new ArrayList<>(s.getVibeTags()));
        }

        if (s.getDireccion() != null) {
            dto.setDireccionTexto(s.getDireccion().getDireccionTexto());
            dto.setLocalidad(s.getDireccion().getLocalidad());
            dto.setLatitud(s.getDireccion().getLatitud());
            dto.setLongitud(s.getDireccion().getLongitud());
        }

        if (s.getEncargado() != null) {
            dto.setEmailEncargado(s.getEncargado().getEmail());
            dto.setNombreEncargado(s.getEncargado().getNombreCompleto());
        }

        return dto;
    }
}
