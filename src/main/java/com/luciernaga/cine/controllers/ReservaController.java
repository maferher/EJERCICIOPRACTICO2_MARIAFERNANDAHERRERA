package com.luciernaga.cine.controllers;

import com.luciernaga.cine.service.ReservaService;
import java.security.Principal;
import java.time.LocalDateTime;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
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
@RequestMapping("/reserva")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping("/mis_reservas")
    public String misReservas(Model model, Principal principal) {
        model.addAttribute("misReservas", reservaService.getMisReservas(principal.getName()));
        model.addAttribute("ahora", LocalDateTime.now());
        return "reserva/mis_reservas";
    }

    @GetMapping("/detalle/{idReserva}")
    public String detalle(@PathVariable("idReserva") Long idReserva, Model model,
            Principal principal, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("reservaDetalle",
                    reservaService.getReservaPropia(idReserva, principal.getName()));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("avisoError", e.getMessage());
            return "redirect:/reserva/mis_reservas";
        }
        model.addAttribute("misReservas", reservaService.getMisReservas(principal.getName()));
        model.addAttribute("ahora", LocalDateTime.now());
        return "reserva/mis_reservas";
    }

    @PostMapping("/crear")
    public String crear(@RequestParam Long idFuncion,
            @RequestParam(required = false) Integer entradasPedidas,
            Principal principal, RedirectAttributes redirectAttributes) {
        try {
            var reserva = reservaService.reservar(idFuncion, entradasPedidas, principal.getName());
            redirectAttributes.addFlashAttribute("avisoExito", "Reserva #" + reserva.getId()
                    + " confirmada por " + reserva.getCantidad() + " entrada(s).");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("avisoError", e.getMessage());
            return "redirect:/cartelera/listado";
        }
        return "redirect:/reserva/mis_reservas";
    }

    @PostMapping("/cancelar")
    public String cancelar(@RequestParam Long idReserva, Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            reservaService.cancelar(idReserva, principal.getName());
            redirectAttributes.addFlashAttribute("avisoExito",
                    "Reserva #" + idReserva + " cancelada. El cupo quedó liberado.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("avisoError", e.getMessage());
        }
        return "redirect:/reserva/mis_reservas";
    }
}
