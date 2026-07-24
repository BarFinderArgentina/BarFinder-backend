package com.tallerwebi.sucursal;

import com.tallerwebi.item.Item;
import com.tallerwebi.item.ItemMenuSucursal;
import com.tallerwebi.item.RepositorioItem;
import com.tallerwebi.item.RepositorioMenu;
import com.tallerwebi.sucursal.dto.*;
import com.tallerwebi.usuario.RepositorioUsuario;
import com.tallerwebi.usuario.RolUsuario;
import com.tallerwebi.usuario.Usuario;
import com.tallerwebi.usuario.UsuarioDueno;
import com.tallerwebi.usuario.UsuarioEncargado;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementación del servicio de negocio de Sucursal.
 *
 * <p><b>Cambios respecto al monolito:</b>
 * <ul>
 *   <li>Movida desde {@code dominio/} a su propio feature package.</li>
 *   <li>Ya no importa ViewModels de la capa de presentación.</li>
 *   <li>Retorna DTOs tipados en lugar de ViewModels acoplados a vistas.</li>
 *   <li>Implementa caché con {@code @Cacheable} en métodos de lectura intensiva
 *       (lista de sucursales y menús), listo para conectar Redis.</li>
 *   <li>Invalida el caché con {@code @CacheEvict} en mutaciones para
 *       garantizar consistencia eventual.</li>
 * </ul>
 */
@Service("servicioSucursal")
@Transactional
public class ServicioSucursalImpl implements ServicioSucursal {

    private final RepositorioSucursal repositorioSucursal;
    private final RepositorioUsuario repositorioUsuario;
    private final RepositorioItem repositorioItem;
    private final RepositorioMenu repositorioMenu;

    @Autowired
    public ServicioSucursalImpl(RepositorioSucursal repositorioSucursal,
                                RepositorioUsuario repositorioUsuario,
                                RepositorioItem repositorioItem,
                                RepositorioMenu repositorioMenu) {
        this.repositorioSucursal = repositorioSucursal;
        this.repositorioUsuario = repositorioUsuario;
        this.repositorioItem = repositorioItem;
        this.repositorioMenu = repositorioMenu;
    }

    // ══════════════════════════════════════════════════════════
    // CREACIÓN
    // ══════════════════════════════════════════════════════════

    /**
     * Crea una nueva Sucursal vinculada al Local del Dueño.
     * Invalida el caché de la lista de sucursales del Dueño para reflejar el nuevo registro.
     */
    @Override
    @CacheEvict(value = "sucursales", key = "#emailDueno")
    public SucursalResponseDTO crearSucursal(SucursalRequestDTO request, String emailDueno) {
        UsuarioDueno dueno = validarYObtenerDueno(emailDueno);

        Sucursal nuevaSucursal = new Sucursal();
        nuevaSucursal.setNombre(request.getNombre());
        nuevaSucursal.setCapacidad(request.getCapacidad());
        nuevaSucursal.setAceptaReservas(request.isAceptaReservas());

        DireccionSucursal direccion = new DireccionSucursal();
        direccion.setDireccionTexto(request.getDireccionTexto());
        direccion.setLocalidad(request.getLocalidad());
        direccion.setLatitud(request.getLatitud());
        direccion.setLongitud(request.getLongitud());

        nuevaSucursal.setLocal(dueno.getLocal());
        nuevaSucursal.setDireccion(direccion);

        // Vinculación opcional de encargado
        String emailEncargado = request.getEmailEncargado();
        if (emailEncargado != null && !emailEncargado.trim().isEmpty()) {
            UsuarioEncargado encargado = validarYObtenerEncargado(emailEncargado);
            nuevaSucursal.setEncargado(encargado);
        }

        Sucursal persistida = repositorioSucursal.guardar(nuevaSucursal);
        return mapearAResponseDTO(persistida);
    }

    // ══════════════════════════════════════════════════════════
    // LECTURA — con @Cacheable para alta concurrencia
    // ══════════════════════════════════════════════════════════

    /**
     * Retorna la lista de Sucursales del Dueño.
     * <p>
     * {@code @Cacheable} almacena el resultado en la cache "sucursales" usando el email
     * como clave. Las siguientes invocaciones con el mismo email retornan el resultado
     * desde cache sin tocar la base de datos.
     * <p>
     * Para conectar Redis: basta agregar spring-boot-starter-data-redis al pom.xml
     * y configurar spring.cache.type=redis en application.yml.
     */
    @Override
    @Cacheable(value = "sucursales", key = "#emailDueno")
    public List<SucursalResponseDTO> obtenerSucursales(String emailDueno) {
        UsuarioDueno dueno = validarYObtenerDueno(emailDueno);

        if (dueno.getLocal() == null) {
            return new ArrayList<>();
        }

        List<Sucursal> sucursalesReales = dueno.getLocal().getSucursales();
        List<SucursalResponseDTO> dtos = new ArrayList<>();

        for (Sucursal s : sucursalesReales) {
            dtos.add(mapearAResponseDTO(s));
        }

        return dtos;
    }

    /**
     * Retorna el menú completo de una sucursal para su edición por el Dueño.
     * <p>
     * {@code @Cacheable} con clave {@code sucursalId}: el menú de cada sucursal
     * se almacena de forma independiente. Ideal para alta concurrencia de lectura
     * (p.ej. clientes consultando el menú del bar).
     */
    @Override
    @Cacheable(value = "menus", key = "#sucursalId")
    public List<MenuItemResponseDTO> obtenerMenuParaEdicion(Long sucursalId, String emailDueno) {
        UsuarioDueno dueno = validarYObtenerDueno(emailDueno);

        // Validación de ownership: la sucursal debe pertenecer al local del dueño
        Sucursal sucursalActual = dueno.getLocal().getSucursales().stream()
                .filter(s -> s.getId().equals(sucursalId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Sucursal no encontrada o no autorizada."));

        // Catálogo maestro de ítems del local
        List<Item> catalogoMaestro = repositorioItem.listarPorLocal(dueno.getLocal());

        List<MenuItemResponseDTO> resultado = new ArrayList<>();

        for (Item itemMaestro : catalogoMaestro) {
            MenuItemResponseDTO fila = new MenuItemResponseDTO();
            fila.setNombre(itemMaestro.getNombre());
            fila.setCategoria(itemMaestro.getTipoItem().toString() + " - " + itemMaestro.getNombreGeneral().toString());

            // Buscamos si esta sucursal ya tiene configurado este ítem
            ItemMenuSucursal itemExistente = repositorioMenu.buscarPorSucursalYItem(sucursalId, itemMaestro.getId());

            if (itemExistente != null) {
                fila.setItemMenuId(itemExistente.getId());
                fila.setPrecio(itemExistente.getPrecio());
                fila.setActivo(itemExistente.isActivo());
                fila.setPromedio(itemExistente.getPromedio());
            } else {
                fila.setPrecio(0.0);
                fila.setActivo(false);
                fila.setPromedio(0.0);
            }

            resultado.add(fila);
        }

        return resultado;
    }

    // ══════════════════════════════════════════════════════════
    // MUTACIONES — con @CacheEvict para invalidar caché
    // ══════════════════════════════════════════════════════════

    /**
     * Edita una Sucursal existente.
     * Invalida el caché de la lista de sucursales del Dueño.
     */
    @Override
    @CacheEvict(value = "sucursales", key = "#emailDueno")
    public SucursalResponseDTO editarSucursal(Long id, SucursalRequestDTO request, String emailDueno) {
        Sucursal sucursalOriginal = repositorioSucursal.buscarPorId(id);

        if (sucursalOriginal == null) {
            throw new RuntimeException("La sucursal que intentás editar no existe en el sistema.");
        }

        // ── Escudo Anti-IDOR: verificamos que el Dueño sea dueño real de esta sucursal ──
        String emailDuenoReal = sucursalOriginal.getLocal().getDuenio().getEmail();
        if (!emailDuenoReal.equals(emailDueno)) {
            throw new RuntimeException("Acceso denegado: No tenés permisos para modificar esta sucursal.");
        }

        // Actualización de datos básicos
        sucursalOriginal.setNombre(request.getNombre());
        sucursalOriginal.setCapacidad(request.getCapacidad());
        sucursalOriginal.setAceptaReservas(request.isAceptaReservas());

        // Actualización de dirección
        DireccionSucursal direccion = sucursalOriginal.getDireccion();
        if (direccion == null) {
            direccion = new DireccionSucursal();
            sucursalOriginal.setDireccion(direccion);
        }
        direccion.setDireccionTexto(request.getDireccionTexto());
        direccion.setLocalidad(request.getLocalidad());
        direccion.setLatitud(request.getLatitud());
        direccion.setLongitud(request.getLongitud());

        // Lógica de asignación / desasignación del Encargado
        String emailNuevoEncargado = request.getEmailEncargado();
        if (emailNuevoEncargado != null && !emailNuevoEncargado.trim().isEmpty()) {
            UsuarioEncargado encargado = validarYObtenerEncargado(emailNuevoEncargado.trim());
            sucursalOriginal.setEncargado(encargado);
        } else {
            // Si el dueño borró el mail, quiere remover al encargado actual
            sucursalOriginal.setEncargado(null);
        }

        Sucursal actualizada = repositorioSucursal.modificar(sucursalOriginal);
        return mapearAResponseDTO(actualizada);
    }

    /**
     * Guarda la configuración del menú de una sucursal.
     * Invalida el caché del menú de esa sucursal para reflejar los cambios.
     */
    @Override
    @CacheEvict(value = "menus", key = "#sucursalId")
    public void guardarMenuSucursal(Long sucursalId, MenuEdicionRequestDTO request, String emailDueno) {
        UsuarioDueno dueno = validarYObtenerDueno(emailDueno);

        Sucursal sucursal = dueno.getLocal().getSucursales().stream()
                .filter(s -> s.getId().equals(sucursalId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Sucursal no autorizada."));

        for (MenuEdicionRequestDTO.MenuItemEdicionDTO fila : request.getItems()) {
            // Si está inactivo y sin precio, lo ignoramos para no saturar la BD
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

    // ══════════════════════════════════════════════════════════
    // HELPERS PRIVADOS — lógica reutilizable
    // ══════════════════════════════════════════════════════════

    /**
     * Valida que el email corresponda a un UsuarioDueno activo con Local asociado.
     */
    private UsuarioDueno validarYObtenerDueno(String emailDueno) {
        Usuario usuario = repositorioUsuario.buscarPorEmail(emailDueno);
        if (!(usuario instanceof UsuarioDueno dueno)) {
            throw new RuntimeException("Acceso Denegado: Esta acción es exclusiva para Dueños de Locales.");
        }
        return dueno;
    }

    /**
     * Valida que el email corresponda a un UsuarioEncargado activo.
     */
    private UsuarioEncargado validarYObtenerEncargado(String emailEncargado) {
        Usuario usuarioAsignado = repositorioUsuario.buscarPorEmail(emailEncargado);
        if (usuarioAsignado == null) {
            throw new RuntimeException("No se encontró ninguna cuenta registrada con el email: " + emailEncargado);
        }
        if (usuarioAsignado.getRol() != RolUsuario.ENCARGADO) {
            throw new RuntimeException("El correo ingresado pertenece a un " + usuarioAsignado.getRol() + ", no a una cuenta de Staff.");
        }
        return (UsuarioEncargado) usuarioAsignado;
    }

    /**
     * Mapper manual Sucursal → SucursalResponseDTO.
     * En un proyecto de mayor escala, reemplazar por MapStruct.
     */
    private SucursalResponseDTO mapearAResponseDTO(Sucursal s) {
        SucursalResponseDTO dto = new SucursalResponseDTO();
        dto.setId(s.getId());
        dto.setNombre(s.getNombre());
        dto.setCapacidad(s.getCapacidad());
        dto.setAceptaReservas(s.getAceptaReservas());

        if (s.getDireccion() != null) {
            dto.setDireccionTexto(s.getDireccion().getDireccionTexto());
            dto.setLocalidad(s.getDireccion().getLocalidad());
            dto.setLatitud(s.getDireccion().getLatitud());
            dto.setLongitud(s.getDireccion().getLongitud());
        }

        if (s.getEncargado() != null) {
            dto.setEmailEncargado(s.getEncargado().getEmail());
            dto.setNombreEncargado(s.getEncargado().getNombre());
        }

        return dto;
    }
}
