package com.tallerwebi.dominio;

import com.tallerwebi.dominio.excepcion.UsuarioNoCreado;
import com.tallerwebi.presentacion.DatosRegistroViewModel;

public interface ServicioUsuario {
    void registrarCliente(DatosRegistroViewModel datosRegistro) throws UsuarioNoCreado;
    void registrarDueno(DatosRegistroViewModel datosRegistro) throws UsuarioNoCreado;
    Usuario buscarPorEmail(String email);
    void registrarEncargado(DatosRegistroViewModel datos) throws UsuarioNoCreado;
}
