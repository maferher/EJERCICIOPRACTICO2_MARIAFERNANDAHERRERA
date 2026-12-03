package com.luciernaga.cine.repository;

import com.luciernaga.cine.domain.Pelicula;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 *
 * @author mafer
 */
@Repository
public interface PeliculaRepository extends JpaRepository<Pelicula, Long> {

    public List<Pelicula> findByActivaTrueOrderByTituloAsc();

    public List<Pelicula> findAllByOrderByTituloAsc();

    @Query(value = "SELECT DISTINCT p.genero FROM Pelicula p "
            + "WHERE p.activa = true ORDER BY p.genero ASC")
    public List<String> listarGenerosActivos();
}
