package com.luciernaga.cine.service;

import com.luciernaga.cine.domain.Funcion;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 *
 * @author mafer
 */
public interface FuncionService {

    public List<Funcion> getFunciones();

    public Optional<Funcion> getFuncion(Long id);

    public List<Funcion> buscarCartelera(LocalDate fechaInicio, LocalDate fechaFin,
            String generoSeleccionado, String textoBusqueda);

    public Map<Long, Long> calcularCuposDisponibles(List<Funcion> listaFunciones);

    public void guardar(Funcion funcion);

    public void desactivar(Long id);
}
