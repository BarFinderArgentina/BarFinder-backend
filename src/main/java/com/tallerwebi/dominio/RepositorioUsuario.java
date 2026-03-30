package com.tallerwebi.dominio;

public interface RepositorioUsuario {

    void guardar(Usuario usuario);

    Usuario buscarPorEmail(String email);

}