package com.luciernaga.cine.controllers;

import com.luciernaga.cine.domain.Usuario;
import com.luciernaga.cine.service.UsuarioService;
import jakarta.validation.Valid;
import java.security.Principal;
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
@RequestMapping("/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var usuarios = usuarioService.getUsuarios();
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("totalUsuarios", usuarios.size());
        model.addAttribute("roles", usuarioService.getRoles());
        model.addAttribute("usuario", new Usuario());
        return "usuario/listado";
    }

    @GetMapping("/modificar/{idUsuario}")
    public String modificar(@PathVariable("idUsuario") Long idUsuario, Model model,
            RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuarioBuscado = usuarioService.getUsuario(idUsuario);
        if (usuarioBuscado.isEmpty()) {
            redirectAttributes.addFlashAttribute("avisoError", "El usuario no existe.");
            return "redirect:/usuario/listado";
        }
        Usuario usuario = usuarioBuscado.get();
        usuario.setPassword("");
        model.addAttribute("usuario", usuario);
        model.addAttribute("roles", usuarioService.getRoles());
        return "usuario/modifica";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Usuario usuario, BindingResult bindingResult,
            Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            if (usuario.getId() == null) {
                redirectAttributes.addFlashAttribute("avisoError",
                        bindingResult.getFieldErrors().get(0).getDefaultMessage());
                return "redirect:/usuario/listado";
            }
            model.addAttribute("roles", usuarioService.getRoles());
            return "usuario/modifica";
        }
        try {
            usuarioService.guardar(usuario);
            redirectAttributes.addFlashAttribute("avisoExito", "Usuario guardado correctamente.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("avisoError", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("avisoError", "Ya existe una cuenta con ese correo.");
        }
        return "redirect:/usuario/listado";
    }

    @PostMapping("/desactivar")
    public String desactivar(@RequestParam Long idUsuario, Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            usuarioService.desactivar(idUsuario, principal.getName());
            redirectAttributes.addFlashAttribute("avisoExito", "Usuario desactivado.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("avisoError", e.getMessage());
        }
        return "redirect:/usuario/listado";
    }
}
