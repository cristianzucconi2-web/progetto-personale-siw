package it.uniroma3.siw.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
public class Autore {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotBlank(message = "Il nome dell'autore è obbligatorio")
    private String nome;

    @NotBlank(message = "Il cognome dell'autore è obbligatorio")
    private String cognome;
    @Column(length = 2000)
    private String biografia;

    @OneToMany(mappedBy = "autore", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Corso> corsi;
    

    // Getter e Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCognome() { return cognome; }
    public void setCognome(String cognome) { this.cognome = cognome; }
    public String getBiografia() { return biografia; }
    public void setBiografia(String biografia) { this.biografia = biografia; }
    public List<Corso> getCorsi() { return corsi; }
    public void setCorsi(List<Corso> corsi) { this.corsi = corsi; }
}
