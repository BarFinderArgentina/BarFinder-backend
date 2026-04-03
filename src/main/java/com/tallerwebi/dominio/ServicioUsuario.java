package com.tallerwebi.dominio;

import com.tallerwebi.dominio.excepcion.UsuarioExistente;
import com.tallerwebi.presentacion.DatosRegistroViewModel;

public interface ServicioUsuario {
    void registrarCliente(DatosRegistroViewModel datosRegistro) throws UsuarioExistente;
    void registrarDueno(DatosRegistroViewModel datosRegistro) throws UsuarioExistente;
    Usuario buscarPorEmail(String email);
    void registrarEncargado(DatosRegistroViewModel datos) throws UsuarioExistente;
}
