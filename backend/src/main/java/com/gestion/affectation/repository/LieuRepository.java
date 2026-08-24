package com.gestion.affectation.repository;

import com.gestion.affectation.entity.Lieu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LieuRepository extends JpaRepository<Lieu, String> {

    List<Lieu> findByDesignationContainingIgnoreCase(String designation);

    List<Lieu> findByProvinceContainingIgnoreCase(String province);
}
