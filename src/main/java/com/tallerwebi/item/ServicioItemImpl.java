package com.tallerwebi.item;

import com.tallerwebi.item.dto.ItemRequestDTO;
import com.tallerwebi.item.dto.ItemResponseDTO;
import com.tallerwebi.local.Local;
import com.tallerwebi.local.RepositorioLocal;
import com.tallerwebi.usuario.Dueno;
import com.tallerwebi.usuario.RepositorioUsuario;
import com.tallerwebi.usuario.Usuario;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service("servicioItem")
@Transactional
public class ServicioItemImpl implements ServicioItem {

    private final RepositorioItem repositorioItem;
    private final RepositorioUsuario repositorioUsuario;
    private final RepositorioLocal repositorioLocal;

    @Autowired
    public ServicioItemImpl(RepositorioItem repositorioItem, RepositorioUsuario repositorioUsuario, RepositorioLocal repositorioLocal) {
        this.repositorioItem = repositorioItem;
        this.repositorioUsuario = repositorioUsuario;
        this.repositorioLocal = repositorioLocal;
    }

    @Override
    @CacheEvict(value = "catalogos", key = "#emailDueno")
    public ItemResponseDTO crearItem(ItemRequestDTO request, String emailDueno) {
        Usuario usuario = repositorioUsuario.buscarPorEmail(emailDueno);
        if (!(usuario instanceof Dueno dueno)) {
            throw new RuntimeException("No se encontró un perfil de Dueño asociado a tu cuenta.");
        }
        Local local = repositorioLocal.buscarPorDuenio(dueno);
        if (local == null) {
            throw new RuntimeException("No se encontró un local matriz asociado a tu cuenta para crear el ítem.");
        }

        Item item = new Item();
        item.setNombre(request.getNombre());
        item.setDescripcion(request.getDescripcion());
        item.setUrlImagen(request.getUrlImagen());
        item.setLocal(local);

        Item persistido = repositorioItem.guardar(item);
        return mapearAResponseDTO(persistido);
    }

    @Override
    @Cacheable(value = "catalogos", key = "#emailDueno")
    public List<ItemResponseDTO> listarItemsPorLocal(String emailDueno) {
        Usuario usuario = repositorioUsuario.buscarPorEmail(emailDueno);
        if (!(usuario instanceof Dueno dueno)) {
            throw new RuntimeException("No se encontró un perfil de Dueño asociado a tu cuenta.");
        }
        Local local = repositorioLocal.buscarPorDuenio(dueno);
        if (local == null) {
            throw new RuntimeException("No se encontró un local matriz asociado a tu cuenta para listar los ítems.");
        }

        List<Item> items = repositorioItem.listarPorLocal(local);
        return items.stream().map(this::mapearAResponseDTO).toList();
    }

    @Override
    @CacheEvict(value = "catalogos", key = "#emailDueno")
    public ItemResponseDTO modificarItem(UUID id, ItemRequestDTO request, String emailDueno) {
        Item itemOriginal = repositorioItem.buscarPorId(id);
        if (itemOriginal == null) {
            throw new RuntimeException("El producto que intentás editar no existe.");
        }

        if (!itemOriginal.getLocal().getDueno().getEmail().equals(emailDueno)) {
            throw new RuntimeException("No tenés permisos para editar este producto.");
        }

        itemOriginal.setNombre(request.getNombre());
        itemOriginal.setDescripcion(request.getDescripcion());
        itemOriginal.setUrlImagen(request.getUrlImagen());

        Item modificado = repositorioItem.modificar(itemOriginal);
        return mapearAResponseDTO(modificado);
    }

    private ItemResponseDTO mapearAResponseDTO(Item item) {
        ItemResponseDTO dto = new ItemResponseDTO();
        dto.setId(item.getId());
        dto.setNombre(item.getNombre());
        dto.setDescripcion(item.getDescripcion());
        dto.setUrlImagen(item.getUrlImagen());
        return dto;
    }
}

