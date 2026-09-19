package com.usta.model;

import java.util.List;
import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EquipmentRepository implements PanacheRepository<Equipment> {

    public List<Equipment> listAllEquipments() {
        return listAll();
    }

    public Optional<Equipment> findByIdOptional(Long id) {
        return find("id", id).firstResultOptional();
    }

    public Optional<Equipment> findByCode(String code) {
        return find("code", code).firstResultOptional();
    }

    public Equipment save(Equipment equipment) {
        persist(equipment);
        return equipment;
    }

    public boolean delete(Long id) {
        return deleteById(id);
    }
}
