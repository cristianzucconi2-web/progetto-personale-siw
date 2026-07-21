package it.uniroma3.siw.controller;

import it.uniroma3.siw.model.Categoria;
import it.uniroma3.siw.service.CategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api") // Deve corrispondere alla fetch in React
public class CategoriaRestController {

    @Autowired
    private CategoriaService categoriaService;

    @GetMapping("/categorie") // Questo è l'endpoint che causava l'errore 404
    public List<Categoria> getAllCategorie() {
        return categoriaService.findAll();
    }
}