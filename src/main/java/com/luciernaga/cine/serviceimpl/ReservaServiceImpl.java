package com.luciernaga.cine.serviceimpl;

import com.luciernaga.cine.domain.Funcion;
import com.luciernaga.cine.domain.Reserva;
import com.luciernaga.cine.domain.Usuario;
import com.luciernaga.cine.repository.FuncionRepository;
import com.luciernaga.cine.repository.ReservaRepository;
import com.luciernaga.cine.repository.UsuarioRepository;
import com.luciernaga.cine.service.ReservaService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author mafer
 */
@Service
public class ReservaServiceImpl implements ReservaService {

    private final ReservaRepository reservaRepository;
    private final FuncionRepository funcionRepository;
    private final UsuarioRepository usuarioRepository;

    public ReservaServiceImpl(ReservaRepository reservaRepository,
            FuncionRepository funcionRepository, UsuarioRepository usuarioRepository) {
        this.reservaRepository = reservaRepository;
        this.funcionRepository = funcionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> getMisReservas(String email) {
        return reservaRepository.findByUsuarioEmailOrderByFechaCreacionDesc(email);
    }

    @Override
    @Transactional(readOnly = true)
    public Reserva getReservaPropia(Long idReserva, String email) {
        Reserva reserva = reservaRepository.findById(idReserva)
                .orElseThrow(() -> new IllegalArgumentException("La reserva no existe."));
        if (!reserva.getUsuario().getEmail().equalsIgnoreCase(email)) {
            throw new AccessDeniedException("La reserva no pertenece al usuario en sesión.");
        }
        return reserva;
    }

    @Override
    @Transactional
    public Reserva reservar(Long idFuncion, Integer entradasPedidas, String email) {
        if (entradasPedidas == null || entradasPedidas <= 0) {
            throw new IllegalArgumentException("La cantidad de entradas debe ser mayor a cero.");
        }
        Funcion funcion = funcionRepository.bloquearParaReserva(idFuncion)
                .orElseThrow(() -> new IllegalArgumentException("La función no existe."));
        if (!funcion.isActiva() || !funcion.getPelicula().isActiva()
                || !funcion.getFechaHora().isAfter(LocalDateTime.now())) {
            throw new IllegalStateException("La función no está disponible para reservar.");
        }
        long ocupadas = reservaRepository.sumarEntradasConfirmadas(idFuncion);
        long disponibles = funcion.getCapacidad() - ocupadas;
        if (entradasPedidas > disponibles) {
            throw new IllegalStateException("Solo quedan " + Math.max(0, disponibles)
                    + " entradas disponibles para esta función.");
        }
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("El usuario no existe."));
        Reserva reserva = new Reserva();
        reserva.setUsuario(usuario);
        reserva.setFuncion(funcion);
        reserva.setCantidad(entradasPedidas);
        reserva.setEstado(Reserva.CONFIRMADA);
        reserva.setFechaCreacion(LocalDateTime.now());
        return reservaRepository.save(reserva);
    }

    @Override
    @Transactional
    public void cancelar(Long idReserva, String email) {
        Reserva reserva = getReservaPropia(idReserva, email);
        if (Reserva.CANCELADA.equals(reserva.getEstado())) {
            throw new IllegalStateException("La reserva ya estaba cancelada.");
        }
        if (!reserva.getFuncion().getFechaHora().isAfter(LocalDateTime.now())) {
            throw new IllegalStateException("No se puede cancelar una función que ya inició.");
        }
        reserva.setEstado(Reserva.CANCELADA);
        reservaRepository.save(reserva);
    }
}
