package com.tallerwebi.usuario;

import com.tallerwebi.usuario.dto.ActualizarPerfilRequestDTO;
import java.time.format.DateTimeParseException;

import com.tallerwebi.auth.ServicioAutenticacion;
import com.tallerwebi.auth.dto.LoginRequestDTO;
import com.tallerwebi.auth.dto.LoginResponseDTO;
import com.tallerwebi.auth.dto.RegistroUsuarioRequestDTO;
import com.tallerwebi.shared.exception.MailYaExistenteException;
import com.tallerwebi.shared.exception.UsernameYaExistenteException;
import com.tallerwebi.usuario.dto.UsuarioResponseDTO;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthenticationResultType;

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

        String cognitoId = servicioAutenticacion.signUp(datos.getUsername(), datos.getEmail(), datos.getNombre(), datos.getPassword(), "ROLE_CLIENTE");

        LocalDate fechaNac = null;
        if (datos.getFechaNacimiento() != null && !datos.getFechaNacimiento().isBlank()) {
            try {
                fechaNac = LocalDate.parse(datos.getFechaNacimiento());
            } catch (Exception ignored) {}
        }

        Cliente nuevoCliente = Cliente.builder()
                .email(datos.getEmail())
                .nombreCompleto(datos.getNombre())
                .telefono(datos.getTelefono())
                .username(datos.getUsername())
                .fechaNacimiento(fechaNac)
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

        String cognitoId = servicioAutenticacion.signUp(datos.getUsername(), datos.getEmail(), datos.getNombre(), datos.getPassword(), "ROLE_BAR");

        Dueno nuevoDueno = Dueno.builder()
                .email(datos.getEmail())
                .cognitoId(cognitoId)
                .nombreCompleto(datos.getNombre())
                .telefono(datos.getTelefono())
                .cuit(datos.getCuit())
                .razonSocial(datos.getRazonSocial())
                .condicionFiscal(datos.getCondicionFiscal())
                .cbu(datos.getCbu())
                .dniFrenteUrl(datos.getDniFrenteUrl())
                .dniDorsoUrl(datos.getDniDorsoUrl())
                .estatutoUrl(datos.getEstatutoUrl())
                .fechaRegistro(LocalDate.now())
                .activo(true)
                .build();

        repositorioUsuario.guardar(nuevoDueno);
        return mapearAResponseDTO(nuevoDueno);
    }

    @Override
    public UsuarioResponseDTO registrarEncargado(RegistroUsuarioRequestDTO datos) {
        validarEmailYUsernameUnicos(datos.getEmail(), datos.getUsername());

        String cognitoId = servicioAutenticacion.signUp(datos.getUsername(), datos.getEmail(), datos.getNombre(), datos.getPassword(), "ROLE_ENCARGADO");

        Encargado nuevoEncargado = Encargado.builder()
                .email(datos.getEmail())
                .cognitoId(cognitoId)
                .nombreCompleto(datos.getNombre())
                .telefono(datos.getTelefono())
                .cuil(datos.getCuil())
                .telefonoContacto(datos.getTelefono())
                .fechaRegistro(LocalDate.now())
                .activo(true)
                .build();

        repositorioUsuario.guardar(nuevoEncargado);
        return mapearAResponseDTO(nuevoEncargado);
    }

    @Override
    public LoginResponseDTO login(LoginRequestDTO datos) {
        AuthenticationResultType authResult = servicioAutenticacion.initiateAuth(datos.getEmail(), datos.getPassword());

        Usuario usuario = repositorioUsuario.buscarPorEmail(datos.getEmail());
        if (usuario == null) {
            usuario = repositorioUsuario.buscarPorUsername(datos.getEmail());
        }
        if (usuario == null) {
            throw new RuntimeException("Usuario no encontrado.");
        }

        UsuarioResponseDTO usuarioDTO = mapearAResponseDTO(usuario);

        return new LoginResponseDTO(
                authResult.accessToken(),
                authResult.idToken(),
                authResult.refreshToken(),
                authResult.expiresIn(),
                authResult.tokenType(),
                usuarioDTO
        );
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

    @Override
    public UsuarioResponseDTO actualizarPerfil(String email, ActualizarPerfilRequestDTO datos) {
        Usuario usuario = repositorioUsuario.buscarPorEmail(email);
        if (usuario == null) {
            throw new RuntimeException("Usuario no encontrado.");
        }

        // Regla 1: El mail NO se modifica (se respeta el correo autenticado)

        // Regla 2: Validar que el username no exista ya en la base de datos
        if (datos.getUsername() != null && !datos.getUsername().isBlank()) {
            String newUsername = datos.getUsername().trim();
            Usuario usuarioExistente = repositorioUsuario.buscarPorUsername(newUsername);
            if (usuarioExistente != null && !usuarioExistente.getId().equals(usuario.getId())) {
                throw new UsernameYaExistenteException();
            }
            if (usuario instanceof Cliente cliente) {
                cliente.setUsername(newUsername);
            }
        }

        // Regla 3: Validar que la fecha de nacimiento no sea una fecha futura
        if (datos.getFechaNacimiento() != null && !datos.getFechaNacimiento().isBlank()) {
            try {
                LocalDate fechaNac = LocalDate.parse(datos.getFechaNacimiento().trim());
                if (fechaNac.isAfter(LocalDate.now())) {
                    throw new RuntimeException("La fecha de nacimiento no puede ser una fecha futura.");
                }
                if (usuario instanceof Cliente cliente) {
                    cliente.setFechaNacimiento(fechaNac);
                }
            } catch (DateTimeParseException e) {
                throw new RuntimeException("Formato de fecha de nacimiento inválido.");
            }
        }

        // Actualizar datos de usuario
        if (datos.getNombre() != null && !datos.getNombre().isBlank()) {
            usuario.setNombreCompleto(datos.getNombre().trim());
        }
        if (datos.getTelefono() != null) {
            usuario.setTelefono(datos.getTelefono().trim());
        }
        String nuevaFoto = datos.getFotoPerfilUrl() != null ? datos.getFotoPerfilUrl() : datos.getUrlFotoPerfil();
        if (nuevaFoto != null) {
            usuario.setFotoPerfilUrl(nuevaFoto.trim());
        }

        repositorioUsuario.guardar(usuario);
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
        dto.setTelefono(usuario.getTelefono());
        dto.setRol(usuario.getRol());
        dto.setFotoPerfilUrl(usuario.getFotoPerfilUrl());
        dto.setUrlFotoPerfil(usuario.getFotoPerfilUrl());
        if (usuario instanceof Cliente cliente) {
            dto.setUsername(cliente.getUsername());
            if (cliente.getFechaNacimiento() != null) {
                dto.setFechaNacimiento(cliente.getFechaNacimiento().toString());
            }
        } else if (usuario instanceof Dueno dueno) {
            dto.setCuit(dueno.getCuit());
            dto.setRazonSocial(dueno.getRazonSocial());
            dto.setCondicionFiscal(dueno.getCondicionFiscal());
            dto.setCbu(dueno.getCbu());
        } else if (usuario instanceof Encargado encargado) {
            dto.setCuil(encargado.getCuil());
        }
        return dto;
    }
}

