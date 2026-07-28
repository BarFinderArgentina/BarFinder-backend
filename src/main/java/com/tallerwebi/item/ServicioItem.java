package com.tallerwebi.item;

import com.tallerwebi.item.dto.ItemRequestDTO;
import com.tallerwebi.item.dto.ItemResponseDTO;

import java.util.List;
import java.util.UUID;

public interface ServicioItem {
    ItemResponseDTO crearItem(ItemRequestDTO request, String emailDueno);
    List<ItemResponseDTO> listarItemsPorLocal(String emailDueno);
    ItemResponseDTO modificarItem(UUID id, ItemRequestDTO request, String emailDueno);
}
