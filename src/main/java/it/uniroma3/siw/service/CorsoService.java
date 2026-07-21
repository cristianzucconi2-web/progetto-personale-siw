package it.uniroma3.siw.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.uniroma3.siw.model.Categoria;
import it.uniroma3.siw.model.Corso;
import it.uniroma3.siw.repository.CorsoRepository;

@Service
public class CorsoService {

    private static final Logger log = LoggerFactory.getLogger(CorsoService.class);

    @Autowired
    private CorsoRepository corsoRepository;

    @Transactional(readOnly = true)
    public List<Corso> findAll() {
        return corsoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Corso> findById(Long id) {
        return corsoRepository.findById(id);
    }

    @Transactional
    public Corso save(Corso corso) {
        return corsoRepository.save(corso);
    }

    @Transactional
    public void deleteById(Long id) {
        corsoRepository.deleteById(id);
    }
    
    @Transactional
    public void aggiungiCategoria(Long corsoId, Categoria categoria) {
        Corso corso = corsoRepository.findById(corsoId).orElseThrow();
        corso.getCategorie().add(categoria);
        corsoRepository.save(corso);
    }
    
    @Transactional
    public void cancellaCategoria(Long corsoId, Categoria categoria) {
        Corso corso = corsoRepository.findById(corsoId).orElseThrow();
        corso.getCategorie().remove(categoria);
        corsoRepository.save(corso);
    }
    
    @Transactional(readOnly = true)
    public List<Corso> cercaPerCategoria(String nomeCategoria) {
        return corsoRepository.findByCategorie_NomeContainingIgnoreCase(nomeCategoria);
    }

    @Transactional(readOnly = true)
    public List<Corso> cercaPerKeyword(String keyword) {
        return corsoRepository.findByTitoloOrCategoria(keyword);
    }

    // ================================================================
    // Metodi per l'analisi sperimentale delle strategie JPA
    // ================================================================

    /**
     * Strategia 1: LAZY loading (default JPA).
     * Causa N+1 query: 1 per i corsi + 1 per ogni autore acceduto.
     */
    @Transactional(readOnly = true)
    public List<Corso> findAllLazy() {
        log.info("[PERF] Strategia LAZY: findAll() senza JOIN FETCH");
        return corsoRepository.findAll();
    }

    /**
     * Strategia EAGER reale: findAll() (nessun JOIN), poi Hibernate.initialize()
     * forza il caricamento di autore e piattaforma con una query SEPARATA per
     * ciascun corso (nessun JOIN coinvolto). Riproduce esattamente il pattern
     * SQL che si otterrebbe con @ManyToOne(fetch = FetchType.EAGER) sul mapping,
     * senza però modificarlo globalmente (autore/piattaforma restano LAZY altrove).
     */
    @Transactional(readOnly = true)
    public List<Corso> findAllEagerLoad() {
        log.info("[PERF] Strategia EAGER: findAll() + inizializzazione forzata riga per riga (no JOIN)");
        List<Corso> corsi = corsoRepository.findAll();
        for (Corso c : corsi) {
            org.hibernate.Hibernate.initialize(c.getAutore());
            org.hibernate.Hibernate.initialize(c.getPiattaforma());
        }
        return corsi;
    }

    /**
     * Strategia JOIN FETCH: carica corsi, autori e categorie in un'unica query
     * (con DISTINCT per evitare duplicati dal prodotto cartesiano M:N).
     */
    @Transactional(readOnly = true)
    public List<Corso> findAllJoinFetchConCategorie() {
        log.info("[PERF] Strategia JOIN FETCH + Categorie: query con JOIN FETCH su autore e categorie");
        return corsoRepository.findAllConAutoreECategorie();
    }

    /**
     * Strategia 4: @EntityGraph.
     * Alternativa dichiarativa a JOIN FETCH, comportamento simile.
     */
    @Transactional(readOnly = true)
    public List<Corso> findAllEntityGraph() {
        log.info("[PERF] Strategia @EntityGraph: caricamento autore e piattaforma via EntityGraph");
        return corsoRepository.findAllConEntityGraph();
    }

    @Transactional(readOnly = true)
    public long count() {
        return corsoRepository.count();
    }
}