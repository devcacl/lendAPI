package com.usta.service;

import java.util.List;

import com.usta.dto.StudentDTO;
import com.usta.model.Student;
import com.usta.model.StudentRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class StudentService {

    @Inject
    StudentRepository repository;

    // Lista todos
    public List<Student> findAll() {
        return repository.listAllStudents();
    }

    // Busca por id
    public Student findById(Long id) {
        return repository.findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Estudiante no encontrado"));
    }

    @Transactional
    // Crea desde DTO (validado con @Valid en el Resource)
    public Student create(StudentDTO dto) {
        if (repository.findByEmail(dto.email()).isPresent()) {
            throw new BadRequestException("El correo del estudiante ya se encuentra registrado");
        }
        Student student = new Student(dto.name(), dto.email(), dto.program());
        repository.persist(student);
        return student;
    }

    @Transactional
    // Actualiza desde DTO
    public Student update(Long id, StudentDTO dto) {
        Student existing = findById(id);
        if (!existing.getEmail().equalsIgnoreCase(dto.email())) {
            repository.findByEmail(dto.email()).ifPresent(s -> {
                if (!s.getId().equals(id)) {
                    throw new BadRequestException("El correo ya pertenece a otro estudiante");
                }
            });
        }
        existing.setName(dto.name());
        existing.setEmail(dto.email());
        existing.setProgram(dto.program());
        repository.persist(existing);
        return existing;
    }

    @Transactional
    // Elimina por id
    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new NotFoundException("Estudiante no encontrado");
        }
    }
}
