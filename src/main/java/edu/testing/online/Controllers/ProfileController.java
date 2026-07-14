package edu.testing.online.Controllers;

import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import edu.testing.online.Models.User;
import edu.testing.online.Services.UserService;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    private User getCurrentUser(UserDetails userDetails) {
        return userService.findByEmail(userDetails.getUsername());
    }

    @GetMapping
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getCurrentUser(userDetails);
        Map<String, Object> stats = userService.getUserStatistics(user);
        
        model.addAttribute("user", user);
        model.addAttribute("stats", stats);
        return "profile/index";
    }

    @PostMapping("/update")
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                               @RequestParam String name,
                               @RequestParam String email,
                               @RequestParam(required = false) String phone,
                               RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(userDetails);
        
        try {
            userService.updateProfile(user, name, email, phone);
            redirectAttributes.addFlashAttribute("success", "Профиль успешно обновлён");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/profile";
    }

    @PostMapping("/change-password")
    public String changePassword(@AuthenticationPrincipal UserDetails userDetails,
                                @RequestParam String currentPassword,
                                @RequestParam String newPassword,
                                @RequestParam String confirmPassword,
                                RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(userDetails);
        
        if (newPassword.length() < 6) {
            redirectAttributes.addFlashAttribute("error", "Новый пароль должен быть не менее 6 символов");
            return "redirect:/profile";
        }
        
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Новые пароли не совпадают");
            return "redirect:/profile";
        }
        
        if (currentPassword.equals(newPassword)) {
            redirectAttributes.addFlashAttribute("error", "Новый пароль должен отличаться от текущего");
            return "redirect:/profile";
        }
        
        boolean success = userService.changePassword(user, currentPassword, newPassword);
        
        if (success) {
            redirectAttributes.addFlashAttribute("success", "Пароль успешно изменён");
        } else {
            redirectAttributes.addFlashAttribute("error", "Неверный текущий пароль");
        }
        
        return "redirect:/profile";
    }

    @PostMapping("/delete")
    public String deleteAccount(@AuthenticationPrincipal UserDetails userDetails,
                               @RequestParam String password,
                               RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(userDetails);
        
        if (!userService.checkPassword(password, user.getPassword())) {
            redirectAttributes.addFlashAttribute("error", "Неверный пароль. Удаление отменено.");
            return "redirect:/profile";
        }
        
        userService.deleteUser(user);
        redirectAttributes.addFlashAttribute("success", "Аккаунт удалён");
        return "redirect:/register";
    }
}