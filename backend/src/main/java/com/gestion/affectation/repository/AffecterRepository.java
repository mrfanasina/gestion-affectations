package com.gestion.affectation.repository;

import com.gestion.affectation.entity.Affecter;
import com.gestion.affectation.entity.AffecterId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AffecterRepository extends JpaRepository<Affecter, AffecterId> {

    List<Affecter> findByEmploye_Codeemp(String codeemp);

    List<Affecter> findByLieu_Codelieu(String codelieu);
}
