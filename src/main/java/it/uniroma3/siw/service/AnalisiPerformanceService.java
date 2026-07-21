package it.uniroma3.siw.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import it.uniroma3.siw.model.Corso;
import jakarta.persistence.EntityManagerFactory;

/**
 * Service per l'analisi sperimentale delle prestazioni JPA.
 *
 * Caso d'uso analizzato: caricamento della lista completa dei corsi con
 * le associazioni autore e categorie — scenario tipico della pagina /corsi.
 *
 * Per garantire un benchmark realistico ed evitare che la cache di sessione (L1)
 * di Hibernate nasconda il problema N+1 nei run successivi al warm-up,
 * ciascun run del benchmark viene eseguito all'interno di una transazione indipendente
 * e isolata tramite TransactionTemplate.
 */
@Service
public class AnalisiPerformanceService {

    private static final Logger log = LoggerFactory.getLogger(AnalisiPerformanceService.class);
    private static final int RIPETIZIONI = 5;

    @Autowired
    private CorsoService corsoService;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @jakarta.persistence.PersistenceContext
    private jakarta.persistence.EntityManager entityManager;

    /**
     * Esegue il benchmark completo delle 4 strategie di fetching JPA.
     * Non è annotato con @Transactional in modo che ciascun run possa
     * gestire la propria transazione isolata. Sincronizzato per evitare
     * collisioni sulle statistiche globali di Hibernate in caso di richieste parallele.
     */
    public synchronized Map<String, BenchmarkResult> eseguiBenchmark() {

        Statistics stats = entityManagerFactory
                .unwrap(SessionFactory.class)
                .getStatistics();
        stats.setStatisticsEnabled(true);

        Map<String, BenchmarkResult> risultati = new LinkedHashMap<>();

        risultati.put("LAZY (default JPA)", misura("LAZY", () -> corsoService.findAllLazy(), stats,
            "findAll() standard — accesso LAZY. Il template accede a corso.autore.nome " +
            "per ogni corso, causando 1 query SQL aggiuntiva per autore: problema N+1."));

        risultati.put("EAGER (N+1)", misura("EAGER", () -> corsoService.findAllEagerLoad(), stats,
            "findAll() + Hibernate.initialize(autore/piattaforma) riga per riga — nessun JOIN: " +
            "una query SQL separata per ogni corso, come farebbe automaticamente Hibernate con " +
            "@ManyToOne(fetch = FetchType.EAGER). Le categorie restano LAZY: se accedute, N+1 ulteriore."));

        risultati.put("JOIN FETCH", misura("JOIN FETCH", () -> corsoService.findAllJoinFetchConCategorie(), stats,
            "SELECT DISTINCT c FROM Corso c JOIN FETCH c.autore LEFT JOIN FETCH c.categorie — " +
            "Carica corsi, autori e categorie in un'unica query SQL. DISTINCT evita righe duplicate " +
            "dal prodotto cartesiano della relazione M:N con categorie."));

        risultati.put("@EntityGraph (autore + piattaforma)", misura("EntityGraph", () -> corsoService.findAllEntityGraph(), stats,
            "@EntityGraph(attributePaths={\"autore\",\"piattaforma\"}) — " +
            "Alternativa dichiarativa a JOIN FETCH. Spring Data JPA genera automaticamente " +
            "il JOIN. Più flessibile: può essere attivato/disattivato senza cambiare la query."));

        return risultati;
    }

    /**
     * Misura le prestazioni di una singola strategia:
     * - esegue ogni run all'interno di una transazione dedicata (L1 cache vuota)
     * - calcola la mediana dei tempi dei run successivi al primo (warm-up)
     * - conta le query SQL reali emesse ad ogni iterazione
     */
    private BenchmarkResult misura(String nome,
                                   java.util.function.Supplier<List<Corso>> strategia,
                                   Statistics stats,
                                   String descrizione) {
        List<Long> tempi = new ArrayList<>();
        // Usiamo un array per poter aggiornare il valore all'interno della lambda del TransactionTemplate
        final int[] nCorsiArray = new int[1];
        long queryCount = 0;

        TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
        transactionTemplate.setReadOnly(true);

        for (int i = 0; i < RIPETIZIONI; i++) {
            stats.clear();

            long inizio = System.nanoTime();
            // Eseguiamo query e forzatura lazy loading all'interno di una transazione isolata
            transactionTemplate.execute(status -> {
                // Svuota esplicitamente la L1 cache della sessione corrente gestita da OSIV
                entityManager.clear();
                
                List<Corso> risultato = strategia.get();
                nCorsiArray[0] = risultato.size();

                // Forziamo il caricamento delle associazioni lazy per misurare l'effetto N+1
                for (Corso c : risultato) {
                    if (c.getAutore() != null) {
                        c.getAutore().getNome();
                    }
                    if (c.getCategorie() != null) {
                        c.getCategorie().size();
                    }
                }
                return null;
            });
            long fine = System.nanoTime();

            long ms = (fine - inizio) / 1_000_000;
            tempi.add(ms);

            long queryEseguite = stats.getPrepareStatementCount();
            if (i > 0) {
                queryCount += queryEseguite;
            }

            log.info("[PERF] Strategia '{}' - run {}: {} ms | query SQL: {}", nome, i + 1, ms, queryEseguite);
        }

        // Mediana dei tempi escluso il warm-up
        List<Long> tempiSenzaWarmup = new ArrayList<>(tempi.subList(1, tempi.size()));
        tempiSenzaWarmup.sort(Long::compare);
        long mediana = tempiSenzaWarmup.get(tempiSenzaWarmup.size() / 2);

        // Numero medio di query eseguite per run (escluso warm-up)
        long queryMedie = queryCount / (RIPETIZIONI - 1);

        return new BenchmarkResult(mediana, nCorsiArray[0], descrizione, tempi, queryMedie);
    }

    public static class BenchmarkResult {
        private final long tempoMs;
        private final int nCorsi;
        private final String descrizione;
        private final List<Long> tuttiTempi;
        private final long queryCount;

        public BenchmarkResult(long tempoMs, int nCorsi, String descrizione,
                               List<Long> tuttiTempi, long queryCount) {
            this.tempoMs = tempoMs;
            this.nCorsi = nCorsi;
            this.descrizione = descrizione;
            this.tuttiTempi = tuttiTempi;
            this.queryCount = queryCount;
        }

        public long getTempoMs()        { return tempoMs; }
        public int getNCorsi()          { return nCorsi; }
        public String getDescrizione()  { return descrizione; }
        public List<Long> getTuttiTempi() { return tuttiTempi; }
        public long getQueryCount()     { return queryCount; }

        /**
         * Comportamento dedotto dal numero di query realmente eseguite,
         * non dal nome della strategia: se le query sono vicine a 1+nCorsi
         * c'è ancora un problema N+1 (anche parziale, es. su un'associazione
         * non coperta dal JOIN FETCH/EntityGraph).
         */
        public String getComportamento() {
            if (queryCount <= 2) {
                return "1 query (SELECT unico)";
            } else if (queryCount < nCorsi) {
                return "N+1 parziale (associazione non coperta dal fetch)";
            } else {
                return "1 + N (N+1 problem)";
            }
        }

        public String getBadgeClass() {
            if (queryCount <= 2) return "badge badge-fast";
            if (queryCount < nCorsi) return "badge badge-ok";
            return "badge badge-slow";
        }

        public String getBadgeText() {
            if (queryCount <= 2) return "Ottimale";
            if (queryCount < nCorsi) return "Parzialmente ottimizzato";
            return "Inefficiente (N+1)";
        }
    }
}
