package com.tallerwebi.usuario;

import com.tallerwebi.auth.ServicioAutenticacion;
import com.tallerwebi.auth.dto.RegistroUsuarioRequestDTO;
import com.tallerwebi.shared.exception.MailYaExistenteException;
import com.tallerwebi.shared.exception.UsernameYaExistenteException;
import com.tallerwebi.usuario.dto.UsuarioResponseDTO;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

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

        Cliente nuevoCliente = Cliente.builder()
                .email(datos.getEmail())
                .nombreCompleto(datos.getNombre())
                .username(datos.getUsername())
                .fechaRegistro(LocalDate.now())
                .activo(true)
                .cognitoId(cognitoId)
                .build();

        repositorioUsuario.guardar(nuevoCliente);
        return mapearAResponseDTO(nuevoCliente);
    }

    @Override
    public UsuarioResponseDTO registrarDueno(RegistroUsuarioRequestDTO datos) {
        validarEmailYUsernameUnicos(datos.getEmail(), datos.getUsername());

        String cognitoId = servicioAutenticacion.registrarUsuario(datos.getEmail(), datos.getPassword(), "ROLE_BAR");

        Dueno nuevoDueno = Dueno.builder()
                .email(datos.getEmail())
                .cognitoId(cognitoId)
                .nombreCompleto(datos.getNombre())
                .fechaRegistro(LocalDate.now())
                .activo(true)
                .build();

        repositorioUsuario.guardar(nuevoDueno);
        return mapearAResponseDTO(nuevoDueno);
    }

    @Override
    public UsuarioResponseDTO registrarEncargado(RegistroUsuarioRequestDTO datos) {
        validarEmailYUsernameUnicos(datos.getEmail(), datos.getUsername());

        String cognitoId = servicioAutenticacion.registrarUsuario(datos.getEmail(), datos.getPassword(), "ROLE_ENCARGADO");

        Encargado nuevoEncargado = Encargado.builder()
                .email(datos.getEmail())
                .cognitoId(cognitoId)
                .nombreCompleto(datos.getNombre())
                .fechaRegistro(LocalDate.now())
                .activo(true)
                .build();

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
        if (username != null && repositorioUsuario.buscarPorUsername(username) != null) {
            throw new UsernameYaExistenteException();
        }
    }

    private UsuarioResponseDTO mapearAResponseDTO(Usuario usuario) {
        UsuarioResponseDTO dto = new UsuarioResponseDTO();
        dto.setId(usuario.getId());
        dto.setNombre(usuario.getNombreCompleto());
        dto.setEmail(usuario.getEmail());
        if (usuario instanceof Cliente cliente) {
            dto.setUsername(cliente.getUsername());
        }
        return dto;
    }
}

