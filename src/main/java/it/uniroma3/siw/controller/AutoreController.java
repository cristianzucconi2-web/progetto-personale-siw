package it.uniroma3.siw.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import it.uniroma3.siw.model.Autore;
import it.uniroma3.siw.service.AutoreService;
import jakarta.validation.Valid;


@Controller
public class AutoreController {

	
	@Autowired
    private AutoreService autoreService;

    @GetMapping("/autori")
    public String getAutore(Model model) {
    	model.addAttribute("autori", this.autoreService.findAllAutori());
    	return "autori.html";
    	
    }
    
    @GetMapping("/autore/{id}")
    public String getAutore(@PathVariable("id") Long id, Model model) {
        // Estrai l'autore dall'Optional usando .get() o .orElse(null)
        model.addAttribute("autore", this.autoreService.findById(id).orElse(null));
        return "autore.html";
    }
    
     @GetMapping("admin/nuovoAutore")
    	 public String formNuovoAutore(Model model) {
    	 	model.addAttribute("autore", new Autore());
    	 	return "admin/autoreForm.html";
     }
     
     @PostMapping("/admin/nuovoAutore")
     public String salvaNuovoAutore(@Valid @ModelAttribute("autore") Autore autore, BindingResult result) {
         if (result.hasErrors()) {
             return "admin/autoreForm.html";
         }
         autoreService.save(autore);
         return "redirect:/autori";
     }
     
     @PostMapping("/admin/eliminaAutore/{id}")
     public String eliminaAutore(@PathVariable("id") Long id) {
         autoreService.deleteById(id);
         return "redirect:/autori";
     }
     
     @GetMapping("/admin/modificaAutore/{id}")
     public String formModificaAutore(@PathVariable("id") Long id, Model model) {
         // Recupera l'autore dal service
         Autore autore = this.autoreService.findById(id).orElse(null);
         if (autore == null) {
             return "redirect:/autori"; // O una pagina di errore personalizzata
         }
         model.addAttribute("autore", autore);
         return "admin/modificaAutore.html"; // Riutilizzi lo stesso form della creazione
     }
     
     
     @PostMapping("/admin/modificaAutore/{id}")
     public String salvaModificaAutore(@Valid @ModelAttribute("autore") Autore autore, 
                                       BindingResult result, 
                                       @PathVariable("id") Long id) {
         if (result.hasErrors()) {
             return "admin/modificaAutore.html"; // Ritorna al form se ci sono errori di validazione
         }
         // Imposta l'ID dell'autore ricevuto dal percorso per assicurare l'update
         autore.setId(id);
         autoreService.save(autore);
         return "redirect:/autori";
     }
     
     
     
     
}
