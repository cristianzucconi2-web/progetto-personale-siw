package it.uniroma3.siw.model;


import jakarta.persistence.*;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class Piattaforma {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    
    private String nome;
    private String urlSito;
    private String descrizione;

    @OneToMany(mappedBy = "piattaforma")
    @JsonIgnore
    private List<Corso> corsi;

    // Getter e Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getUrlSito() { return urlSito; }
    public void setUrlSito(String urlSito) { this.urlSito = urlSito; }
    public String getDescrizione() { return descrizione; }
    public void setDescrizione(String descrizione) { this.descrizione = descrizione; }
    public List<Corso> getCorsi() { return corsi; }
    public void setCorsi(List<Corso> corsi) { this.corsi = corsi; }
}