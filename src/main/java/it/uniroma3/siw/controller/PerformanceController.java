package it.uniroma3.siw.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import it.uniroma3.siw.service.AnalisiPerformanceService;
import it.uniroma3.siw.service.AnalisiPerformanceService.BenchmarkResult;

/**
 * Controller per l'analisi sperimentale delle prestazioni JPA.
 * 
 * Caso d'uso analizzato: "Caricamento lista corsi con autori e categorie"
 * (endpoint GET /corsi — usato dalla pagina principale dei corsi).
 * 
 * Delega la logica di benchmark al service layer (AnalisiPerformanceService).
 */
@Controller
public class PerformanceController {

    @Autowired
    private AnalisiPerformanceService performanceService;

    @GetMapping("/admin/performance")
    public String analisiPerformance(Model model) {

        // Esegue il benchmark e ottiene i risultati
        Map<String, BenchmarkResult> risultati = performanceService.eseguiBenchmark();

        model.addAttribute("risultati", risultati);
        model.addAttribute("ripetizioni", 5);

        // Trova la strategia più veloce
        String migliore = risultati.entrySet().stream()
            .min((a, b) -> Long.compare(a.getValue().getTempoMs(), b.getValue().getTempoMs()))
            .map(Map.Entry::getKey)
            .orElse("-");
        
        model.addAttribute("migliore", migliore);

        return "admin/performance";
    }
}

