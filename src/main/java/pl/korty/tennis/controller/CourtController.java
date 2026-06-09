package pl.korty.tennis.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.korty.tennis.entity.Court;
import pl.korty.tennis.service.CourtService;

@Controller
@RequestMapping("/courts")
public class CourtController {

    private final CourtService courtService;

    public CourtController(CourtService courtService) {
        this.courtService = courtService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("courts", courtService.findAll());
        return "courts/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("court", new Court());
        model.addAttribute("surfaces", Court.Surface.values());
        return "courts/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("court", courtService.findById(id));
        model.addAttribute("surfaces", Court.Surface.values());
        return "courts/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Court court, BindingResult result,
                       Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("surfaces", Court.Surface.values());
            return "courts/form";
        }
        courtService.save(court);
        ra.addFlashAttribute("success", "Kort został zapisany.");
        return "redirect:/courts";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        courtService.toggleActive(id);
        ra.addFlashAttribute("success", "Status kortu został zmieniony.");
        return "redirect:/courts";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            courtService.delete(id);
            ra.addFlashAttribute("success", "Kort został usunięty.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Nie można usunąć kortu z przypisanymi rezerwacjami.");
        }
        return "redirect:/courts";
    }
}
