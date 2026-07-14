package edu.testing.online.Controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import edu.testing.online.Config.EncryptionService;
import edu.testing.online.Models.Apartment;
import edu.testing.online.Models.FixedService;
import edu.testing.online.Models.Meter;
import edu.testing.online.Models.User;
import edu.testing.online.Services.ApartmentService;
import edu.testing.online.Services.MeterService;
import edu.testing.online.Services.UserService;

@Controller
@RequestMapping("/providers")
public class ProvidersController {

    private final ApartmentService apartmentService;
    private final UserService userService;
    private final MeterService meterService;
    private final EncryptionService encryptionService;

    public ProvidersController(ApartmentService apartmentService, UserService userService,
                               MeterService meterService, EncryptionService encryptionService) {
        this.apartmentService = apartmentService;
        this.userService = userService;
        this.meterService = meterService;
        this.encryptionService = encryptionService;
    }

    private User getCurrentUser(UserDetails userDetails) {
        return userService.findByEmail(userDetails.getUsername());
    }

    private String decryptPassword(String encrypted) {
        if (encrypted == null || encrypted.isEmpty()) {
            return "";
        }
        return encryptionService.decrypt(encrypted);
    }

    private boolean hasProviderData(String url, String login, String password) {
        return (url != null && !url.isEmpty()) || 
               (login != null && !login.isEmpty()) || 
               (password != null && !password.isEmpty());
    }

    private String getMeterIcon(String type) {
        switch (type) {
            case "COLD_WATER": return "💧";
            case "HOT_WATER": return "🔥";
            case "ELECTRICITY": return "⚡";
            case "HEATING": return "🔥";
            default: return "📊";
        }
    }

    @GetMapping
    public String showProviders(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getCurrentUser(userDetails);
        List<Apartment> apartments = apartmentService.findAllByUser(user);
        
        List<Map<String, Object>> apartmentsData = new ArrayList<>();
        
        for (Apartment apartment : apartments) {
            Map<String, Object> aptData = new HashMap<>();
            aptData.put("apartment", apartment);
            
            List<Map<String, Object>> providers = new ArrayList<>();
            
            for (Meter meter : apartment.getMeters()) {
                if (hasProviderData(meter.getProviderUrl(), meter.getProviderLogin(), 
                                   meter.getEncryptedProviderPassword())) {
                    Map<String, Object> provider = new HashMap<>();
                    provider.put("type", "meter");
                    provider.put("icon", getMeterIcon(meter.getType().name()));
                    provider.put("name", meter.getType().getDisplayName());
                    provider.put("meterNumber", meter.getMeterNumber());
                    provider.put("url", meter.getProviderUrl());
                    provider.put("login", meter.getProviderLogin());
                    provider.put("password", decryptPassword(meter.getEncryptedProviderPassword()));
                    provider.put("id", meter.getId());
                    providers.add(provider);
                }
            }
            
            for (FixedService service : apartment.getFixedServices()) {
                if (hasProviderData(service.getProviderUrl(), service.getProviderLogin(), 
                                   service.getEncryptedProviderPassword())) {
                    Map<String, Object> provider = new HashMap<>();
                    provider.put("type", "service");
                    provider.put("icon", service.getServiceType().getIcon());
                    provider.put("name", service.getServiceType().getDisplayName());
                    provider.put("meterNumber", null);
                    provider.put("url", service.getProviderUrl());
                    provider.put("login", service.getProviderLogin());
                    provider.put("password", decryptPassword(service.getEncryptedProviderPassword()));
                    provider.put("id", service.getId());
                    providers.add(provider);
                }
            }
            
            aptData.put("providers", providers);
            apartmentsData.add(aptData);
        }
        
        model.addAttribute("apartmentsData", apartmentsData);
        return "providers/index";
    }
}