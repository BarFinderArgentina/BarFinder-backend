package com.tallerwebi.dominio;

import com.tallerwebi.presentacion.ItemViewModel;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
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
    public void crearItem(ItemViewModel itemViewModel, String emailDueno) {
        UsuarioDueno dueno =(UsuarioDueno) repositorioUsuario.buscarPorEmail(emailDueno);
        if (dueno == null || dueno.getLocal() == null) {
            throw new RuntimeException("No se encontró un local matriz asociado a tu cuenta para crear el ítem.");
        }
        Local local = dueno.getLocal();
        Item item = new Item();
        item.setNombre(itemViewModel.getNombre());
        item.setDescripcion(itemViewModel.getDescripcion());
        item.setNombreGeneral(itemViewModel.getNombreGeneral());
        item.setClasificacionItem(itemViewModel.getClasificacionItem());
        item.setTipoItem(itemViewModel.getTipoItem());
        item.setLocal(local);
        repositorioItem.guardar(item);
    }

    @Override
    public List<ItemViewModel> listarItemsPorLocal(String emailDueno) {
        UsuarioDueno usuario = (UsuarioDueno) repositorioUsuario.buscarPorEmail(emailDueno);
        if (usuario == null || usuario.getLocal() == null) {
            throw new RuntimeException("No se encontró un local matriz asociado a tu cuenta para listar los ítems.");
        }
        Local local = usuario.getLocal();
        List<Item> items = repositorioItem.listarPorLocal(local);
        return items.stream().map(item -> {
            ItemViewModel itemViewModel = new ItemViewModel();
            itemViewModel.setNombre(item.getNombre());
            itemViewModel.setDescripcion(item.getDescripcion());
            itemViewModel.setNombreGeneral(item.getNombreGeneral());
            itemViewModel.setClasificacionItem(item.getClasificacionItem());
            itemViewModel.setTipoItem(item.getTipoItem());
            return itemViewModel;
        }).toList();
    }
}
