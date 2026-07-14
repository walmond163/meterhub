package edu.testing.online.Controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import edu.testing.online.Models.Meter;
import edu.testing.online.Models.Reading;
import edu.testing.online.Services.MeterService;
import edu.testing.online.Services.ReadingService;

@Controller
@RequestMapping("/reading")
public class ReadingController {

    private final ReadingService readingService;
    private final MeterService meterService;

    public ReadingController(ReadingService readingService, MeterService meterService) {
        this.readingService = readingService;
        this.meterService = meterService;
    }

    private Meter getMeterOrThrow(Long meterId) {
        Meter meter = meterService.findById(meterId);
        if (meter == null) {
            throw new RuntimeException("Счётчик не найден");
        }
        return meter;
    }

    private String getDecryptedPassword(Meter meter) {
        if (meter.getEncryptedProviderPassword() == null || meter.getEncryptedProviderPassword().isEmpty()) {
            return "";
        }
        return meterService.getDecryptedPassword(meter.getId());
    }

    @GetMapping("/add/{meterId}")
    public String showAddForm(@PathVariable Long meterId, Model model) {
        Meter meter = getMeterOrThrow(meterId);
        
        Reading reading = new Reading();
        reading.setMeter(meter);
        
        model.addAttribute("reading", reading);
        model.addAttribute("meter", meter);
        model.addAttribute("apartment", meter.getApartment());
        model.addAttribute("decryptedPassword", getDecryptedPassword(meter));
        return "reading/form";
    }

    @PostMapping("/add/{meterId}")
    public String addReading(@PathVariable Long meterId,
                            @RequestParam double value,
                            @RequestParam Double price,
                            @RequestParam(required = false) String readingDate,
                            @RequestParam(required = false) String notes) {
        
        Long apartmentId = meterService.findById(meterId).getApartment().getId();
        readingService.addReadingByMeterId(meterId, value, price, readingDate, notes);
        return "redirect:/apartment/" + apartmentId;
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Reading reading = readingService.findById(id);
        if (reading == null) {
            return "redirect:/";
        }

        Meter meter = reading.getMeter();
        model.addAttribute("reading", reading);
        model.addAttribute("meter", meter);
        model.addAttribute("apartment", meter.getApartment());
        model.addAttribute("decryptedPassword", getDecryptedPassword(meter));
        return "reading/edit";
    }

    @PostMapping("/edit/{id}")
    public String editReading(@PathVariable Long id,
                             @RequestParam double value,
                             @RequestParam Double price,
                             @RequestParam(required = false) String readingDate,
                             @RequestParam(required = false) String notes) {
        
        Long apartmentId = readingService.updateReading(id, value, price, readingDate, notes);
        return "redirect:/apartment/" + apartmentId;
    }

    @GetMapping("/delete/{id}")
    public String deleteReading(@PathVariable Long id) {
        Long apartmentId = readingService.deleteReadingAndGetApartmentId(id);
        return "redirect:/apartment/" + apartmentId;
    }
}