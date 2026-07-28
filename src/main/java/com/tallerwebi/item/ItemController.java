package com.tallerwebi.item;

import com.tallerwebi.item.dto.ItemRequestDTO;
import com.tallerwebi.item.dto.ItemResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controlador REST para la gestión del catálogo maestro de Ítems del Local.
 * Reemplaza el antiguo ControladorItem MVC.
 */
@RestController
@RequestMapping("/api/v1/items")
public class ItemController {

    private final ServicioItem servicioItem;

    @Autowired
    public ItemController(ServicioItem servicioItem) {
        this.servicioItem = servicioItem;
    }

    /**
     * Lista todos los ítems del catálogo del Local del Dueño autenticado.
     */
    @GetMapping
    public ResponseEntity<List<ItemResponseDTO>> listarMisItems(@AuthenticationPrincipal Jwt jwt) {
        String emailDueno = jwt.getClaimAsString("email");
        List<ItemResponseDTO> items = servicioItem.listarItemsPorLocal(emailDueno);
        return ResponseEntity.ok(items);
    }

    /**
     * Crea un nuevo ítem en el catálogo del Local.
     */
    @PostMapping
    public ResponseEntity<?> crearItem(@RequestBody ItemRequestDTO request, @AuthenticationPrincipal Jwt jwt) {
        try {
            String emailDueno = jwt.getClaimAsString("email");
            ItemResponseDTO creado = servicioItem.crearItem(request, emailDueno);
            return ResponseEntity.status(HttpStatus.CREATED).body(creado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    /**
     * Modifica un ítem existente en el catálogo del Local.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> modificarItem(
            @PathVariable UUID id,
            @RequestBody ItemRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            String emailDueno = jwt.getClaimAsString("email");
            ItemResponseDTO modificado = servicioItem.modificarItem(id, request, emailDueno);
            return ResponseEntity.ok(modificado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        }
    }

    private record ErrorResponseDTO(String mensaje) {}
}
