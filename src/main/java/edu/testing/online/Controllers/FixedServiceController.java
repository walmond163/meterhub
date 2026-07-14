package edu.testing.online.Controllers;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import edu.testing.online.Models.Apartment;
import edu.testing.online.Models.FixedService;
import edu.testing.online.Models.Payment;
import edu.testing.online.Services.ApartmentService;
import edu.testing.online.Services.FixedServiceService;
import edu.testing.online.Services.PaymentService;

@Controller
@RequestMapping("/fixed-service")
public class FixedServiceController {

    private final FixedServiceService fixedServiceService;
    private final ApartmentService apartmentService;
    private final PaymentService paymentService;

    public FixedServiceController(FixedServiceService fixedServiceService, 
                                 ApartmentService apartmentService,
                                 PaymentService paymentService) {
        this.fixedServiceService = fixedServiceService;
        this.apartmentService = apartmentService;
        this.paymentService = paymentService;
    }

    private Apartment getApartmentOrThrow(Long apartmentId) {
        Apartment apartment = apartmentService.findById(apartmentId);
        if (apartment == null) {
            throw new RuntimeException("Квартира не найдена");
        }
        return apartment;
    }

    private FixedService getServiceOrThrow(Long id) {
        FixedService service = fixedServiceService.findById(id);
        if (service == null) {
            throw new RuntimeException("Услуга не найдена");
        }
        return service;
    }

    @GetMapping("/add/{apartmentId}")
    public String showAddForm(@PathVariable Long apartmentId, Model model) {
        Apartment apartment = getApartmentOrThrow(apartmentId);
        
        FixedService service = new FixedService();
        service.setValidFrom(LocalDate.now());
        
        model.addAttribute("service", service);
        model.addAttribute("apartment", apartment);
        model.addAttribute("serviceTypes", FixedService.FixedServiceType.values());
        return "fixed-service/form";
    }

    @PostMapping("/add/{apartmentId}")
    public String addService(@PathVariable Long apartmentId,
                            @RequestParam FixedService.FixedServiceType serviceType,
                            @RequestParam BigDecimal monthlyAmount,
                            @RequestParam String validFrom,
                            @RequestParam(required = false) String validTo,
                            @RequestParam(required = false) String notes,
                            @RequestParam(required = false) String providerUrl,
                            @RequestParam(required = false) String providerLogin,
                            @RequestParam(required = false) String providerPassword) {
        
        LocalDate from = LocalDate.parse(validFrom);
        LocalDate to = (validTo != null && !validTo.isEmpty()) ? LocalDate.parse(validTo) : null;
        
        fixedServiceService.save(apartmentId, serviceType, monthlyAmount, from, to, notes, 
                                 providerUrl, providerLogin, providerPassword);
        return "redirect:/apartment/" + apartmentId;
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        FixedService service = getServiceOrThrow(id);
        
        model.addAttribute("service", service);
        model.addAttribute("apartment", service.getApartment());
        model.addAttribute("serviceTypes", FixedService.FixedServiceType.values());
        return "fixed-service/edit";
    }

    @PostMapping("/edit/{id}")
    public String editService(@PathVariable Long id,
                            @RequestParam BigDecimal monthlyAmount,
                            @RequestParam String validFrom,
                            @RequestParam(required = false) String validTo,
                            @RequestParam(required = false) String notes,
                            @RequestParam(required = false) String providerUrl,
                            @RequestParam(required = false) String providerLogin,
                            @RequestParam(required = false) String providerPassword) {
        
        LocalDate from = LocalDate.parse(validFrom);
        LocalDate to = (validTo != null && !validTo.isEmpty()) ? LocalDate.parse(validTo) : null;
        
        FixedService service = fixedServiceService.update(id, monthlyAmount, from, to, notes, 
                                                          providerUrl, providerLogin, providerPassword);
        return "redirect:/apartment/" + service.getApartment().getId();
    }

    @GetMapping("/delete/{id}")
    public String deleteService(@PathVariable Long id) {
        FixedService service = getServiceOrThrow(id);
        Long apartmentId = service.getApartment().getId();
        fixedServiceService.deleteById(id);
        return "redirect:/apartment/" + apartmentId;
    }

    @GetMapping("/pay/{serviceId}")
    public String showPaymentForm(@PathVariable Long serviceId, Model model) {
        FixedService service = getServiceOrThrow(serviceId);
        
        String decryptedPassword = "";
        if (service.getEncryptedProviderPassword() != null && !service.getEncryptedProviderPassword().isEmpty()) {
            decryptedPassword = fixedServiceService.getDecryptedPassword(serviceId);
        }
        
        model.addAttribute("service", service);
        model.addAttribute("apartment", service.getApartment());
        model.addAttribute("decryptedPassword", decryptedPassword);
        return "fixed-service/payment-form";
    }

    @PostMapping("/pay/{serviceId}")
    public String processPayment(@PathVariable Long serviceId,
                                @RequestParam BigDecimal amount,
                                @RequestParam String period,
                                @RequestParam(required = false) String paymentDate,
                                @RequestParam(required = false) String notes) {
        
        paymentService.addPayment(serviceId, amount, period, paymentDate, notes);
        FixedService service = getServiceOrThrow(serviceId);
        return "redirect:/apartment/" + service.getApartment().getId();
    }

    @GetMapping("/payment/edit/{id}")
    public String showPaymentEditForm(@PathVariable Long id, Model model) {
        Payment payment = paymentService.findById(id);
        if (payment == null) {
            return "redirect:/";
        }

        model.addAttribute("payment", payment);
        model.addAttribute("service", payment.getFixedService());
        model.addAttribute("apartment", payment.getFixedService().getApartment());
        return "fixed-service/payment-edit";
    }

    @PostMapping("/payment/edit/{id}")
    public String editPayment(@PathVariable Long id,
                             @RequestParam BigDecimal amount,
                             @RequestParam String period,
                             @RequestParam(required = false) String paymentDate,
                             @RequestParam(required = false) String notes) {
        
        Long apartmentId = paymentService.updatePayment(id, amount, period, paymentDate, notes);
        return "redirect:/apartment/" + apartmentId;
    }

    @GetMapping("/password/{id}")
    @org.springframework.web.bind.annotation.ResponseBody
    public String getPassword(@PathVariable Long id) {
        return fixedServiceService.getDecryptedPassword(id);
    }

    @GetMapping("/payment/delete/{id}")
    public String deletePayment(@PathVariable Long id) {
        Payment payment = paymentService.findById(id);
        if (payment == null) {
            return "redirect:/";
        }
        Long apartmentId = payment.getFixedService().getApartment().getId();
        paymentService.deletePayment(id);
        return "redirect:/apartment/" + apartmentId;
    }
}