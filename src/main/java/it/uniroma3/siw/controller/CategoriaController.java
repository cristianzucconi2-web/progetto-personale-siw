package it.uniroma3.siw.controller;



import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller; // <--- AGGIUNTO
import org.springframework.web.bind.annotation.*; // <--- Import generico più comodo
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import it.uniroma3.siw.model.Categoria;
import it.uniroma3.siw.service.CategoriaService;
import it.uniroma3.siw.service.CorsoService;
import jakarta.validation.Valid;

@Controller 
public class CategoriaController {

	@Autowired 
	private CategoriaService categoriaService;
	
	
	@GetMapping("/categorie")
	public String getCategorie(Model model) {
		model.addAttribute("categorie", this.categoriaService.findAll());
		List<Categoria> lista = categoriaService.findAll();
		long count = lista.size();
		model.addAttribute("count", count);
		
		
		return "categorie.html";
	}
	
	@GetMapping("/categoria/{id}")
	public String getCorsiPerCategoria(@PathVariable("id") Long id, Model model) {
	    // orElse(null) trasforma l'Optional in una Categoria (o null se non trovato)
	    Categoria categoria = this.categoriaService.findById(id).orElse(null);
	    
	    if (categoria != null) {
	        model.addAttribute("categoria", categoria);
	        return "categoria.html";
	    } else {
	        return "redirect:/categorie";
	    }
	}
	
	@GetMapping("/admin/nuovaCategoria")
	public String categoriaForm(Model model) {
		model.addAttribute("categoria", new Categoria());
		return "admin/categoriaForm.html";
	}
	
    @PostMapping("/admin/nuovaCategoria") // 
    public String salvaNuovaCategoria(@Valid @ModelAttribute("categoria") Categoria categoria, BindingResult result) { // <--- Corretto attributo
        if (result.hasErrors()) {
            return "admin/categoriaForm.html";
        }
        categoriaService.save(categoria);
        return "redirect:/categorie";
    }
    
    @PostMapping("/admin/eliminaCategoria/{id}") // <--- Aggiunto /{id}
    public String eliminaCategoria(@PathVariable("id") Long id) {
    	categoriaService.deleteById(id);
        return "redirect:/categorie";
    }
    
    
    
    
    @GetMapping("/admin/modificaCategoria/{id}")
    public String formModificaCategoria(@PathVariable("id") Long id, Model model) {
        Categoria categoria = this.categoriaService.findById(id).orElse(null);
        if (categoria == null) {
            return "redirect:/categorie";
        }
        // Usa "categoria" (singolare) per il binding col form
        model.addAttribute("categoria", categoria);
        return "admin/modificaCategoria.html"; 
    }
    
    @PostMapping("/admin/modificaCategoria/{id}") // Corretto il mapping
    public String salvaModificaCategoria(@Valid @ModelAttribute("categoria") Categoria categoria, 
                                      BindingResult result, 
                                      @PathVariable("id") Long id) {
        if (result.hasErrors()) {
            return "admin/modificaCategoria.html";
        }
        // Assicurati che l'oggetto abbia l'ID corretto prima del salvataggio
        categoria.setId(id);
        categoriaService.save(categoria);
        return "redirect:/categorie";
    }
}