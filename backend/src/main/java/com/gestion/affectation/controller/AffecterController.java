package com.gestion.affectation.controller;

import com.gestion.affectation.dto.AffecterDTO;
import com.gestion.affectation.service.AffecterService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller REST pour la gestion des affectations.
 * Endpoints : /api/affectations
 * La cle primaire est composite : (codeemp, codelieu, date_affectation).
 */
@RestController
@RequestMapping("/api/affectations")
@CrossOrigin(origins = "*")
public class AffecterController {

    private final AffecterService affecterService;

    public AffecterController(AffecterService affecterService) {
        this.affecterService = affecterService;
    }

    // GET /api/affectations
    // GET /api/affectations?codeemp=E001
    // GET /api/affectations?codelieu=L001
    @GetMapping
    public List<AffecterDTO> getAll(@RequestParam(required = false) String codeemp,
                                     @RequestParam(required = false) String codelieu) {
        if (codeemp != null && !codeemp.isBlank()) {
            return affecterService.findByEmploye(codeemp);
        }
        if (codelieu != null && !codelieu.isBlank()) {
            return affecterService.findByLieu(codelieu);
        }
        return affecterService.findAll();
    }

    @GetMapping("/{codeemp}/{codelieu}/{date}")
    public AffecterDTO getById(@PathVariable String codeemp,
                                @PathVariable String codelieu,
                                @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return affecterService.findById(codeemp, codelieu, date);
    }

    @PutMapping("/{codeemp}/{codelieu}/{date}")
    public AffecterDTO update(@PathVariable String codeemp,
                               @PathVariable String codelieu,
                               @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                               @Valid @RequestBody AffecterDTO dto) {
        return affecterService.update(codeemp, codelieu, date, dto);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AffecterDTO create(@Valid @RequestBody AffecterDTO dto) {
        return affecterService.create(dto);
    }

    @DeleteMapping("/{codeemp}/{codelieu}/{date}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String codeemp,
                        @PathVariable String codelieu,
                        @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        affecterService.delete(codeemp, codelieu, date);
    }
}
