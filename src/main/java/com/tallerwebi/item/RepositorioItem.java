package com.tallerwebi.item;

import com.tallerwebi.local.Local;
import java.util.List;
import java.util.UUID;

/**
 * Contrato del repositorio de ítems del catálogo maestro.
 */
public interface RepositorioItem {
    Item guardar(Item item);
    List<Item> listarPorLocal(Local local);
    Item buscarPorId(UUID itemId);
    Item modificar(Item item);
}
