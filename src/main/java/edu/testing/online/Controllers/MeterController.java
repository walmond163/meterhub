package edu.testing.online.Controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import edu.testing.online.Models.Apartment;
import edu.testing.online.Models.Meter;
import edu.testing.online.Models.MeterType;
import edu.testing.online.Services.ApartmentService;
import edu.testing.online.Services.MeterService;

@Controller
@RequestMapping("/meter")
public class MeterController {

    private final MeterService meterService;
    private final ApartmentService apartmentService;

    public MeterController(MeterService meterService, ApartmentService apartmentService) {
        this.meterService = meterService;
        this.apartmentService = apartmentService;
    }

    private Apartment getApartmentOrThrow(Long apartmentId) {
        Apartment apartment = apartmentService.findById(apartmentId);
        if (apartment == null) {
            throw new RuntimeException("Квартира не найдена");
        }
        return apartment;
    }

    @GetMapping("/add/{apartmentId}")
    public String showAddForm(@PathVariable Long apartmentId, Model model) {
        Apartment apartment = getApartmentOrThrow(apartmentId);
        
        model.addAttribute("meter", new Meter());
        model.addAttribute("apartment", apartment);
        model.addAttribute("meterTypes", MeterType.values());
        return "meter/form";
    }

    @PostMapping("/add/{apartmentId}")
    public String addMeter(@PathVariable Long apartmentId,
                          @RequestParam MeterType type,
                          @RequestParam(required = false) String meterNumber,
                          @RequestParam(required = false) String installationDate,
                          @RequestParam double initialReading,
                          @RequestParam(required = false) String notes,
                          @RequestParam(required = false) String providerUrl,
                          @RequestParam(required = false) String providerLogin,
                          @RequestParam(required = false) String providerPassword) {
        
        meterService.addMeter(apartmentId, type, meterNumber, installationDate, 
                             initialReading, notes, providerUrl, providerLogin, providerPassword);
        return "redirect:/apartment/" + apartmentId;
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Meter meter = meterService.findById(id);
        if (meter == null) {
            return "redirect:/";
        }

        model.addAttribute("meter", meter);
        model.addAttribute("apartment", meter.getApartment());
        model.addAttribute("meterTypes", MeterType.values());
        return "meter/edit";
    }

    @PostMapping("/edit/{id}")
    public String editMeter(@PathVariable Long id,
                           @RequestParam MeterType type,
                           @RequestParam(required = false) String meterNumber,
                           @RequestParam(required = false) String installationDate,
                           @RequestParam double initialReading,
                           @RequestParam(required = false) String notes,
                           @RequestParam(required = false) String providerUrl,
                           @RequestParam(required = false) String providerLogin,
                           @RequestParam(required = false) String providerPassword) {
        
        Long apartmentId = meterService.updateMeter(id, type, meterNumber, installationDate, 
                                                     initialReading, notes, providerUrl, providerLogin, providerPassword);
        return "redirect:/apartment/" + apartmentId;
    }

    @GetMapping("/delete/{id}")
    public String deleteMeter(@PathVariable Long id) {
        Long apartmentId = meterService.deleteMeterAndGetApartmentId(id);
        return "redirect:/apartment/" + apartmentId;
    }
}