package com.gestion.affectation.service;

import com.gestion.affectation.entity.Employe;
import com.gestion.affectation.exception.ResourceNotFoundException;
import com.gestion.affectation.repository.EmployeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EmployeService {

    private final EmployeRepository employeRepository;

    public EmployeService(EmployeRepository employeRepository) {
        this.employeRepository = employeRepository;
    }

    @Transactional(readOnly = true)
    public List<Employe> findAll() {
        return employeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Employe findByCode(String codeemp) {
        return employeRepository.findById(codeemp)
                .orElseThrow(() -> new ResourceNotFoundException("Employe introuvable avec le code : " + codeemp));
    }

    @Transactional(readOnly = true)
    public String nextCode() {
        return employeRepository.findTopByOrderByCodeempDesc()
                .map(Employe::getCodeemp)
                .map(this::incrementCode)
                .orElse("E001");
    }

    private String incrementCode(String lastCode) {
        try {
            int num = Integer.parseInt(lastCode.substring(1));
            return "E" + String.format("%03d", num + 1);
        } catch (Exception e) {
            return "E001";
        }
    }

    public Employe create(Employe employe) {
        if (employe.getCodeemp() == null || employe.getCodeemp().isBlank()) {
            employe.setCodeemp(nextCode());
        } else if (employeRepository.existsById(employe.getCodeemp())) {
            throw new IllegalArgumentException("Un employe avec le code " + employe.getCodeemp() + " existe deja");
        }
        return employeRepository.save(employe);
    }

    public Employe update(String codeemp, Employe employe) {
        Employe existant = findByCode(codeemp);
        existant.setNom(employe.getNom());
        existant.setPrenom(employe.getPrenom());
        existant.setPoste(employe.getPoste());
        return employeRepository.save(existant);
    }

    public void delete(String codeemp) {
        Employe existant = findByCode(codeemp);
        employeRepository.delete(existant);
    }

    /**
     * Recherche des employes par code (partiel) ou par nom/prenom (partiel), insensible a la casse.
     */
    @Transactional(readOnly = true)
    public List<Employe> search(String terme) {
        if (terme == null || terme.isBlank()) {
            return findAll();
        }
        List<Employe> parCode = employeRepository.findByCodeempContainingIgnoreCase(terme);
        if (!parCode.isEmpty()) {
            return parCode;
        }
        return employeRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(terme, terme);
    }
}
