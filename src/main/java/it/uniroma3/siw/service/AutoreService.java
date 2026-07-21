package it.uniroma3.siw.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import it.uniroma3.siw.model.Autore;
import it.uniroma3.siw.repository.AutoreRepository;

@Service
public class AutoreService {

	@Autowired 
	private AutoreRepository autoreRepository; // Aggiunto 'private' per incapsulamento
	
    @Transactional(readOnly = true)
	public List<Autore> findAllAutori() {
		return autoreRepository.findAll();
	}
	
    @Transactional(readOnly = true)
	public long count() {
		return autoreRepository.count();
	}
    @Transactional(readOnly = true)
	public Optional<Autore> findById(Long id) {
		return autoreRepository.findById(id);
	}
	
	@Transactional
	public void deleteById(Long id) {
		autoreRepository.deleteById(id);
	}
    
    @Transactional
    public Autore save(Autore autore) {
        return autoreRepository.save(autore);
    }
}