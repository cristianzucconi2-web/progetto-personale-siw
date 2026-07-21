package it.uniroma3.siw.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
public class Commento {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Min(value = 1, message = "Il voto deve essere almeno 1")
    @Max(value = 5, message = "Il voto deve essere al massimo 5")
    private Integer voto;

    @NotBlank(message = "Il testo del commento non può essere vuoto")
    @Size(min = 5, max = 1000, message = "Il commento deve avere tra 5 e 1000 caratteri")
    private String commento;

    private LocalDate dataPubblicazione;

    @ManyToOne
    private User utente; // Collega all'utente (User)

    @ManyToOne
    @JsonIgnore
    private Corso corso; // Collega al corso

    // Getter e Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getVoto() { return voto; }
    public void setVoto(Integer voto) { this.voto = voto; }
    public String getCommento() { return commento; }
    public void setCommento(String commento) { this.commento = commento; }
    public LocalDate getDataPubblicazione() { return dataPubblicazione; }
    public void setDataPubblicazione(LocalDate dataPubblicazione) { this.dataPubblicazione = dataPubblicazione; }
    public User getUtente() { return utente; }
    public void setUtente(User utente) { this.utente = utente; }
    public Corso getCorso() { return corso; }
    public void setCorso(Corso corso) { this.corso = corso; }
}