package com.tallerwebi.dominio;

import java.util.List;

public interface RepositorioItem {
    Item guardar(Item item);
    List<Item> listarPorLocal(Local local);
    Item buscarPorId(Long itemId);
    Item modificar(Item item);

}
