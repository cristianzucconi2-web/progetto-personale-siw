package it.uniroma3.siw.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
public class Corso {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotBlank(message = "Il titolo è obbligatorio")
    @Size(min = 3, max = 200, message = "Il titolo deve avere tra 3 e 200 caratteri")
    private String titolo;

    @NotBlank(message = "La descrizione è obbligatoria")
    @Size(min = 10, max = 2000, message = "La descrizione deve avere tra 10 e 2000 caratteri")
    private String descrizione;

    @NotNull(message = "La durata è obbligatoria")
    @Min(value = 1, message = "La durata deve essere di almeno 1 ora")
    private Integer durata;

    @NotNull(message = "Il prezzo è obbligatorio")
    @DecimalMin(value = "0.0", message = "Il prezzo non può essere negativo")
    private Double prezzo;

    private String urlCorso;

    @NotNull(message = "L'autore è obbligatorio")
    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"corsi"})
    private Autore autore;

    @NotNull(message = "La piattaforma è obbligatoria")
    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    private Piattaforma piattaforma;

    @ManyToMany
    @JsonIgnoreProperties({"corsi"})
    private List<Categoria> categorie;

    @OneToMany(mappedBy = "corso", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Commento> commenti;


    
    // Getter e Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitolo() { return titolo; }
    public void setTitolo(String titolo) { this.titolo = titolo; }
    public String getDescrizione() { return descrizione; }
    public void setDescrizione(String descrizione) { this.descrizione = descrizione; }
    public Integer getDurata() { return durata; }
    public void setDurata(Integer durata) { this.durata = durata; }
    public Double getPrezzo() { return prezzo; }
    public void setPrezzo(Double prezzo) { this.prezzo = prezzo; }
    public String getUrlCorso() { return urlCorso; }
    public void setUrlCorso(String urlCorso) { this.urlCorso = urlCorso; }
    public Autore getAutore() { return autore; }
    public void setAutore(Autore autore) { this.autore = autore; }
    public Piattaforma getPiattaforma() { return piattaforma; }
    public void setPiattaforma(Piattaforma piattaforma) { this.piattaforma = piattaforma; }
    public List<Categoria> getCategorie() { return categorie; }
    public void setCategorie(List<Categoria> categorie) { this.categorie = categorie; }
    public List<Commento> getCommenti() { return commenti; }
    public void setCommenti(List<Commento> recensioni) { this.commenti = recensioni; }
}