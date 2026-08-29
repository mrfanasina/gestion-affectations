package com.gestion.affectation.controller;

import com.gestion.affectation.entity.Employe;
import com.gestion.affectation.service.EmployeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller REST pour la gestion des employes.
 * Endpoints : /api/employes
 * Supporte la recherche par code ou nom via le parametre de requete q.
 */
@RestController
@RequestMapping("/api/employes")
@CrossOrigin(origins = "*")
public class EmployeController {

    private final EmployeService employeService;

    public EmployeController(EmployeService employeService) {
        this.employeService = employeService;
    }

    @GetMapping("/next-code")
    public Map<String, String> nextCode() {
        return Map.of("code", employeService.nextCode());
    }

    // GET /api/employes            -> liste complete
    // GET /api/employes?q=terme    -> recherche par code OU nom/prenom
    @GetMapping
    public List<Employe> getAll(@RequestParam(required = false) String q) {
        if (q != null && !q.isBlank()) {
            return employeService.search(q);
        }
        return employeService.findAll();
    }

    @GetMapping("/{codeemp}")
    public Employe getByCode(@PathVariable String codeemp) {
        return employeService.findByCode(codeemp);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Employe create(@Valid @RequestBody Employe employe) {
        return employeService.create(employe);
    }

    @PutMapping("/{codeemp}")
    public Employe update(@PathVariable String codeemp, @Valid @RequestBody Employe employe) {
        return employeService.update(codeemp, employe);
    }

    @DeleteMapping("/{codeemp}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String codeemp) {
        employeService.delete(codeemp);
    }
}
