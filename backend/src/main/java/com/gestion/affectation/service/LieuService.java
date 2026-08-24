package com.gestion.affectation.service;

import com.gestion.affectation.entity.Lieu;
import com.gestion.affectation.exception.ResourceNotFoundException;
import com.gestion.affectation.repository.LieuRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LieuService {

    private final LieuRepository lieuRepository;

    public LieuService(LieuRepository lieuRepository) {
        this.lieuRepository = lieuRepository;
    }

    @Transactional(readOnly = true)
    public List<Lieu> findAll() {
        return lieuRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Lieu findByCode(String codelieu) {
        return lieuRepository.findById(codelieu)
                .orElseThrow(() -> new ResourceNotFoundException("Lieu introuvable avec le code : " + codelieu));
    }

    public Lieu create(Lieu lieu) {
        if (lieuRepository.existsById(lieu.getCodelieu())) {
            throw new IllegalArgumentException("Un lieu avec le code " + lieu.getCodelieu() + " existe deja");
        }
        return lieuRepository.save(lieu);
    }

    public Lieu update(String codelieu, Lieu lieu) {
        Lieu existant = findByCode(codelieu);
        existant.setDesignation(lieu.getDesignation());
        existant.setProvince(lieu.getProvince());
        return lieuRepository.save(existant);
    }

    public void delete(String codelieu) {
        Lieu existant = findByCode(codelieu);
        lieuRepository.delete(existant);
    }
}
