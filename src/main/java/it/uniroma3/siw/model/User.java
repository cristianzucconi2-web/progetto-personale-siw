package it.uniroma3.siw.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;



@Entity
@Table(name = "users")
public class User {

	@Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

	@NotBlank(message = "Il nome è obbligatorio")
	private String name;

	@NotBlank(message = "Il cognome è obbligatorio")
	private String surname;

	@NotBlank(message = "L'email è obbligatoria")
	@Email(message = "Formato email non valido")
	@Column(unique = true)
	private String email;


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getSurname() { return surname; }
	public void setSurname(String surname) { this.surname = surname; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	 
}