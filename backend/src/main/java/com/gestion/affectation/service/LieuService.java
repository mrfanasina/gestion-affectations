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

    @Transactional(readOnly = true)
    public String nextCode() {
        return lieuRepository.findTopByOrderByCodelieuDesc()
                .map(Lieu::getCodelieu)
                .map(this::incrementCode)
                .orElse("L001");
    }

    private String incrementCode(String lastCode) {
        try {
            int num = Integer.parseInt(lastCode.substring(1));
            return "L" + String.format("%03d", num + 1);
        } catch (Exception e) {
            return "L001";
        }
    }

    public Lieu create(Lieu lieu) {
        if (lieu.getCodelieu() == null || lieu.getCodelieu().isBlank()) {
            lieu.setCodelieu(nextCode());
        } else if (lieuRepository.existsById(lieu.getCodelieu())) {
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
