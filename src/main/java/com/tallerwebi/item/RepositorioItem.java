package com.tallerwebi.item;

import com.tallerwebi.local.Local;
import java.util.List;

/**
 * Contrato del repositorio de ítems del catálogo maestro.
 */
public interface RepositorioItem {
    Item guardar(Item item);
    List<Item> listarPorLocal(Local local);
    Item buscarPorId(Long itemId);
    Item modificar(Item item);
}
