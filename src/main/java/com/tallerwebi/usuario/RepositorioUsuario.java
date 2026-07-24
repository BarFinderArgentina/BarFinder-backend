package com.tallerwebi.usuario;

/**
 * Repositorio del dominio Usuario.
 * Depende únicamente de entidades del mismo paquete.
 */
public interface RepositorioUsuario {

    Usuario guardar(Usuario usuario);

    Usuario buscarPorEmail(String email);

    Usuario buscarPorUsername(String username);
}
