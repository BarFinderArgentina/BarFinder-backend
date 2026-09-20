package com.tallerwebi.sucursal;

import com.tallerwebi.sucursal.dto.MenuEdicionRequestDTO;
import com.tallerwebi.sucursal.dto.MenuItemResponseDTO;
import com.tallerwebi.sucursal.dto.ResultadoBusquedaItemDTO;
import com.tallerwebi.sucursal.dto.SucursalRequestDTO;
import com.tallerwebi.sucursal.dto.SucursalResponseDTO;

import java.util.List;
import java.util.UUID;

/**
 * Contrato del servicio de dominio de Sucursal.
 * <p>
 * ANTES: esta interfaz importaba {@code SucursalViewModel} de la capa de presentación —
 *        una violación de la Regla de Dependencia (la capa de dominio no debe depender
 *        de la capa de presentación).
 * <p>
 * AHORA: depende únicamente de DTOs propios del feature ({@code dto/}),
 *        manteniendo la cohesión y preparando el terreno para microservicios.
 */
public interface ServicioSucursal {

    /**
     * Crea una nueva Sucursal vinculada al Local del Dueño autenticado.
     *
     * @param request    DTO con los datos del formulario de creación
     * @param emailDueno email extraído del JWT del Dueño autenticado
     */
    SucursalResponseDTO crearSucursal(SucursalRequestDTO request, String emailDueno);

    /**
     * Retorna todas las Sucursales del Dueño autenticado.
     * Método de lectura intensiva → candidato a {@code @Cacheable}.
     *
     * @param emailDueno email extraído del JWT
     */
    List<SucursalResponseDTO> obtenerSucursales(String emailDueno);

    /**
     * Edita una Sucursal existente, con validación de ownership (anti-IDOR).
     *
     * @param id         ID de la sucursal a editar
     * @param request    DTO con los nuevos datos
     * @param emailDueno email extraído del JWT
     */
    SucursalResponseDTO editarSucursal(UUID id, SucursalRequestDTO request, String emailDueno);

    /**
     * Obtiene el menú completo de una sucursal para edición.
     * Lectura intensiva → candidato a {@code @Cacheable}.
     *
     * @param sucursalId ID de la sucursal
     * @param emailDueno email extraído del JWT
     */
    List<MenuItemResponseDTO> obtenerMenuParaEdicion(UUID sucursalId, String emailDueno);

    /**
     * Guarda la configuración del menú (precios + activaciones) de una sucursal.
     *
     * @param sucursalId ID de la sucursal
     * @param request    DTO con las filas del menú
     * @param emailDueno email extraído del JWT
     */
    void guardarMenuSucursal(UUID sucursalId, MenuEdicionRequestDTO request, String emailDueno);

    /**
     * Busca sucursales por coincidencia de trago o comida, ordenadas descendentemente por calificación del ítem.
     *
     * @param query término de búsqueda (ej. "IPA", "Hamburguesa")
     */
    List<ResultadoBusquedaItemDTO> buscarPorItemOrdenadoPorCalificacion(String query);

    /**
     * Permite al Encargado (o Dueño) pausar/despausar la venta de un ítem de menú (marcarlo como agotado).
     *
     * @param itemMenuId   ID de la relación ItemMenuSucursal
     * @param agotado      nuevo estado de agotado
     * @param emailUsuario email del usuario autenticado (Encargado o Dueño)
     */
    MenuItemResponseDTO actualizarEstadoAgotado(UUID itemMenuId, boolean agotado, String emailUsuario);
}
