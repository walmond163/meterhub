package edu.testing.online.Services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import edu.testing.online.Models.Apartment;
import edu.testing.online.Models.Bill;
import edu.testing.online.Models.User;
import edu.testing.online.Repositories.ApartmentRepository;
import edu.testing.online.Repositories.BillRepository;
import edu.testing.online.Repositories.UserRepository;

@Service
public class UserService {
    
    private final UserRepository userRepository;
    private final ApartmentRepository apartmentRepository;
    private final BillRepository billRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, 
                      ApartmentRepository apartmentRepository,
                      BillRepository billRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.apartmentRepository = apartmentRepository;
        this.billRepository = billRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public User save(User user) {
        return userRepository.save(user);
    }

    public User registerUser(String email, String password, String name, String phone) {
        if (existsByEmail(email)) {
            throw new RuntimeException("Пользователь с таким email уже существует");
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setName(name);
        user.setPhone(phone);
        user.setRole("ROLE_USER");
        return userRepository.save(user);
    }

    public boolean checkPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    public User updateProfile(User user, String newName, String newEmail, String newPhone) {
        if (!user.getEmail().equals(newEmail) && existsByEmail(newEmail)) {
            throw new RuntimeException("Этот email уже используется другим пользователем");
        }
        
        user.setName(newName);
        user.setEmail(newEmail);
        user.setPhone(newPhone);
        
        return userRepository.save(user);
    }

    public boolean changePassword(User user, String currentPassword, String newPassword) {
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            return false;
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return true;
    }

    public Map<String, Object> getUserStatistics(User user) {
        Map<String, Object> stats = new HashMap<>();
        
        List<Apartment> apartments = apartmentRepository.findByUserId(user.getId());
        int totalMeters = 0;
        for (Apartment apartment : apartments) {
            totalMeters += apartment.getMeters().size();
        }
        
        List<Bill> bills = billRepository.findByUserOrderByDueDateAsc(user);
        long unpaidBills = bills.stream()
            .filter(b -> b.getStatus() != Bill.BillStatus.PAID)
            .count();
        
        stats.put("apartmentsCount", apartments.size());
        stats.put("metersCount", totalMeters);
        stats.put("billsCount", bills.size());
        stats.put("unpaidBillsCount", unpaidBills);
        
        return stats;
    }

    public void deleteUser(User user) {
        userRepository.delete(user);
    }
}