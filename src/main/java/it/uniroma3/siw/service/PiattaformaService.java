package it.uniroma3.siw.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import it.uniroma3.siw.model.Piattaforma;
import it.uniroma3.siw.repository.PiattaformaRepository;

@Service
public class PiattaformaService {

    @Autowired
    private PiattaformaRepository piattaformaRepository;

    @Transactional(readOnly = true)
    public List<Piattaforma> findAll() {
        return piattaformaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Piattaforma> findById(Long id) {
        return piattaformaRepository.findById(id);
    }

    @Transactional
    public Piattaforma save(Piattaforma piattaforma) {
        return piattaformaRepository.save(piattaforma);
    }

    @Transactional
    public void deleteById(Long id) {
        piattaformaRepository.deleteById(id);
    }
    

    @Transactional
    public long count() {
        return piattaformaRepository.count();
    }
}