package edu.testing.online.Controllers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import edu.testing.online.Models.Bill;
import edu.testing.online.Models.User;
import edu.testing.online.Models.UtilityProvider;
import edu.testing.online.Services.BillService;
import edu.testing.online.Services.UtilityProviderService;
import edu.testing.online.Services.UserService;

@Controller
@RequestMapping("/bills")
public class BillController {

    private final BillService billService;
    private final UtilityProviderService providerService;
    private final UserService userService;

    public BillController(BillService billService, 
                         UtilityProviderService providerService,
                         UserService userService) {
        this.billService = billService;
        this.providerService = providerService;
        this.userService = userService;
    }

    private User getCurrentUser(UserDetails userDetails) {
        return userService.findByEmail(userDetails.getUsername());
    }

    @GetMapping
    public String listBills(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getCurrentUser(userDetails);
        billService.updateOverdueBills(user);
        
        List<Bill> bills = billService.findByUser(user);
        BigDecimal totalUnpaid = bills.stream()
            .filter(b -> b.getStatus() != Bill.BillStatus.PAID)
            .map(Bill::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        model.addAttribute("user", user);
        model.addAttribute("bills", bills);
        model.addAttribute("totalUnpaid", totalUnpaid);
        return "bills/index";
    }

    @GetMapping("/add")
    public String showAddForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getCurrentUser(userDetails);
        List<UtilityProvider> providers = providerService.findByUser(user);
        
        model.addAttribute("user", user);
        model.addAttribute("providers", providers);
        model.addAttribute("bill", new Bill());
        return "bills/form";
    }

    @PostMapping("/add")
    public String addBill(@AuthenticationPrincipal UserDetails userDetails,
                         @RequestParam Long providerId,
                         @RequestParam BigDecimal amount,
                         @RequestParam String period,
                         @RequestParam(required = false) String issueDate,
                         @RequestParam(required = false) String dueDate,
                         @RequestParam(required = false) String pdfUrl,
                         @RequestParam(required = false) String notes) {
        User user = getCurrentUser(userDetails);
        
        LocalDate issue = (issueDate != null && !issueDate.isEmpty()) 
            ? LocalDate.parse(issueDate) : LocalDate.now();
        LocalDate due = (dueDate != null && !dueDate.isEmpty()) 
            ? LocalDate.parse(dueDate) : null;
        
        billService.save(providerId, user, amount, period, issue, due, pdfUrl, notes);
        return "redirect:/bills";
    }

    @PostMapping("/pay/{id}")
    public String markAsPaid(@PathVariable Long id) {
        billService.markAsPaid(id);
        return "redirect:/bills";
    }

    @GetMapping("/delete/{id}")
    public String deleteBill(@PathVariable Long id) {
        billService.deleteById(id);
        return "redirect:/bills";
    }
}