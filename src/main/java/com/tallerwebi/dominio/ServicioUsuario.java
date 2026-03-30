package com.tallerwebi.dominio;

import com.tallerwebi.dominio.excepcion.UsuarioExistente;
import com.tallerwebi.presentacion.DatosRegistroViewModel;

public interface ServicioUsuario {
    void registrarCliente(DatosRegistroViewModel datosRegistro) throws UsuarioExistente;
}
