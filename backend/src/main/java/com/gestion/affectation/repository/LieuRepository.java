package com.gestion.affectation.repository;

import com.gestion.affectation.entity.Lieu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LieuRepository extends JpaRepository<Lieu, String> {

    List<Lieu> findByDesignationContainingIgnoreCase(String designation);

    List<Lieu> findByProvinceContainingIgnoreCase(String province);

    // Recupere le dernier lieu trie par codelieu descendant (pour auto-increment)
    Optional<Lieu> findTopByOrderByCodelieuDesc();
}
