package com.tallerwebi.dominio;
import com.tallerwebi.presentacion.ItemViewModel;

import java.util.List;

public interface ServicioItem {

    void crearItem(ItemViewModel itemViewModel, String emailDueno);
    List<ItemViewModel> listarItemsPorLocal(String emailDueno);

    void modificarItem(ItemViewModel itemEditado, String emailDueno);
}
