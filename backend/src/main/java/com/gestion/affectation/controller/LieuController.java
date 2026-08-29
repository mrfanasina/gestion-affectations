package com.gestion.affectation.controller;

import com.gestion.affectation.entity.Lieu;
import com.gestion.affectation.service.LieuService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller REST pour la gestion des lieux.
 * Endpoints : /api/lieux
 */
@RestController
@RequestMapping("/api/lieux")
@CrossOrigin(origins = "*")
public class LieuController {

    private final LieuService lieuService;

    public LieuController(LieuService lieuService) {
        this.lieuService = lieuService;
    }

    @GetMapping("/next-code")
    public Map<String, String> nextCode() {
        return Map.of("code", lieuService.nextCode());
    }

    @GetMapping
    public List<Lieu> getAll() {
        return lieuService.findAll();
    }

    @GetMapping("/{codelieu}")
    public Lieu getByCode(@PathVariable String codelieu) {
        return lieuService.findByCode(codelieu);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Lieu create(@Valid @RequestBody Lieu lieu) {
        return lieuService.create(lieu);
    }

    @PutMapping("/{codelieu}")
    public Lieu update(@PathVariable String codelieu, @Valid @RequestBody Lieu lieu) {
        return lieuService.update(codelieu, lieu);
    }

    @DeleteMapping("/{codelieu}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String codelieu) {
        lieuService.delete(codelieu);
    }
}
