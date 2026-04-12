package com.tallerwebi.dominio;

public interface RepositorioUsuario {

    Usuario guardar(Usuario usuario);

    Usuario buscarPorEmail(String email);

    Usuario buscarPorUsername(String username);
}