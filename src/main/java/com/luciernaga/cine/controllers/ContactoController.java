package com.luciernaga.cine.controllers;

import com.luciernaga.cine.domain.Contacto;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 *
 * @author mafer
 */
@Controller
@RequestMapping("/contacto")
public class ContactoController {

    @GetMapping("/formulario")
    public String formulario(Model model) {
        if (!model.containsAttribute("contacto")) {
            model.addAttribute("contacto", new Contacto());
        }
        return "contacto/formulario";
    }

    @PostMapping("/enviar")
    public String enviar(@Valid Contacto contacto, BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "contacto/formulario";
        }
        redirectAttributes.addFlashAttribute("avisoExito", "Gracias " + contacto.getNombre()
                + ", recibimos su mensaje sobre \"" + contacto.getAsunto()
                + "\". Le responderemos a " + contacto.getCorreo() + ".");
        return "redirect:/contacto/formulario";
    }
}
