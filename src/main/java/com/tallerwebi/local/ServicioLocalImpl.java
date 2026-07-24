package com.tallerwebi.local;

import com.tallerwebi.local.dto.LocalRequestDTO;
import com.tallerwebi.local.dto.LocalResponseDTO;
import com.tallerwebi.usuario.RepositorioUsuario;
import com.tallerwebi.usuario.Usuario;
import com.tallerwebi.usuario.UsuarioDueno;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service("servicioLocal")
@Transactional
public class ServicioLocalImpl implements ServicioLocal {

    private final RepositorioLocal repositorioLocal;
    private final RepositorioUsuario repositorioUsuario;

    @Autowired
    public ServicioLocalImpl(RepositorioLocal repositorioLocal, RepositorioUsuario repositorioUsuario) {
        this.repositorioLocal = repositorioLocal;
        this.repositorioUsuario = repositorioUsuario;
    }

    @Override
    @CacheEvict(value = "locales", key = "#emailDueno")
    public LocalResponseDTO vincularLocalADueno(LocalRequestDTO request, String emailDueno) {
        Usuario usuario = repositorioUsuario.buscarPorEmail(emailDueno);

        if (!(usuario instanceof UsuarioDueno dueno)) {
            throw new RuntimeException("Acceso Denegado: Esta acción es exclusiva para perfiles de Dueños de Locales.");
        }

        Local nuevoLocal = new Local();
        nuevoLocal.setNombre(request.getNombre());
        nuevoLocal.setDuenio(dueno);
        nuevoLocal.setActivo(true);

        repositorioLocal.guardar(nuevoLocal);
        dueno.setLocal(nuevoLocal);

        return mapearAResponseDTO(nuevoLocal);
    }

    @Override
    @Cacheable(value = "locales", key = "#emailDueno")
    public LocalResponseDTO obtenerLocalPorDueno(String emailDueno) {
        Usuario usuario = repositorioUsuario.buscarPorEmail(emailDueno);

        if (!(usuario instanceof UsuarioDueno dueno)) {
            throw new RuntimeException("Acceso Denegado: Esta acción es exclusiva para perfiles de Dueños de Locales.");
        }

        Local local = repositorioLocal.buscarPorDuenio(dueno);
        if (local == null) {
            return null;
        }

        return mapearAResponseDTO(local);
    }

    private LocalResponseDTO mapearAResponseDTO(Local local) {
        LocalResponseDTO dto = new LocalResponseDTO();
        dto.setId(local.getId());
        dto.setNombre(local.getNombre());
        if (local.getDuenio() != null) {
            dto.setDuenoEmail(local.getDuenio().getEmail());
        }
        return dto;
    }
}
