package edu.testing.online.Controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import edu.testing.online.Models.MeterType;
import edu.testing.online.Models.Tariff;
import edu.testing.online.Services.TariffService;

@Controller
@RequestMapping("/tariffs")
public class TariffController {

    private final TariffService tariffService;

    public TariffController(TariffService tariffService) {
        this.tariffService = tariffService;
    }

    @GetMapping
    public String listTariffs(Model model) {
        model.addAttribute("tariffs", tariffService.findAll());
        model.addAttribute("meterTypes", MeterType.values());
        return "tariffs/index";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("tariff", tariffService.createNewTariff());
        model.addAttribute("meterTypes", MeterType.values());
        return "tariffs/form";
    }

    @PostMapping("/add")
    public String addTariff(@ModelAttribute Tariff tariff) {
        tariffService.save(tariff);
        return "redirect:/tariffs";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Tariff tariff = tariffService.findById(id);
        if (tariff == null) {
            return "redirect:/tariffs";
        }
        model.addAttribute("tariff", tariff);
        model.addAttribute("meterTypes", MeterType.values());
        return "tariffs/form";
    }

    @PostMapping("/edit/{id}")
    public String editTariff(@PathVariable Long id, @ModelAttribute Tariff tariff) {
        tariffService.updateTariff(id, tariff);
        return "redirect:/tariffs";
    }

    @GetMapping("/delete/{id}")
    public String deleteTariff(@PathVariable Long id) {
        tariffService.deleteById(id);
        return "redirect:/tariffs";
    }
}