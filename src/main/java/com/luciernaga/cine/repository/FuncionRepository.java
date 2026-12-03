package com.luciernaga.cine.repository;

import com.luciernaga.cine.domain.Funcion;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 *
 * @author mafer
 */
@Repository
public interface FuncionRepository extends JpaRepository<Funcion, Long> {

    public List<Funcion> findByActivaTrueAndPeliculaActivaTrueAndFechaHoraAfterOrderByFechaHoraAsc(
            LocalDateTime ahora);

    public List<Funcion> findByActivaTrueAndPeliculaActivaTrueAndFechaHoraBetweenOrderByFechaHoraAsc(
            LocalDateTime desde, LocalDateTime hasta);

    @Query(value = "SELECT f FROM Funcion f "
            + "WHERE f.activa = true AND f.pelicula.activa = true "
            + "AND f.fechaHora > :ahora "
            + "AND LOWER(f.pelicula.genero) = LOWER(:genero) "
            + "ORDER BY f.fechaHora ASC")
    public List<Funcion> buscarCarteleraPorGenero(
            String genero, LocalDateTime ahora);

    @Query(value = "SELECT f FROM Funcion f "
            + "WHERE f.activa = true AND f.pelicula.activa = true "
            + "AND f.fechaHora > :ahora "
            + "AND LOWER(f.pelicula.titulo) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "ORDER BY f.fechaHora ASC")
    public List<Funcion> buscarCarteleraPorTitulo(
            String texto, LocalDateTime ahora);

    public List<Funcion> findAllByOrderByFechaHoraDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(value = "SELECT f FROM Funcion f WHERE f.id = :idFuncion")
    public Optional<Funcion> bloquearParaReserva(Long idFuncion);
}
