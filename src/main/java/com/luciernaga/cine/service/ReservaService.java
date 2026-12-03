package com.luciernaga.cine.service;

import com.luciernaga.cine.domain.Reserva;
import java.util.List;

/**
 *
 * @author mafer
 */
public interface ReservaService {

    public List<Reserva> getMisReservas(String email);

    public Reserva getReservaPropia(Long idReserva, String email);

    public Reserva reservar(Long idFuncion, Integer entradasPedidas, String email);

    public void cancelar(Long idReserva, String email);
}
