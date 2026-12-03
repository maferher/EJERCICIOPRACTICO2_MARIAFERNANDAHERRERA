package com.luciernaga.cine.serviceimpl;

import com.luciernaga.cine.domain.Pelicula;
import com.luciernaga.cine.repository.PeliculaRepository;
import com.luciernaga.cine.service.PeliculaService;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author mafer
 */
@Service
public class PeliculaServiceImpl implements PeliculaService {

    private final PeliculaRepository peliculaRepository;

    public PeliculaServiceImpl(PeliculaRepository peliculaRepository) {
        this.peliculaRepository = peliculaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pelicula> getPeliculas() {
        return peliculaRepository.findAllByOrderByTituloAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pelicula> getPeliculasActivas() {
        return peliculaRepository.findByActivaTrueOrderByTituloAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Pelicula> getPelicula(Long id) {
        return peliculaRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getGeneros() {
        return peliculaRepository.listarGenerosActivos();
    }

    @Override
    @Transactional
    public void guardar(Pelicula pelicula) {
        if (pelicula.getId() != null && !peliculaRepository.existsById(pelicula.getId())) {
            throw new IllegalArgumentException("La película no existe.");
        }
        pelicula.setTitulo(pelicula.getTitulo().trim());
        pelicula.setGenero(pelicula.getGenero().trim());
        peliculaRepository.save(pelicula);
    }

    @Override
    @Transactional
    public void desactivar(Long id) {
        Pelicula pelicula = peliculaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("La película no existe."));
        pelicula.setActiva(false);
        peliculaRepository.save(pelicula);
    }
}
