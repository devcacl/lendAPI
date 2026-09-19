package com.usta.model;

import java.util.List;
import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class LoanRepository implements PanacheRepository<Loan> {

    public List<Loan> listAllLoans() {
        return listAll();
    }

    public Optional<Loan> findByIdOptional(Long id) {
        return find("id", id).firstResultOptional();
    }

    public Loan save(Loan loan) {
        persist(loan);
        return loan;
    }

    public boolean delete(Long id) {
        return deleteById(id);
    }
}
