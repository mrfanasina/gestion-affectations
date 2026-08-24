package com.gestion.affectation.repository;

import com.gestion.affectation.entity.Employe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeRepository extends JpaRepository<Employe, String> {

    // Recherche par nom (contient, insensible a la casse)
    List<Employe> findByNomContainingIgnoreCase(String nom);

    // Recherche par code (contient, insensible a la casse) - en plus de findById exact
    List<Employe> findByCodeempContainingIgnoreCase(String codeemp);

    // Recherche combinee nom OU prenom
    List<Employe> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(String nom, String prenom);
}
