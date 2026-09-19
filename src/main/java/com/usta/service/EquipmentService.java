package com.usta.service;

import java.util.List;

import com.usta.dto.EquipmentDTO;
import com.usta.model.Equipment;
import com.usta.model.EquipmentRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class EquipmentService {

    @Inject
    EquipmentRepository repository;

    // Lista todos
    public List<Equipment> findAll() {
        return repository.listAllEquipments();
    }

    // Busca por id
    public Equipment findById(Long id) {
        return repository.findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Equipo no encontrado"));
    }

    // Busca por código
    public Equipment findByCode(String code) {
        return repository.findByCode(code)
                .orElseThrow(() -> new NotFoundException("Equipo no encontrado"));
    }

    @Transactional
    // Crea desde DTO (validado con @Valid en el Resource)
    public Equipment create(EquipmentDTO dto) {
        if (repository.findByCode(dto.code()).isPresent()) {
            throw new BadRequestException("El código del equipo ya se encuentra registrado");
        }
        Equipment equipment = new Equipment(dto.code(), dto.name(), dto.stock());
        repository.persist(equipment);
        return equipment;
    }

    @Transactional
    // Actualiza desde DTO
    public Equipment update(Long id, EquipmentDTO dto) {
        Equipment existing = findById(id);
        if (!existing.getCode().equalsIgnoreCase(dto.code())) {
            repository.findByCode(dto.code()).ifPresent(e -> {
                if (!e.getId().equals(id)) {
                    throw new BadRequestException("El código del equipo ya pertenece a otro equipo");
                }
            });
        }
        existing.setCode(dto.code());
        existing.setName(dto.name());
        existing.setStock(dto.stock());
        repository.persist(existing);
        return existing;
    }

    @Transactional
    // Elimina por id
    public void delete(Long id) {
        Equipment equipment = findById(id);
        if (!repository.deleteById(id)) {
            throw new NotFoundException("Equipo no encontrado");
        }
    }
}
