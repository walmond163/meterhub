package edu.testing.online.Services;

import java.util.List;

import org.springframework.stereotype.Service;

import edu.testing.online.Config.EncryptionService;
import edu.testing.online.Models.Apartment;
import edu.testing.online.Models.User;
import edu.testing.online.Models.UtilityProvider;
import edu.testing.online.Repositories.UtilityProviderRepository;

@Service
public class UtilityProviderService {
    
    private final UtilityProviderRepository repository;
    private final EncryptionService encryptionService;
    private final ApartmentService apartmentService;

    public UtilityProviderService(UtilityProviderRepository repository, 
                                  EncryptionService encryptionService,
                                  ApartmentService apartmentService) {
        this.repository = repository;
        this.encryptionService = encryptionService;
        this.apartmentService = apartmentService;
    }

    public List<UtilityProvider> findByUser(User user) {
        return repository.findByUser(user);
    }

    public UtilityProvider findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public UtilityProvider save(UtilityProvider provider, String rawPassword) {
        if (rawPassword != null && !rawPassword.isEmpty()) {
            provider.setEncryptedPassword(encryptionService.encrypt(rawPassword));
        }
        return repository.save(provider);
    }

    public String getDecryptedPassword(Long providerId) {
        UtilityProvider provider = findById(providerId);
        if (provider == null || provider.getEncryptedPassword() == null) {
            return "";
        }
        return encryptionService.decrypt(provider.getEncryptedPassword());
    }

    public UtilityProvider linkToApartment(Long providerId, Long apartmentId) {
        UtilityProvider provider = findById(providerId);
        if (provider == null) {
            throw new RuntimeException("Поставщик не найден");
        }
        if (apartmentId != null) {
            Apartment apartment = apartmentService.findById(apartmentId);
            provider.setApartment(apartment);
        } else {
            provider.setApartment(null);
        }
        return repository.save(provider);
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}