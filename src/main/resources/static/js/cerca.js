function SearchBar() {
  // Dichiarazione degli stati per gestire i dati del componente
  const [inputValue, setInputValue] = React.useState(''); // Memorizza il testo digitato nell'input
  const [searchQuery, setSearchQuery] = React.useState(''); // Memorizza la query effettiva dopo il debounce
  const [corsi, setCorsi] = React.useState([]); // Memorizza la lista dei corsi ricevuta dal backend
  const [isLoading, setIsLoading] = React.useState(false); // Gestisce lo stato di caricamento (spinner)
  const [error, setError] = React.useState(null); // Memorizza eventuali messaggi di errore

  // Effetto per il Debounce: attende 300ms prima di aggiornare la query di ricerca
  React.useEffect(() => {
    const handler = setTimeout(() => { // Avvia un timer di 300ms
      setSearchQuery(inputValue); // Aggiorna la query di ricerca dopo il ritardo
    }, 300);

    return () => { // Funzione di pulizia dell'effetto
      clearTimeout(handler); // Cancella il timer se l'input cambia prima dei 300ms
    };
  }, [inputValue]); // L'effetto viene rieseguito a ogni modifica di inputValue

  // Effetto per eseguire la chiamata API quando la query di ricerca cambia
  React.useEffect(() => {
    if (searchQuery.trim().length > 0) { // Controlla che la query non sia vuota
      setIsLoading(true); // Imposta lo stato di caricamento su vero
      setError(null); // Resetta gli errori precedenti
      
      // Esegue la chiamata al controller Spring Boot
      fetch(`/api/corsi/ricerca?q=${encodeURIComponent(searchQuery)}`)
        .then(res => { // Gestisce la risposta HTTP
          if (!res.ok) throw new Error("Si è verificato un errore nel caricamento dei dati."); // Lancia errore se risposta non OK
          return res.json(); // Converte la risposta in formato JSON
        })
        .then(data => { // Gestisce i dati convertiti
          setCorsi(data); // Salva i dati ricevuti nello stato dei corsi   ///corsi
          setIsLoading(false); // Spegne lo stato di caricamento
        })
        .catch(err => { // Gestisce eventuali errori nella fetch
          console.error("Errore:", err); // Logga l'errore in console
          setError(err.message); // Salva il messaggio di errore nello stato
          setIsLoading(false); // Spegne lo stato di caricamento
        });
    } else {
      setCorsi([]); // Svuota la lista se la query è vuota
    }
  }, [searchQuery]); // L'effetto viene rieseguito a ogni modifica di searchQuery

  // Renderizzazione dell'interfaccia utente
  return (
    <div style={{ marginTop: '20px' }}>
      {/* Contenitore dell'input di ricerca */}
      <div style={{ position: 'relative', marginBottom: '40px' }}>
        <input 
          type="text" 
          placeholder="Cerca per titolo del corso o area tematica (es: Java, Design)..." 
          value={inputValue} // Lega il valore dell'input allo stato inputValue
          onChange={(e) => setInputValue(e.target.value)} // Aggiorna lo stato ad ogni tasto premuto
          style={{ 
            width: '100%', 
            padding: '16px 20px', 
            fontSize: '1.1rem',
            border: '2px solid #eef0f4',
            borderRadius: '16px',
            outline: 'none',
            boxSizing: 'border-box',
            boxShadow: '0 5px 15px rgba(0, 0, 0, 0.02)',
            fontFamily: 'inherit',
            transition: 'all 0.3s ease'
          }} 
          onFocus={(e) => e.target.style.borderColor = '#5a55ca'} // Cambia bordo al focus
          onBlur={(e) => e.target.style.borderColor = '#eef0f4'} // Ripristina bordo al blur
        />
        
      </div>

      {/* Messaggio di errore se presente */}
      {error && (
        <div style={{ color: '#ff4d4d', padding: '15px', background: '#ffebeb', borderRadius: '12px', marginBottom: '20px' }}>
          ⚠️ {error}
        </div>
      )}

      {/* Stato: Nessun risultato trovato */}
      {!isLoading && searchQuery.trim().length > 0 && corsi.length === 0 && (
        <div style={{ textAlign: 'center', padding: '50px 20px', color: '#666' }}>
          <div style={{ fontSize: '3rem', marginBottom: '15px' }}>🔍</div>
          <h3>Nessun corso trovato</h3>
          <p>Non abbiamo trovato nessun corso corrispondente a "{searchQuery}". Prova con parole chiave diverse.</p>
        </div>
      )}

      {/* Stato: Benvenuto (ricerca vuota) */}
      {searchQuery.trim().length === 0 && (
        <div style={{ textAlign: 'center', padding: '40px 20px', color: '#999', border: '2.5px dashed #eef0f4', borderRadius: '24px' }}>
          <p style={{ fontSize: '1.05rem', margin: 0 }}>Digita qualcosa nella barra di ricerca per visualizzare i corsi in tempo reale.</p>
        </div>
      )}

      {/* Griglia dei risultati */}
      <div style={{ 
        display: 'grid', 
        gridTemplateColumns: 'repeat(auto-fill, minmax(320px, 1fr))', 
        gap: '30px' 
      }}>
        {corsi.map(corso => ( // Cicla sulla lista dei corsi ricevuta
          <a 
            key={corso.id} // Identificatore univoco per React
            href={`/corso/${corso.id}`} // Link alla pagina del corso
            className="search-course-card"
            style={{ 
              textDecoration: 'none',
              color: 'inherit',
              background: '#fff', 
              padding: '25px', 
              borderRadius: '20px', 
              border: '2px solid #eef0f4', 
              boxShadow: '0 5px 15px rgba(0,0,0,0.03)',
              display: 'flex',
              flexDirection: 'column',
              justifyContent: 'space-between',
              transition: 'all 0.3s ease'
            }}
          >
            <div>
              <h3 style={{ margin: '0 0 10px 0', fontSize: '1.25rem', color: '#1a1a1a' }}>{corso.titolo}</h3>
              <p style={{ fontSize: '0.9rem', color: '#666', margin: '0 0 15px 0', display: '-webkit-box', WebkitLineClamp: '2', WebkitBoxOrient: 'vertical', overflow: 'hidden' }}>
                {corso.descrizione}
              </p>
			  
              <div style={{ margin: '0 0 15px 0' }}>
                {corso.categorie && corso.categorie.map(c => ( // Cicla sulle categorie del corso
                  <span 
                    key={c.id} 
                    style={{ 
                      background: '#e8e7fa', 
                      color: '#5a55ca', 
                      padding: '4px 10px', 
                      borderRadius: '8px', 
                      fontSize: '0.78rem', 
                      marginRight: '6px',
                      display: 'inline-block',
                      fontWeight: 600
                    }}
                  >
                    {c.nome}
                  </span>
                ))}
              </div>
            </div>

            <div style={{ 
              borderTop: '1px solid #f3f4f6', 
              paddingTop: '15px', 
              display: 'flex', 
              justifyContent: 'space-between', 
              alignItems: 'center',
              fontSize: '0.85rem',
              color: '#888'
            }}>
              <div>
                👤 <span style={{ fontWeight: 600, color: '#333' }}>
                  {corso.autore ? `${corso.autore.nome} ${corso.autore.cognome}` : 'Autore non noto'}
                </span>
              </div>
              <div style={{ fontWeight: 700, color: '#5a55ca', fontSize: '1rem' }}>
                {corso.prezzo === 0 ? 'Gratis' : `${corso.prezzo.toFixed(2)}€`}
              </div>
            </div>
          </a>
        ))}
      </div>

      {/* Stili CSS aggiuntivi per le animazioni */}
      <style>{`																				
        @keyframes spin {
          0% { transform: rotate(0deg); }
          100% { transform: rotate(360deg); }
        }
        .search-course-card:hover {
          transform: translateY(-8px);
          border-color: #5a55ca !important;
          box-shadow: 0 10px 25px rgba(90, 85, 202, 0.08) !important;
        }
      `}</style>
    </div>
  );
}

// Inizializzazione della radice React e montaggio del componente nel DOM
const root = ReactDOM.createRoot(document.getElementById('root')); 
root.render(<SearchBar />); // Renderizza SearchBar dentro l'elemento con id="root"