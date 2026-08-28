package com.gestion.affectation.service;

import com.gestion.affectation.dto.AffecterDTO;
import com.gestion.affectation.entity.Affecter;
import com.gestion.affectation.entity.AffecterId;
import com.gestion.affectation.entity.Employe;
import com.gestion.affectation.entity.Lieu;
import com.gestion.affectation.exception.ResourceNotFoundException;
import com.gestion.affectation.repository.AffecterRepository;
import com.gestion.affectation.repository.EmployeRepository;
import com.gestion.affectation.repository.LieuRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AffecterService {

    private final AffecterRepository affecterRepository;
    private final EmployeRepository employeRepository;
    private final LieuRepository lieuRepository;

    public AffecterService(AffecterRepository affecterRepository,
                            EmployeRepository employeRepository,
                            LieuRepository lieuRepository) {
        this.affecterRepository = affecterRepository;
        this.employeRepository = employeRepository;
        this.lieuRepository = lieuRepository;
    }

    @Transactional(readOnly = true)
    public List<AffecterDTO> findAll() {
        return affecterRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AffecterDTO findById(String codeemp, String codelieu, java.time.LocalDate date) {
        Affecter a = affecterRepository.findById(new AffecterId(codeemp, codelieu, date))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Affectation introuvable pour employe=" + codeemp + ", lieu=" + codelieu + ", date=" + date));
        return toDTO(a);
    }

    @Transactional(readOnly = true)
    public List<AffecterDTO> findByEmploye(String codeemp) {
        return affecterRepository.findByEmploye_Codeemp(codeemp).stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AffecterDTO> findByLieu(String codelieu) {
        return affecterRepository.findByLieu_Codelieu(codelieu).stream().map(this::toDTO).collect(Collectors.toList());
    }

    public AffecterDTO create(AffecterDTO dto) {
        Employe employe = employeRepository.findById(dto.getCodeemp())
                .orElseThrow(() -> new ResourceNotFoundException("Employe introuvable : " + dto.getCodeemp()));
        Lieu lieu = lieuRepository.findById(dto.getCodelieu())
                .orElseThrow(() -> new ResourceNotFoundException("Lieu introuvable : " + dto.getCodelieu()));

        AffecterId id = new AffecterId(dto.getCodeemp(), dto.getCodelieu(), dto.getDate());
        if (affecterRepository.existsById(id)) {
            throw new IllegalArgumentException("Cette affectation existe deja");
        }

        Affecter affecter = new Affecter(employe, lieu, dto.getDate());
        return toDTO(affecterRepository.save(affecter));
    }

    public AffecterDTO update(String codeemp, String codelieu, java.time.LocalDate date, AffecterDTO dto) {
        AffecterId oldId = new AffecterId(codeemp, codelieu, date);
        if (!affecterRepository.existsById(oldId)) {
            throw new ResourceNotFoundException(
                    "Affectation introuvable pour employe=" + codeemp + ", lieu=" + codelieu + ", date=" + date);
        }
        affecterRepository.deleteById(oldId);
        return create(dto);
    }

    public void delete(String codeemp, String codelieu, java.time.LocalDate date) {
        AffecterId id = new AffecterId(codeemp, codelieu, date);
        if (!affecterRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Affectation introuvable pour employe=" + codeemp + ", lieu=" + codelieu + ", date=" + date);
        }
        affecterRepository.deleteById(id);
    }

    private AffecterDTO toDTO(Affecter a) {
        String nomComplet = a.getEmploye() != null ? (a.getEmploye().getNom() + " " + a.getEmploye().getPrenom()) : null;
        String designation = a.getLieu() != null ? a.getLieu().getDesignation() : null;
        return new AffecterDTO(a.getId().getCodeemp(), a.getId().getCodelieu(), a.getId().getDateAffectation(),
                nomComplet, designation);
    }
}
