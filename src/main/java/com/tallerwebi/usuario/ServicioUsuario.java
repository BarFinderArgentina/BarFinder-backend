package com.tallerwebi.usuario;

import com.tallerwebi.auth.dto.LoginRequestDTO;
import com.tallerwebi.auth.dto.LoginResponseDTO;
import com.tallerwebi.auth.dto.RegistroUsuarioRequestDTO;
import com.tallerwebi.usuario.dto.ActualizarPerfilRequestDTO;
import com.tallerwebi.usuario.dto.UsuarioResponseDTO;

public interface ServicioUsuario {
    UsuarioResponseDTO registrarCliente(RegistroUsuarioRequestDTO datos);
    UsuarioResponseDTO registrarDueno(RegistroUsuarioRequestDTO datos);
    UsuarioResponseDTO registrarEncargado(RegistroUsuarioRequestDTO datos);
    LoginResponseDTO login(LoginRequestDTO datos);
    Usuario buscarPorEmail(String email);
    UsuarioResponseDTO obtenerPerfilPorEmail(String email);
    UsuarioResponseDTO actualizarPerfil(String email, ActualizarPerfilRequestDTO datos);
}

