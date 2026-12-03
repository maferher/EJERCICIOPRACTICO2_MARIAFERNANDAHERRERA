package com.luciernaga.cine.controllers;

import com.luciernaga.cine.domain.Funcion;
import com.luciernaga.cine.service.FuncionService;
import com.luciernaga.cine.service.PeliculaService;
import jakarta.validation.Valid;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 *
 * @author mafer
 */
@Controller
@RequestMapping("/funcion")
public class FuncionController {

    private final FuncionService funcionService;
    private final PeliculaService peliculaService;

    public FuncionController(FuncionService funcionService, PeliculaService peliculaService) {
        this.funcionService = funcionService;
        this.peliculaService = peliculaService;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var funciones = funcionService.getFunciones();
        model.addAttribute("funciones", funciones);
        model.addAttribute("totalFunciones", funciones.size());
        model.addAttribute("peliculas", peliculaService.getPeliculasActivas());
        model.addAttribute("funcion", new Funcion());
        return "funcion/listado";
    }

    @GetMapping("/modificar/{idFuncion}")
    public String modificar(@PathVariable("idFuncion") Long idFuncion, Model model,
            RedirectAttributes redirectAttributes) {
        Optional<Funcion> funcionBuscada = funcionService.getFuncion(idFuncion);
        if (funcionBuscada.isEmpty()) {
            redirectAttributes.addFlashAttribute("avisoError", "La función no existe.");
            return "redirect:/funcion/listado";
        }
        model.addAttribute("funcion", funcionBuscada.get());
        model.addAttribute("peliculas", peliculaService.getPeliculas());
        return "funcion/modifica";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Funcion funcion, BindingResult bindingResult,
            Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            if (funcion.getId() == null) {
                redirectAttributes.addFlashAttribute("avisoError",
                        bindingResult.getFieldErrors().get(0).getDefaultMessage());
                return "redirect:/funcion/listado";
            }
            model.addAttribute("peliculas", peliculaService.getPeliculas());
            return "funcion/modifica";
        }
        try {
            funcionService.guardar(funcion);
            redirectAttributes.addFlashAttribute("avisoExito", "Función guardada correctamente.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("avisoError", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("avisoError",
                    "Ya existe una función en esa sala para la misma fecha y hora.");
        }
        return "redirect:/funcion/listado";
    }

    @PostMapping("/desactivar")
    public String desactivar(@RequestParam Long idFuncion, RedirectAttributes redirectAttributes) {
        try {
            funcionService.desactivar(idFuncion);
            redirectAttributes.addFlashAttribute("avisoExito", "Función desactivada. Su historial se conserva.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("avisoError", e.getMessage());
        }
        return "redirect:/funcion/listado";
    }
}
