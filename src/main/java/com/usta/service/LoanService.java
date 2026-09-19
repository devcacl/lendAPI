package com.usta.service;

import java.time.LocalDate;
import java.util.List;

import com.usta.dto.LoanDTO;
import com.usta.model.Equipment;
import com.usta.model.EquipmentRepository;
import com.usta.model.Loan;
import com.usta.model.LoanRepository;
import com.usta.model.Student;
import com.usta.model.StudentRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class LoanService {

    @Inject
    LoanRepository repository;

    @Inject
    EquipmentRepository equipmentRepository;

    @Inject
    StudentRepository studentRepository;

    // Lista todos
    public List<Loan> findAll() {
        return repository.listAllLoans();
    }

    // Busca por id
    public Loan findById(Long id) {
        return repository.findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Préstamo no encontrado"));
    }

    @Transactional
    // Presta un equipo a un estudiante (descuenta stock)
    public Loan create(LoanDTO dto) {
        Student student = studentRepository.findByIdOptional(dto.studentId())
                .orElseThrow(() -> new NotFoundException("Estudiante no encontrado"));

        Equipment equipment = equipmentRepository.findByIdOptional(dto.equipmentId())
                .orElseThrow(() -> new NotFoundException("Equipo no encontrado"));

        if (equipment.getStock() == null || equipment.getStock() < dto.quantity()) {
            throw new BadRequestException("Sin stock suficiente disponible para el equipo: " + equipment.getName());
        }

        equipment.setStock(equipment.getStock() - dto.quantity());
        equipmentRepository.persist(equipment);

        Loan loan = new Loan(LocalDate.now(), dto.quantity(), equipment, student);
        repository.persist(loan);
        return loan;
    }

    @Transactional
    // Devuelve el equipo prestado (suma stock)
    public Loan returnLoan(Long id) {
        Loan loan = findById(id);
        if (loan.getReturnDate() != null) {
            throw new BadRequestException("El préstamo ya fue devuelto anteriormente");
        }

        loan.setReturnDate(LocalDate.now());
        loan.getEquipment().setStock(loan.getEquipment().getStock() + loan.getQuantity());

        equipmentRepository.persist(loan.getEquipment());
        repository.persist(loan);
        return loan;
    }

    @Transactional
    // Elimina por id
    public void delete(Long id) {
        Loan loan = findById(id);
        if (loan.getReturnDate() == null) {
            loan.getEquipment().setStock(loan.getEquipment().getStock() + loan.getQuantity());
            equipmentRepository.persist(loan.getEquipment());
        }
        if (!repository.deleteById(id)) {
            throw new NotFoundException("Préstamo no encontrado");
        }
    }
}
