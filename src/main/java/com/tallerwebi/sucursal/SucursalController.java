package com.tallerwebi.sucursal;

import com.tallerwebi.sucursal.dto.*;
import com.tallerwebi.usuario.RepositorioUsuario;
import com.tallerwebi.usuario.RolUsuario;
import com.tallerwebi.usuario.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controlador REST del dominio Sucursal.
 *
 * <p><b>Cambios respecto al monolito MVC:</b>
 * <ul>
 *   <li>{@code @Controller} → {@code @RestController}: todos los métodos serializan JSON
 *       automáticamente sin necesidad de {@code @ResponseBody}.</li>
 *   <li>Retornos de {@code ModelAndView} / {@code redirect:/...} → {@code ResponseEntity<T>}
 *       con códigos HTTP semánticos (200, 201, 204, 400, 403).</li>
 *   <li>Extracción de identidad: {@code OAuth2User.getAttribute("email")} (stateful)
 *       → {@code @AuthenticationPrincipal Jwt} (stateless JWT).</li>
 *   <li>Rutas versionadas bajo {@code /api/v1/sucursales} siguiendo convenciones REST.</li>
 *   <li>Todos los ViewModels reemplazados por DTOs tipados del feature package.</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1/sucursales")
public class SucursalController {

    private final ServicioSucursal servicioSucursal;
    private final RepositorioUsuario repositorioUsuario;

    @Autowired
    public SucursalController(ServicioSucursal servicioSucursal,
                               RepositorioUsuario repositorioUsuario) {
        this.servicioSucursal = servicioSucursal;
        this.repositorioUsuario = repositorioUsuario;
    }

    // ══════════════════════════════════════════════════════════
    // GET /api/v1/sucursales
    // Lista todas las sucursales del Dueño autenticado.
    // ══════════════════════════════════════════════════════════

    /**
     * ANTES: GET /mis-sucursales → ModelAndView("mis-sucursales", modelo)
     * AHORA: GET /api/v1/sucursales → 200 OK + List<SucursalResponseDTO> en JSON
     */
    @GetMapping
    public ResponseEntity<List<SucursalResponseDTO>> listarMisSucursales(
            @AuthenticationPrincipal Jwt jwt) {

        String emailDueno = extraerEmail(jwt);
        List<SucursalResponseDTO> sucursales = servicioSucursal.obtenerSucursales(emailDueno);
        return ResponseEntity.ok(sucursales);
    }

    // ══════════════════════════════════════════════════════════
    // POST /api/v1/sucursales
    // Crea una nueva Sucursal para el Dueño autenticado.
    // ══════════════════════════════════════════════════════════

    /**
     * ANTES: POST /guardar-sucursal (form) → ModelAndView("redirect:/home") o error
     * AHORA: POST /api/v1/sucursales (JSON) → 201 Created + SucursalResponseDTO
     */
    @PostMapping
    public ResponseEntity<?> crearSucursal(
            @RequestBody SucursalRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {

        try {
            String emailDueno = extraerEmail(jwt);
            SucursalResponseDTO creada = servicioSucursal.crearSucursal(request, emailDueno);
            // 201 Created: el recurso fue creado exitosamente
            return ResponseEntity.status(HttpStatus.CREATED).body(creada);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    // ══════════════════════════════════════════════════════════
    // PUT /api/v1/sucursales/{id}
    // Edita una Sucursal existente (con validación anti-IDOR).
    // ══════════════════════════════════════════════════════════

    /**
     * ANTES: POST /sucursal/editar (form) → ModelAndView("redirect:/mis-sucursales")
     * AHORA: PUT /api/v1/sucursales/{id} (JSON) → 200 OK + SucursalResponseDTO
     *
     * Nota: el cambio a PUT es semánticamente correcto para actualizaciones completas.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> editarSucursal(
            @PathVariable UUID id,
            @RequestBody SucursalRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {

        try {
            String emailDueno = extraerEmail(jwt);
            SucursalResponseDTO actualizada = servicioSucursal.editarSucursal(id, request, emailDueno);
            return ResponseEntity.ok(actualizada);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    // ══════════════════════════════════════════════════════════
    // GET /api/v1/sucursales/{id}/menu
    // Obtiene el menú de una sucursal para edición.
    // ══════════════════════════════════════════════════════════

    /**
     * ANTES: GET /api/sucursal/{id}/menu → List<Map<String, Object>> (ad-hoc)
     * AHORA: GET /api/v1/sucursales/{id}/menu → 200 OK + List<MenuItemResponseDTO>
     *
     * La respuesta ahora es un contrato tipado en lugar de un Map genérico.
     */
    @GetMapping("/{id}/menu")
    public ResponseEntity<List<MenuItemResponseDTO>> obtenerMenu(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {

        String emailDueno = extraerEmail(jwt);
        List<MenuItemResponseDTO> menu = servicioSucursal.obtenerMenuParaEdicion(id, emailDueno);
        return ResponseEntity.ok(menu);
    }

    // ══════════════════════════════════════════════════════════
    // PUT /api/v1/sucursales/{id}/menu
    // Guarda la configuración del menú de una sucursal.
    // ══════════════════════════════════════════════════════════

    /**
     * ANTES: no existía un endpoint REST puro para esto (era parte del form)
     * AHORA: PUT /api/v1/sucursales/{id}/menu → 204 No Content (sin body en éxito)
     */
    @PutMapping("/{id}/menu")
    public ResponseEntity<?> guardarMenu(
            @PathVariable UUID id,
            @RequestBody MenuEdicionRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {

        try {
            String emailDueno = extraerEmail(jwt);
            servicioSucursal.guardarMenuSucursal(id, request, emailDueno);
            // 204 No Content: la operación fue exitosa pero no hay cuerpo que retornar
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    // ══════════════════════════════════════════════════════════
    // GET /api/v1/sucursales/validar-encargado?email=
    // Validación en vivo del email de un Encargado (para autocomplete del form).
    // ══════════════════════════════════════════════════════════

    /**
     * ANTES: GET /api/validar-encargado → Map<String, Object> (ad-hoc)
     * AHORA: GET /api/v1/sucursales/validar-encargado → ValidacionEncargadoResponseDTO
     *
     * No requiere autenticación de tipo Dueño, cualquier usuario autenticado puede consultar.
     */
    @GetMapping("/validar-encargado")
    public ResponseEntity<ValidacionEncargadoResponseDTO> validarEncargado(
            @RequestParam("email") String email) {

        Usuario usuario = repositorioUsuario.buscarPorEmail(email);

        if (usuario != null && usuario.getRol() == RolUsuario.ENCARGADO) {
            return ResponseEntity.ok(
                    new ValidacionEncargadoResponseDTO(true, "El correo es válido y corresponde a una cuenta de Staff."));
        } else if (usuario != null) {
            return ResponseEntity.ok(
                    new ValidacionEncargadoResponseDTO(false, "No se puede asignar a este correo. Por favor, ingrese otro."));
        } else {
            return ResponseEntity.ok(
                    new ValidacionEncargadoResponseDTO(false, "No existe ninguna cuenta registrada con este correo."));
        }
    }

    /**
     * GET /api/v1/sucursales/buscar-por-item?query={termino}
     * Búsqueda pública de sucursales por trago o comida, ordenadas por calificación promedio del ítem desc.
     */
    @GetMapping("/buscar-por-item")
    public ResponseEntity<List<ResultadoBusquedaItemDTO>> buscarPorItem(
            @RequestParam(value = "query", required = false, defaultValue = "") String query) {
        List<ResultadoBusquedaItemDTO> resultados = servicioSucursal.buscarPorItemOrdenadoPorCalificacion(query);
        return ResponseEntity.ok(resultados);
    }

    // ══════════════════════════════════════════════════════════
    // PATCH /api/v1/sucursales/menu/items/{itemMenuId}/agotado
    // Permite al Encargado o Dueño pausar o reactivar la venta de un ítem.
    // ══════════════════════════════════════════════════════════

    @PatchMapping("/menu/items/{itemMenuId}/agotado")
    public ResponseEntity<?> actualizarAgotado(
            @PathVariable UUID itemMenuId,
            @RequestBody ActualizarAgotadoRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            String emailUsuario = extraerEmail(jwt);
            MenuItemResponseDTO actualizado = servicioSucursal.actualizarEstadoAgotado(itemMenuId, request.isAgotado(), emailUsuario);
            return ResponseEntity.ok(actualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    // ══════════════════════════════════════════════════════════
    // HELPERS PRIVADOS
    // ══════════════════════════════════════════════════════════

    /**
     * Extrae el email del JWT emitido por AWS Cognito.
     *
     * ANTES (stateful OAuth2):
     *   OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
     *   String email = oAuth2User.getAttribute("email");
     *
     * AHORA (stateless JWT):
     *   Jwt jwt = (Jwt) authentication.getPrincipal();
     *   String email = jwt.getClaimAsString("email");
     *
     * El claim "email" es estándar en los tokens de Cognito cuando el scope "email" está configurado.
     */
    private String extraerEmail(Jwt jwt) {
        return jwt.getClaimAsString("email");
    }

    // ── Inner DTO para errores ─────────────────────────────────

    /**
     * DTO genérico para envolver mensajes de error en respuestas 4xx.
     * Evita exponer stack traces crudos al cliente.
     */
    private record ErrorResponseDTO(String mensaje) {}
}
