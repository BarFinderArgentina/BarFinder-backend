package com.tallerwebi.item;

import com.tallerwebi.item.dto.ItemRequestDTO;
import com.tallerwebi.item.dto.ItemResponseDTO;
import com.tallerwebi.local.Local;
import com.tallerwebi.usuario.RepositorioUsuario;
import com.tallerwebi.usuario.UsuarioDueno;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("servicioItem")
@Transactional
public class ServicioItemImpl implements ServicioItem {

    private final RepositorioItem repositorioItem;
    private final RepositorioUsuario repositorioUsuario;

    @Autowired
    public ServicioItemImpl(RepositorioItem repositorioItem, RepositorioUsuario repositorioUsuario) {
        this.repositorioItem = repositorioItem;
        this.repositorioUsuario = repositorioUsuario;
    }

    @Override
    @CacheEvict(value = "catalogos", key = "#emailDueno")
    public ItemResponseDTO crearItem(ItemRequestDTO request, String emailDueno) {
        UsuarioDueno dueno = (UsuarioDueno) repositorioUsuario.buscarPorEmail(emailDueno);
        if (dueno == null || dueno.getLocal() == null) {
            throw new RuntimeException("No se encontró un local matriz asociado a tu cuenta para crear el ítem.");
        }
        Local local = dueno.getLocal();
        Item item = new Item();
        item.setNombre(request.getNombre());
        item.setDescripcion(request.getDescripcion());
        item.setNombreGeneral(request.getNombreGeneral());
        item.setClasificacionItem(request.getClasificacionItem());
        item.setTipoItem(request.getTipoItem());
        item.setLocal(local);

        Item persistido = repositorioItem.guardar(item);
        return mapearAResponseDTO(persistido);
    }

    @Override
    @Cacheable(value = "catalogos", key = "#emailDueno")
    public List<ItemResponseDTO> listarItemsPorLocal(String emailDueno) {
        UsuarioDueno usuario = (UsuarioDueno) repositorioUsuario.buscarPorEmail(emailDueno);
        if (usuario == null || usuario.getLocal() == null) {
            throw new RuntimeException("No se encontró un local matriz asociado a tu cuenta para listar los ítems.");
        }
        Local local = usuario.getLocal();
        List<Item> items = repositorioItem.listarPorLocal(local);
        return items.stream().map(this::mapearAResponseDTO).toList();
    }

    @Override
    @CacheEvict(value = "catalogos", key = "#emailDueno")
    public ItemResponseDTO modificarItem(Long id, ItemRequestDTO request, String emailDueno) {
        Item itemOriginal = repositorioItem.buscarPorId(id);
        if (itemOriginal == null) {
            throw new RuntimeException("El producto que intentás editar no existe.");
        }

        if (!itemOriginal.getLocal().getDuenio().getEmail().equals(emailDueno)) {
            throw new RuntimeException("No tenés permisos para editar este producto.");
        }

        itemOriginal.setNombre(request.getNombre());
        itemOriginal.setDescripcion(request.getDescripcion());
        itemOriginal.setNombreGeneral(request.getNombreGeneral());
        itemOriginal.setClasificacionItem(request.getClasificacionItem());
        itemOriginal.setTipoItem(request.getTipoItem());

        Item modificado = repositorioItem.modificar(itemOriginal);
        return mapearAResponseDTO(modificado);
    }

    private ItemResponseDTO mapearAResponseDTO(Item item) {
        ItemResponseDTO dto = new ItemResponseDTO();
        dto.setId(item.getId());
        dto.setNombre(item.getNombre());
        dto.setDescripcion(item.getDescripcion());
        dto.setNombreGeneral(item.getNombreGeneral());
        dto.setClasificacionItem(item.getClasificacionItem());
        dto.setTipoItem(item.getTipoItem());
        return dto;
    }
}
