package it.uniroma3.siw.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import it.uniroma3.siw.model.Piattaforma;
import it.uniroma3.siw.service.PiattaformaService;
import jakarta.validation.Valid;

@Controller
public class PiattaformaController {

    @Autowired
    private PiattaformaService piattaformaService;

    @GetMapping("/piattaforme")
    public String getPiattaforme(Model model) {
        model.addAttribute("piattaforme", this.piattaformaService.findAll());
        return "piattaforme.html";
    }

    @GetMapping("/piattaforma/{id}")
    public String getPiattaforma(@PathVariable("id") Long id, Model model) {
        model.addAttribute("piattaforma", this.piattaformaService.findById(id).orElse(null));
        return "piattaforma.html";
    }

    @GetMapping("/admin/nuovaPiattaforma")
    public String piattaformaForm(Model model) {
        model.addAttribute("piattaforma", new Piattaforma());
        return "admin/piattaformaForm.html";
    }

    @PostMapping("/admin/nuovaPiattaforma")
    public String salvaNuovaPiattaforma(@Valid @ModelAttribute("piattaforma") Piattaforma piattaforma, BindingResult result) {
        if (result.hasErrors()) {
            return "admin/piattaformaForm.html";
        }
        piattaformaService.save(piattaforma);
        return "redirect:/piattaforme";
    }

    @PostMapping("/admin/eliminaPiattaforma/{id}")
    public String eliminaPiattaforma(@PathVariable("id") Long id) {
        piattaformaService.deleteById(id);
        return "redirect:/piattaforme";
    }
}