package com.tallerwebi.usuario;

import com.tallerwebi.auth.ServicioAutenticacion;
import com.tallerwebi.auth.dto.RegistroUsuarioRequestDTO;
import com.tallerwebi.shared.exception.MailYaExistenteException;
import com.tallerwebi.shared.exception.UsernameYaExistenteException;
import com.tallerwebi.usuario.dto.UsuarioResponseDTO;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("servicioUsuario")
@Transactional
public class ServicioUsuarioImpl implements ServicioUsuario {

    private final RepositorioUsuario repositorioUsuario;
    private final ServicioAutenticacion servicioAutenticacion;

    @Autowired
    public ServicioUsuarioImpl(RepositorioUsuario repositorioUsuario, ServicioAutenticacion servicioAutenticacion) {
        this.repositorioUsuario = repositorioUsuario;
        this.servicioAutenticacion = servicioAutenticacion;
    }

    @Override
    public UsuarioResponseDTO registrarCliente(RegistroUsuarioRequestDTO datos) {
        validarEmailYUsernameUnicos(datos.getEmail(), datos.getUsername());

        String cognitoId = servicioAutenticacion.registrarUsuario(datos.getEmail(), datos.getPassword(), "ROLE_CLIENTE");

        Usuario nuevoCliente = new Usuario();
        nuevoCliente.setEmail(datos.getEmail());
        nuevoCliente.setNombre(datos.getNombre());
        nuevoCliente.setUsername(datos.getUsername());
        nuevoCliente.setRol(RolUsuario.CLIENTE);
        nuevoCliente.setActivo(true);
        nuevoCliente.setCognitoId(cognitoId);

        repositorioUsuario.guardar(nuevoCliente);
        return mapearAResponseDTO(nuevoCliente);
    }

    @Override
    public UsuarioResponseDTO registrarDueno(RegistroUsuarioRequestDTO datos) {
        validarEmailYUsernameUnicos(datos.getEmail(), datos.getUsername());

        String cognitoId = servicioAutenticacion.registrarUsuario(datos.getEmail(), datos.getPassword(), "ROLE_BAR");

        UsuarioDueno nuevoDueno = new UsuarioDueno();
        nuevoDueno.setEmail(datos.getEmail());
        nuevoDueno.setCognitoId(cognitoId);
        nuevoDueno.setNombre(datos.getNombre());
        nuevoDueno.setUsername(datos.getUsername());
        nuevoDueno.setRol(RolUsuario.DUENO);
        nuevoDueno.setActivo(true);

        repositorioUsuario.guardar(nuevoDueno);
        return mapearAResponseDTO(nuevoDueno);
    }

    @Override
    public UsuarioResponseDTO registrarEncargado(RegistroUsuarioRequestDTO datos) {
        validarEmailYUsernameUnicos(datos.getEmail(), datos.getUsername());

        String cognitoId = servicioAutenticacion.registrarUsuario(datos.getEmail(), datos.getPassword(), "ROLE_ENCARGADO");

        UsuarioEncargado nuevoEncargado = new UsuarioEncargado();
        nuevoEncargado.setEmail(datos.getEmail());
        nuevoEncargado.setCognitoId(cognitoId);
        nuevoEncargado.setNombre(datos.getNombre());
        nuevoEncargado.setUsername(datos.getUsername());
        nuevoEncargado.setRol(RolUsuario.ENCARGADO);
        nuevoEncargado.setActivo(true);

        repositorioUsuario.guardar(nuevoEncargado);
        return mapearAResponseDTO(nuevoEncargado);
    }

    @Override
    public Usuario buscarPorEmail(String email) {
        return repositorioUsuario.buscarPorEmail(email);
    }

    @Override
    public UsuarioResponseDTO obtenerPerfilPorEmail(String email) {
        Usuario usuario = repositorioUsuario.buscarPorEmail(email);
        if (usuario == null) {
            throw new RuntimeException("Usuario no encontrado.");
        }
        return mapearAResponseDTO(usuario);
    }

    private void validarEmailYUsernameUnicos(String email, String username) {
        if (repositorioUsuario.buscarPorEmail(email) != null) {
            throw new MailYaExistenteException();
        }
        if (repositorioUsuario.buscarPorUsername(username) != null) {
            throw new UsernameYaExistenteException();
        }
    }

    private UsuarioResponseDTO mapearAResponseDTO(Usuario usuario) {
        UsuarioResponseDTO dto = new UsuarioResponseDTO();
        dto.setId(usuario.getId());
        dto.setNombre(usuario.getNombre());
        dto.setUsername(usuario.getUsername());
        dto.setEmail(usuario.getEmail());
        dto.setRol(usuario.getRol());

        if (usuario instanceof UsuarioDueno dueno && dueno.getLocal() != null) {
            dto.setLocalId(dueno.getLocal().getId());
        }
        return dto;
    }
}
