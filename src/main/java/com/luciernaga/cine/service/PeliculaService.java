package com.luciernaga.cine.service;

import com.luciernaga.cine.domain.Pelicula;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author mafer
 */
public interface PeliculaService {

    public List<Pelicula> getPeliculas();

    public List<Pelicula> getPeliculasActivas();

    public Optional<Pelicula> getPelicula(Long id);

    public List<String> getGeneros();

    public void guardar(Pelicula pelicula);

    public void desactivar(Long id);
}
