package com.luciernaga.cine.controllers;

import com.luciernaga.cine.domain.Pelicula;
import com.luciernaga.cine.service.PeliculaService;
import jakarta.validation.Valid;
import java.util.Optional;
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
@RequestMapping("/pelicula")
public class PeliculaController {

    private final PeliculaService peliculaService;

    public PeliculaController(PeliculaService peliculaService) {
        this.peliculaService = peliculaService;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var peliculas = peliculaService.getPeliculas();
        model.addAttribute("peliculas", peliculas);
        model.addAttribute("totalPeliculas", peliculas.size());
        model.addAttribute("pelicula", new Pelicula());
        return "pelicula/listado";
    }

    @GetMapping("/modificar/{idPelicula}")
    public String modificar(@PathVariable("idPelicula") Long idPelicula, Model model,
            RedirectAttributes redirectAttributes) {
        Optional<Pelicula> peliculaBuscada = peliculaService.getPelicula(idPelicula);
        if (peliculaBuscada.isEmpty()) {
            redirectAttributes.addFlashAttribute("avisoError", "La película no existe.");
            return "redirect:/pelicula/listado";
        }
        model.addAttribute("pelicula", peliculaBuscada.get());
        return "pelicula/modifica";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Pelicula pelicula, BindingResult bindingResult,
            Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            if (pelicula.getId() == null) {
                redirectAttributes.addFlashAttribute("avisoError",
                        bindingResult.getFieldErrors().get(0).getDefaultMessage());
                return "redirect:/pelicula/listado";
            }
            return "pelicula/modifica";
        }
        try {
            peliculaService.guardar(pelicula);
            redirectAttributes.addFlashAttribute("avisoExito", "Película guardada correctamente.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("avisoError", e.getMessage());
        }
        return "redirect:/pelicula/listado";
    }

    @PostMapping("/desactivar")
    public String desactivar(@RequestParam Long idPelicula, RedirectAttributes redirectAttributes) {
        try {
            peliculaService.desactivar(idPelicula);
            redirectAttributes.addFlashAttribute("avisoExito", "Película desactivada.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("avisoError", e.getMessage());
        }
        return "redirect:/pelicula/listado";
    }
}
