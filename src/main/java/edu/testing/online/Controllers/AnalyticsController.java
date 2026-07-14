package edu.testing.online.Controllers;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import edu.testing.online.Models.Apartment;
import edu.testing.online.Models.User;
import edu.testing.online.Services.AnalyticsService;
import edu.testing.online.Services.ApartmentService;
import edu.testing.online.Services.UserService;

@Controller
@RequestMapping("/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final ApartmentService apartmentService;
    private final UserService userService;

    public AnalyticsController(AnalyticsService analyticsService, 
                              ApartmentService apartmentService,
                              UserService userService) {
        this.analyticsService = analyticsService;
        this.apartmentService = apartmentService;
        this.userService = userService;
    }

    private User getCurrentUser(UserDetails userDetails) {
        return userService.findByEmail(userDetails.getUsername());
    }

    @GetMapping
    public String showOverallAnalytics(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getCurrentUser(userDetails);
        List<Apartment> apartments = apartmentService.findAllByUser(user);
        
        model.addAttribute("chartData", analyticsService.prepareOverallChartData(user));
        model.addAttribute("stats", analyticsService.calculateOverallStatistics(user));
        model.addAttribute("apartments", apartments);
        model.addAttribute("currentApartment", null);
        model.addAttribute("title", "Общая аналитика");
        
        return "analytics/index";
    }

    @GetMapping("/apartment/{id}")
    public String showApartmentAnalytics(@PathVariable Long id, 
                                        @AuthenticationPrincipal UserDetails userDetails, 
                                        Model model) {
        User user = getCurrentUser(userDetails);
        Apartment apartment = apartmentService.findById(id);
        
        if (apartment == null || apartment.getUser().getId() != user.getId()) {
            return "redirect:/analytics";
        }
        
        List<Apartment> apartments = apartmentService.findAllByUser(user);
        
        model.addAttribute("chartData", analyticsService.prepareApartmentChartData(apartment));
        model.addAttribute("stats", analyticsService.calculateApartmentStatistics(apartment));
        model.addAttribute("apartments", apartments);
        model.addAttribute("currentApartment", apartment);
        model.addAttribute("title", apartment.getAddress());
        
        return "analytics/index";
    }
}