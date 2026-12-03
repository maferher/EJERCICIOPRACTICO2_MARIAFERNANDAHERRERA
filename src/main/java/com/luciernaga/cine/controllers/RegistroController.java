package com.luciernaga.cine.controllers;

import com.luciernaga.cine.domain.Usuario;
import com.luciernaga.cine.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 *
 * @author mafer
 */
@Controller
@RequestMapping("/registro")
public class RegistroController {

    private final UsuarioService usuarioService;

    public RegistroController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "registro/nuevo";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Usuario usuario, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "registro/nuevo";
        }
        try {
            usuarioService.registrar(usuario);
        } catch (IllegalArgumentException | IllegalStateException e) {
            usuario.setPassword("");
            model.addAttribute("avisoError", e.getMessage());
            return "registro/nuevo";
        }
        return "redirect:/login?registrado=true";
    }
}
