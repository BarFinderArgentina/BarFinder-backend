package com.tallerwebi.brand;

import com.tallerwebi.user.Owner;

import java.util.List;
import java.util.UUID;

public interface BrandRepository {
    Brand save(Brand brand);
    Brand findById(UUID id);
    Brand findByName(String name);
    Brand findByOwner(Owner owner);
    Brand update(Brand brand);
    List<Brand> findAll();
}
