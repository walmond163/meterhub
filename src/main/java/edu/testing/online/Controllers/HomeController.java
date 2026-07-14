package edu.testing.online.Controllers;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import edu.testing.online.Models.Apartment;
import edu.testing.online.Models.Meter;
import edu.testing.online.Models.Reading;
import edu.testing.online.Models.User;
import edu.testing.online.Services.AnalyticsService;
import edu.testing.online.Services.ApartmentService;
import edu.testing.online.Services.UserService;

@Controller
public class HomeController {

    private final UserService userService;
    private final ApartmentService apartmentService;
    private final AnalyticsService analyticsService;

    public HomeController(UserService userService, ApartmentService apartmentService,
                         AnalyticsService analyticsService) {
        this.userService = userService;
        this.apartmentService = apartmentService;
        this.analyticsService = analyticsService;
    }

    private User getCurrentUser(UserDetails userDetails) {
        return userService.findByEmail(userDetails.getUsername());
    }

    @GetMapping("/")
    public String index(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getCurrentUser(userDetails);
        List<Apartment> apartments = apartmentService.findAllByUser(user);
        
        int totalMeters = 0;
        int totalReadings = 0;
        int totalFixedServices = 0;
        List<Reading> latestReadings = new ArrayList<>();
        
        for (Apartment apartment : apartments) {
            totalMeters += apartment.getMeters().size();
            totalFixedServices += apartment.getFixedServices().size();
            for (Meter meter : apartment.getMeters()) {
                List<Reading> readings = meter.getReadings();
                totalReadings += readings.size();
                if (!readings.isEmpty()) {
                    latestReadings.add(readings.get(0));
                }
            }
        }
        
        latestReadings.sort(Comparator.comparing(Reading::getReadingDate).reversed());
        if (latestReadings.size() > 6) {
            latestReadings = latestReadings.subList(0, 6);
        }
        
        double currentMonthCost = analyticsService.calculateCurrentMonthCost(user);
        
        model.addAttribute("user", user);
        model.addAttribute("apartments", apartments);
        model.addAttribute("totalMeters", totalMeters);
        model.addAttribute("totalReadings", totalReadings);
        model.addAttribute("totalFixedServices", totalFixedServices);
        model.addAttribute("currentMonthCost", currentMonthCost);
        model.addAttribute("latestReadings", latestReadings);
        
        return "home/index";
    }
}