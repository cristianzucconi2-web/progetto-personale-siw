package it.uniroma3.siw.controller;

import it.uniroma3.siw.model.Corso;
import it.uniroma3.siw.service.CorsoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") 
public class CorsoRestController {

    @Autowired
    private CorsoService corsoService;

    // Metodo unico per la ricerca per categoria
    @GetMapping("/corsi/categoria")
    public List<Corso> searchByCategory(@RequestParam String nomeCategoria) {
        return corsoService.cercaPerCategoria(nomeCategoria);
    }

    // Ricerca per titolo o categoria tramite keyword
    @GetMapping("/corsi/ricerca")
    public List<Corso> searchByKeyword(@RequestParam String q) {
        return corsoService.cercaPerKeyword(q);
    }
}