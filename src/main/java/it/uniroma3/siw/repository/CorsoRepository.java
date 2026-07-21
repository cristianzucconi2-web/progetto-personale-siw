package it.uniroma3.siw.repository;

import it.uniroma3.siw.model.*;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CorsoRepository extends JpaRepository<Corso, Long> {

    // Ricerca per categoria
    List<Corso> findByCategorie_NomeContainingIgnoreCase(String nomeCategoria);

    // Ricerca per titolo
    List<Corso> findByTitoloContainingIgnoreCase(String titolo);

    // Ricerca per titolo o categoria (con join fetch per evitare N+1)
    @Query("SELECT DISTINCT c FROM Corso c LEFT JOIN FETCH c.autore LEFT JOIN FETCH c.categorie cat WHERE LOWER(c.titolo) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(cat.nome) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Corso> findByTitoloOrCategoria(@org.springframework.data.repository.query.Param("keyword") String keyword);

    // ============================================================
    // Query per analisi sperimentale delle prestazioni JPA
    // ============================================================

    /**
     * Strategia 1: findAll() con LAZY loading (default di JPA)
     * Causa N+1 query problem quando si accede ad autore e categorie.
     * Usare corsoRepository.findAll() direttamente.
     */

    /**
     * Strategia JOIN FETCH: carica autore e categorie in un'unica query —
     * attenzione al prodotto cartesiano, risolto con DISTINCT.
     */
    @Query("SELECT DISTINCT c FROM Corso c JOIN FETCH c.autore LEFT JOIN FETCH c.categorie")
    List<Corso> findAllConAutoreECategorie();

    /**
     * Strategia 4: @EntityGraph — alternativa dichiarativa a JOIN FETCH.
     * Equivalente a JOIN FETCH ma configurabile via annotazione.
     */
    @EntityGraph(attributePaths = {"autore", "piattaforma"})
    @Query("SELECT c FROM Corso c")
    List<Corso> findAllConEntityGraph();
}
