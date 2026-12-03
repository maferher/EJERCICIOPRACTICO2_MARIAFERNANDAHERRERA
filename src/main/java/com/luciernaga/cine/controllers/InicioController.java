package com.luciernaga.cine.controllers;

import com.luciernaga.cine.service.FuncionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 *
 * @author mafer
 */
@Controller
public class InicioController {

    private final FuncionService funcionService;

    public InicioController(FuncionService funcionService) {
        this.funcionService = funcionService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        var proximasFunciones = funcionService.buscarCartelera(null, null, null, null)
                .stream().limit(3).toList();
        model.addAttribute("proximasFunciones", proximasFunciones);
        return "index";
    }

    @RequestMapping("/acceso_denegado")
    public String accesoDenegado() {
        return "acceso_denegado";
    }
}
