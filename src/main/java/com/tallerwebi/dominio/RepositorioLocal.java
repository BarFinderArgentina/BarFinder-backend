package com.tallerwebi.dominio;

import java.util.List;

public interface RepositorioLocal {
    Local guardar(Local local);

    Local buscarPorId(Long id);

    Local buscarPorNombre(String nombre);

    Local buscarPorDuenio(UsuarioDueno duenio);

    Local modificar(Local local);

    List<Local> obtenerTodos();
}
