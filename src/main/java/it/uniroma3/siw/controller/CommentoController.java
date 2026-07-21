package it.uniroma3.siw.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import it.uniroma3.siw.model.Commento;
import it.uniroma3.siw.model.Credentials;
import it.uniroma3.siw.model.User;
import it.uniroma3.siw.service.CommentoService;
import it.uniroma3.siw.service.CredentialsService;
import it.uniroma3.siw.service.CorsoService;

@Controller
public class CommentoController {

    @Autowired private CommentoService commentoService;
    @Autowired private CorsoService corsoService; // Cambiato da PartitaService
    @Autowired private CredentialsService credentialService;

    // Aggiunta Commento
    @PostMapping("/corso/{id}/commento")
    public String aggiungiCommento(@PathVariable("id") Long id, 
                                   @RequestParam("testo") String testo,
                                   @RequestParam(value = "voto", required = false) Integer voto) {
        
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Credentials credentials = credentialService.getCredentials(username);
        User autore = credentials.getUser();
        
        if (autore != null) {
            Commento nuovoCommento = new Commento();
            nuovoCommento.setCommento(testo);
            nuovoCommento.setVoto(voto);
            nuovoCommento.setDataPubblicazione(java.time.LocalDate.now());
            nuovoCommento.setUtente(autore);
            nuovoCommento.setCorso(corsoService.findById(id).orElse(null));
            commentoService.save(nuovoCommento);
        }
        
        return "redirect:/corso/" + id;
    }
    
 // Carica il form di modifica
    @GetMapping("/commento/modifica/{id}")
    public String formModificaCommento(@PathVariable Long id, Model model) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Credentials credentials = credentialService.getCredentials(username);
        User utenteLoggato = credentials.getUser(); 
        
        Commento commento = commentoService.findById(id);
        
        // Sicurezza: solo il proprietario può vedere il form di modifica
        if (commento != null && commento.getUtente().getId().equals(utenteLoggato.getId())) {
            model.addAttribute("commento", commento);
            return "modificaCommento.html"; // Assicurati che questo sia il nome del tuo file html
        }
        
        // Se non è il proprietario o il commento non esiste, torna alla home o al corso
        return "redirect:/";
    }

    // Modifica Commento
    @PostMapping("/commento/modifica/{id}")
    public String salvaModificaCommento(@PathVariable Long id, @RequestParam String testo) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Credentials credentials = credentialService.getCredentials(username);
        User utenteLoggato = credentials.getUser(); 
        
        Commento commento = commentoService.findById(id);
        
        // Controllo Ownership
        if (commento.getUtente().getId().equals(utenteLoggato.getId())) {
            commento.setCommento(testo);
            commentoService.save(commento);
        }
        
        return "redirect:/corso/" + commento.getCorso().getId(); // Cambiato
    }

    // Elimina Commento
    @PostMapping("/commento/elimina/{id}")
    public String eliminaCommento(@PathVariable Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Credentials credentials = credentialService.getCredentials(username);
        User utenteLoggato = credentials.getUser();
        Commento commento = commentoService.findById(id);

        // Controllo: Admin O Autore
        if (credentials.getRole().equals("ADMIN") || commento.getUtente().getId().equals(utenteLoggato.getId())) {
            commentoService.deleteById(id);
        }
        
        return "redirect:/corso/" + commento.getCorso().getId(); // Cambiato
    }
}