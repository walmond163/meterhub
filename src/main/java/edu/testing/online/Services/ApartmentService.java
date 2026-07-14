package edu.testing.online.Services;

import java.util.List;

import org.springframework.stereotype.Service;

import edu.testing.online.Models.Apartment;
import edu.testing.online.Models.User;
import edu.testing.online.Repositories.ApartmentRepository;

@Service
public class ApartmentService {
    
    private final ApartmentRepository apartmentRepository;
    private final UserService userService;

    public ApartmentService(ApartmentRepository apartmentRepository, UserService userService) {
        this.apartmentRepository = apartmentRepository;
        this.userService = userService;
    }

    public List<Apartment> findAllByUser(User user) {
        return apartmentRepository.findByUserId(user.getId());
    }

    public Apartment findById(Long id) {
        return apartmentRepository.findById(id).orElse(null);
    }

    public void deleteById(Long id) {
        apartmentRepository.deleteById(id);
    }

    public Apartment addApartmentForUser(Long userId, Apartment apartment) {
        User user = userService.findById(userId);
        if (user == null) {
            throw new RuntimeException("Пользователь не найден");
        }
        apartment.setUser(user);
        return apartmentRepository.save(apartment);
    }

    public Apartment updateApartment(Long id, Apartment updated) {
        Apartment existing = apartmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Квартира не найдена"));
        existing.setAddress(updated.getAddress());
        existing.setAccountNumber(updated.getAccountNumber());
        existing.setManagementCompany(updated.getManagementCompany());
        existing.setManagementCompanyPhone(updated.getManagementCompanyPhone());
        existing.setNotes(updated.getNotes());
        existing.setImageUrl(updated.getImageUrl());
        return apartmentRepository.save(existing);
    }
}