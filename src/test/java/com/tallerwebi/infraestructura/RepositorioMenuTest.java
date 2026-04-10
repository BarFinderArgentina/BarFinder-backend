package com.tallerwebi.infraestructura;
import com.tallerwebi.dominio.*;
import org.hibernate.PropertyValueException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import jakarta.persistence.EntityManager;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest // Configura el EntityManager y la BD en memoria automáticamente
@Import({RepositorioMenuImpl.class, RepositorioSucursalImpl.class})
public class RepositorioMenuTest {

    @Autowired
    private RepositorioMenu repositorioMenu;

    @Autowired
    private RepositorioSucursal repositorioSucursal;

    @Autowired
    private EntityManager entityManager;

   @Test
    public void testQueAlAlmacenarUnItemMenuSucursalSeAlmaceneCorrectamente(){

    }
}
