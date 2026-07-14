package edu.testing.online.Controllers;

import java.util.Optional;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import edu.testing.online.Models.Apartment;
import edu.testing.online.Models.FixedService;
import edu.testing.online.Models.Meter;
import edu.testing.online.Models.Reading;
import edu.testing.online.Models.User;
import edu.testing.online.Services.ApartmentService;
import edu.testing.online.Services.PaymentService;
import edu.testing.online.Services.ReadingService;
import edu.testing.online.Services.UserService;

@Controller
@RequestMapping("/apartment")
public class ApartmentController {

    private final ApartmentService apartmentService;
    private final UserService userService;
    private final ReadingService readingService;
    private final PaymentService paymentService;

    public ApartmentController(ApartmentService apartmentService, UserService userService,
                               ReadingService readingService, PaymentService paymentService) {
        this.apartmentService = apartmentService;
        this.userService = userService;
        this.readingService = readingService;
        this.paymentService = paymentService;
    }

    private User getCurrentUser(UserDetails userDetails) {
        return userService.findByEmail(userDetails.getUsername());
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("apartment", new Apartment());
        return "apartment/form";
    }

    @PostMapping("/add")
    public String addApartment(@AuthenticationPrincipal UserDetails userDetails,
                               @ModelAttribute Apartment apartment) {
        User user = getCurrentUser(userDetails);
        if (user == null) {
            return "redirect:/login";
        }
        apartmentService.addApartmentForUser(user.getId(), apartment);
        return "redirect:/";
    }

    @GetMapping("/{id}")
    public String showApartment(@PathVariable Long id, Model model) {
        Apartment apartment = apartmentService.findById(id);
        if (apartment == null) {
            return "redirect:/";
        }
        
        for (Meter meter : apartment.getMeters()) {
            Optional<Reading> latestReading = readingService.findLatestByMeterId(meter.getId());
            if (latestReading.isPresent()) {
                meter.setCurrentReading(latestReading.get().getValue());
                meter.setCurrentReadingDate(latestReading.get().getReadingDate());
            } else {
                meter.setCurrentReading(meter.getInitialReading());
                meter.setCurrentReadingDate(null);
            }
            
            double totalCost = 0;
            for (Reading reading : readingService.findAllByMeter(meter)) {
                double price = reading.getPrice() != null ? reading.getPrice() : 0.0;
                totalCost += reading.getConsumption() * price;
            }
            meter.setTotalCost(totalCost);
        }
        
        for (FixedService service : apartment.getFixedServices()) {
            service.setTotalCost(paymentService.sumAllPaymentsByService(service.getId()).doubleValue());
        }
        
        model.addAttribute("apartment", apartment);
        return "apartment/details";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Apartment apartment = apartmentService.findById(id);
        if (apartment == null) {
            return "redirect:/";
        }
        model.addAttribute("apartment", apartment);
        return "apartment/edit";
    }

    @PostMapping("/edit/{id}")
    public String editApartment(@PathVariable Long id, @ModelAttribute Apartment apartment) {
        apartmentService.updateApartment(id, apartment);
        return "redirect:/apartment/" + id;
    }

    @GetMapping("/delete/{id}")
    public String deleteApartment(@PathVariable Long id) {
        apartmentService.deleteById(id);
        return "redirect:/";
    }
}