package com.luciernaga.cine.controllers;

import com.luciernaga.cine.domain.Funcion;
import com.luciernaga.cine.service.FuncionService;
import com.luciernaga.cine.service.PeliculaService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 *
 * @author mafer
 */
@Controller
@RequestMapping("/cartelera")
public class CarteleraController {

    private final FuncionService funcionService;
    private final PeliculaService peliculaService;

    public CarteleraController(FuncionService funcionService, PeliculaService peliculaService) {
        this.funcionService = funcionService;
        this.peliculaService = peliculaService;
    }

    @GetMapping("/listado")
    public String listado(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            @RequestParam(required = false) String generoSeleccionado,
            @RequestParam(required = false) String textoBusqueda,
            Model model) {
        List<Funcion> listaFunciones;
        try {
            listaFunciones = funcionService.buscarCartelera(fechaInicio, fechaFin,
                    generoSeleccionado, textoBusqueda);
        } catch (IllegalArgumentException e) {
            listaFunciones = List.of();
            model.addAttribute("avisoError", e.getMessage());
        }
        model.addAttribute("listaFunciones", listaFunciones);
        model.addAttribute("cuposDisponibles", funcionService.calcularCuposDisponibles(listaFunciones));
        model.addAttribute("generos", peliculaService.getGeneros());
        model.addAttribute("fechaInicio", fechaInicio);
        model.addAttribute("fechaFin", fechaFin);
        model.addAttribute("generoSeleccionado", generoSeleccionado);
        model.addAttribute("textoBusqueda", textoBusqueda);
        return "cartelera/listado";
    }
}
