package it.uniroma3.siw.controller;

import it.uniroma3.siw.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import it.uniroma3.siw.model.Corso;
import it.uniroma3.siw.model.Credentials;
import it.uniroma3.siw.service.AutoreService;
import it.uniroma3.siw.service.CategoriaService;
import it.uniroma3.siw.service.CommentoService;
import it.uniroma3.siw.service.CorsoService;
import it.uniroma3.siw.service.CredentialsService;
import it.uniroma3.siw.service.PiattaformaService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;

@Controller
public class CorsoController {

    private final UserService userService;
	@Autowired
    private CorsoService corsoService;
    @Autowired
    private CredentialsService credentialsService;
    @Autowired
    private AutoreService autoreService;
    @Autowired
    private CategoriaService categoriaService;
    @Autowired
    private CommentoService commentoService;
    @Autowired
    private PiattaformaService piattaformaService;

	CorsoController(UserService userService) {
		this.userService = userService;
	}

    @GetMapping("/cerca")
    public String cerca(Model model) {
        model.addAttribute("categorie", this.categoriaService.findAll());
        return "cerca"; // Ritorna cerca.html
    }
    
    @GetMapping("/corsi")
    public String getCorsi(Model model) {
        model.addAttribute("corsi", this.corsoService.findAll());
        model.addAttribute("categorie", this.categoriaService.count());

        return "corsi.html";
    }

    @GetMapping("/corso/{id}")
    public String getCorso(@PathVariable("id") Long id, Model model) {
        this.addCredentialsToModel(model);
        Corso corso = this.corsoService.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Corso non trovato con ID: " + id));
        model.addAttribute("corso", corso);
        model.addAttribute("commenti", this.commentoService.findByCorsoId(id));
        return "corso.html";
    }

    private void addCredentialsToModel(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && !(authentication instanceof AnonymousAuthenticationToken)) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            Credentials credentials = credentialsService.getCredentials(userDetails.getUsername());
            model.addAttribute("credentials", credentials);
        }
    }

    @GetMapping("/admin/nuovoCorso")
    public String formNuovoCorso(Model model) {
        model.addAttribute("corso", new Corso());
        model.addAttribute("autori", autoreService.findAllAutori());
        model.addAttribute("categorie", categoriaService.findAll());
        model.addAttribute("piattaforme", piattaformaService.findAll());
        return "admin/corsoForm";
    }

    @PostMapping("/admin/nuovoCorso")
    public String salvaNuovoCorso(@Valid @ModelAttribute Corso corso, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("autori", autoreService.findAllAutori());
            model.addAttribute("categorie", categoriaService.findAll());
            model.addAttribute("piattaforme", piattaformaService.findAll());
            return "admin/corsoForm";
        }
        
        corsoService.save(corso);
        return "redirect:/corsi";
    }

    @PostMapping("/admin/eliminaCorso/{id}")
    public String eliminaCorso(@PathVariable Long id) {
        corsoService.deleteById(id);
        return "redirect:/corsi";
    }

    @GetMapping("/admin/modificaCorso/{id}")
    public String modificaCorso(@PathVariable Long id, Model model) {
        Corso corso = corsoService.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Corso non trovato con ID: " + id));
        model.addAttribute("corso", corso);
        model.addAttribute("autori", autoreService.findAllAutori());
        model.addAttribute("categorie", categoriaService.findAll());
        model.addAttribute("piattaforme", piattaformaService.findAll());
        return "admin/modificaCorso";
    }

    @PostMapping("/admin/modificaCorso/{id}")
    public String salvaModificaCorso(@Valid @ModelAttribute("corso") Corso corso, 
                                     BindingResult bindingResult, 
                                     @PathVariable Long id, 
                                     Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("autori", autoreService.findAllAutori());
            model.addAttribute("categorie", categoriaService.findAll());
            return "admin/modificaCorso";
        }

        Corso corsoEsistente = corsoService.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Corso non trovato con ID: " + id));

        // Aggiorna i campi del corso esistente
        corsoEsistente.setTitolo(corso.getTitolo());
        corsoEsistente.setDescrizione(corso.getDescrizione());
        corsoEsistente.setDurata(corso.getDurata());
        corsoEsistente.setPrezzo(corso.getPrezzo());
        corsoEsistente.setUrlCorso(corso.getUrlCorso());
        corsoEsistente.setAutore(corso.getAutore());
        corsoEsistente.setPiattaforma(corso.getPiattaforma());
        corsoEsistente.setCategorie(corso.getCategorie());

        corsoService.save(corsoEsistente);
        return "redirect:/corsi";
    }

    @GetMapping("/admin/corsi")
    public String getAdminCorsi(Model model) {
        model.addAttribute("corsi", this.corsoService.findAll());
        return "admin/corsi";
    }
}