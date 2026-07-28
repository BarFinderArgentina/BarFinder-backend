package com.tallerwebi.local;

import com.tallerwebi.usuario.Dueno;
import java.util.List;
import java.util.UUID;

public interface RepositorioLocal {
    Local guardar(Local local);
    Local buscarPorId(UUID id);
    Local buscarPorNombre(String nombre);
    Local buscarPorDuenio(Dueno duenio);
    Local modificar(Local local);
    List<Local> obtenerTodos();
}

