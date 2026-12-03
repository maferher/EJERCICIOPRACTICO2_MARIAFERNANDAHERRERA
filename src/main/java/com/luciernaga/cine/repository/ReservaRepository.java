package com.luciernaga.cine.repository;

import com.luciernaga.cine.domain.Reserva;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 *
 * @author mafer
 */
@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    public List<Reserva> findByUsuarioEmailOrderByFechaCreacionDesc(String email);

    @Query(value = "SELECT COALESCE(SUM(r.cantidad), 0) FROM Reserva r "
            + "WHERE r.funcion.id = :idFuncion AND r.estado = 'CONFIRMADA'")
    public Long sumarEntradasConfirmadas(Long idFuncion);
}
