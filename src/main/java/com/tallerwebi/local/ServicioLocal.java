package com.tallerwebi.local;

import com.tallerwebi.local.dto.LocalRequestDTO;
import com.tallerwebi.local.dto.LocalResponseDTO;

public interface ServicioLocal {
    LocalResponseDTO vincularLocalADueno(LocalRequestDTO request, String emailDueno);
    LocalResponseDTO obtenerLocalPorDueno(String emailDueno);
}
