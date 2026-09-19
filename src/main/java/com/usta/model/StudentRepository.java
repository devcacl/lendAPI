package com.usta.model;

import java.util.List;
import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class StudentRepository implements PanacheRepository<Student> {

    public List<Student> listAllStudents() {
        return listAll();
    }

    public Optional<Student> findByIdOptional(Long id) {
        return find("id", id).firstResultOptional();
    }

    public Optional<Student> findByEmail(String email) {
        return find("email", email).firstResultOptional();
    }

    public Student save(Student student) {
        persist(student);
        return student;
    }

    public boolean delete(Long id) {
        return deleteById(id);
    }
}
