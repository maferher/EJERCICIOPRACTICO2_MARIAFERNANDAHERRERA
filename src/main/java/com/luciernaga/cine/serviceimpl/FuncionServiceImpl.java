package com.luciernaga.cine.serviceimpl;

import com.luciernaga.cine.domain.Funcion;
import com.luciernaga.cine.domain.Pelicula;
import com.luciernaga.cine.repository.FuncionRepository;
import com.luciernaga.cine.repository.PeliculaRepository;
import com.luciernaga.cine.repository.ReservaRepository;
import com.luciernaga.cine.service.FuncionService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author mafer
 */
@Service
public class FuncionServiceImpl implements FuncionService {

    private final FuncionRepository funcionRepository;
    private final PeliculaRepository peliculaRepository;
    private final ReservaRepository reservaRepository;

    public FuncionServiceImpl(FuncionRepository funcionRepository,
            PeliculaRepository peliculaRepository, ReservaRepository reservaRepository) {
        this.funcionRepository = funcionRepository;
        this.peliculaRepository = peliculaRepository;
        this.reservaRepository = reservaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Funcion> getFunciones() {
        return funcionRepository.findAllByOrderByFechaHoraDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Funcion> getFuncion(Long id) {
        return funcionRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Funcion> buscarCartelera(LocalDate fechaInicio, LocalDate fechaFin,
            String generoSeleccionado, String textoBusqueda) {
        LocalDateTime ahora = LocalDateTime.now();
        boolean hayFechas = fechaInicio != null || fechaFin != null;
        boolean hayGenero = generoSeleccionado != null && !generoSeleccionado.isBlank();
        boolean hayTexto = textoBusqueda != null && !textoBusqueda.isBlank();
        if (fechaInicio != null && fechaFin != null && fechaInicio.isAfter(fechaFin)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la final.");
        }
        List<Funcion> listaFunciones;
        if (hayFechas) {
            LocalDateTime desde = fechaInicio == null ? ahora : fechaInicio.atStartOfDay();
            if (desde.isBefore(ahora)) {
                desde = ahora;
            }
            LocalDateTime hasta = fechaFin == null ? ahora.plusYears(5) : fechaFin.atTime(LocalTime.MAX);
            listaFunciones = funcionRepository
                    .findByActivaTrueAndPeliculaActivaTrueAndFechaHoraBetweenOrderByFechaHoraAsc(desde, hasta);
        } else if (hayGenero) {
            listaFunciones = funcionRepository.buscarCarteleraPorGenero(generoSeleccionado.trim(), ahora);
        } else if (hayTexto) {
            listaFunciones = funcionRepository.buscarCarteleraPorTitulo(textoBusqueda.trim(), ahora);
        } else {
            listaFunciones = funcionRepository
                    .findByActivaTrueAndPeliculaActivaTrueAndFechaHoraAfterOrderByFechaHoraAsc(ahora);
        }
        if (hayGenero) {
            listaFunciones = listaFunciones.stream()
                    .filter(f -> f.getPelicula().getGenero().equalsIgnoreCase(generoSeleccionado.trim()))
                    .toList();
        }
        if (hayTexto) {
            String textoMinuscula = textoBusqueda.trim().toLowerCase();
            listaFunciones = listaFunciones.stream()
                    .filter(f -> f.getPelicula().getTitulo().toLowerCase().contains(textoMinuscula))
                    .toList();
        }
        return listaFunciones;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, Long> calcularCuposDisponibles(List<Funcion> listaFunciones) {
        Map<Long, Long> cupos = new LinkedHashMap<>();
        for (Funcion funcion : listaFunciones) {
            long ocupadas = reservaRepository.sumarEntradasConfirmadas(funcion.getId());
            cupos.put(funcion.getId(), Math.max(0, funcion.getCapacidad() - ocupadas));
        }
        return cupos;
    }

    @Override
    @Transactional
    public void guardar(Funcion funcion) {
        if (funcion.getPelicula() == null || funcion.getPelicula().getId() == null) {
            throw new IllegalArgumentException("Debe seleccionar una película.");
        }
        Pelicula pelicula = peliculaRepository.findById(funcion.getPelicula().getId())
                .orElseThrow(() -> new IllegalArgumentException("La película seleccionada no existe."));
        if (funcion.getId() == null) {
            if (!funcion.getFechaHora().isAfter(LocalDateTime.now())) {
                throw new IllegalArgumentException("La función debe programarse en una fecha futura.");
            }
        } else {
            if (!funcionRepository.existsById(funcion.getId())) {
                throw new IllegalArgumentException("La función no existe.");
            }
            long ocupadas = reservaRepository.sumarEntradasConfirmadas(funcion.getId());
            if (funcion.getCapacidad() < ocupadas) {
                throw new IllegalArgumentException("La capacidad no puede ser menor a las "
                        + ocupadas + " entradas ya confirmadas.");
            }
        }
        funcion.setSala(funcion.getSala().trim());
        funcion.setPelicula(pelicula);
        funcionRepository.saveAndFlush(funcion);
    }

    @Override
    @Transactional
    public void desactivar(Long id) {
        Funcion funcion = funcionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("La función no existe."));
        funcion.setActiva(false);
        funcionRepository.save(funcion);
    }
}
