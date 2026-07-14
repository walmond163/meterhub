package edu.testing.online.Services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import edu.testing.online.Config.EncryptionService;
import edu.testing.online.Models.Apartment;
import edu.testing.online.Models.FixedService;
import edu.testing.online.Repositories.FixedServiceRepository;

@Service
public class FixedServiceService {
    
    private final FixedServiceRepository repository;
    private final ApartmentService apartmentService;
    private final EncryptionService encryptionService;

    public FixedServiceService(FixedServiceRepository repository, ApartmentService apartmentService, EncryptionService encryptionService) {
        this.repository = repository;
        this.apartmentService = apartmentService;
        this.encryptionService = encryptionService;
    }

    public List<FixedService> findByApartmentId(Long apartmentId) {
        return repository.findByApartmentId(apartmentId);
    }

    public FixedService findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public FixedService findActiveService(Long apartmentId, FixedService.FixedServiceType serviceType, LocalDate date) {
        return repository.findActiveService(apartmentId, serviceType, date).orElse(null);
    }

    public BigDecimal calculateMonthlyFixedCost(Long apartmentId, LocalDate date) {
        BigDecimal total = BigDecimal.ZERO;
        
        for (FixedService.FixedServiceType type : FixedService.FixedServiceType.values()) {
            FixedService service = findActiveService(apartmentId, type, date);
            if (service != null && service.getMonthlyAmount() != null) {
                total = total.add(service.getMonthlyAmount());
            }
        }
        
        return total;
    }

    public FixedService save(Long apartmentId, FixedService.FixedServiceType serviceType,
                            BigDecimal monthlyAmount, LocalDate validFrom, LocalDate validTo, 
                            String notes, String providerUrl, String providerLogin, String rawPassword) {
        Apartment apartment = apartmentService.findById(apartmentId);
        if (apartment == null) throw new RuntimeException("Квартира не найдена");

        FixedService service = new FixedService();
        service.setApartment(apartment);
        service.setServiceType(serviceType);
        service.setMonthlyAmount(monthlyAmount);
        service.setValidFrom(validFrom);
        service.setValidTo(validTo);
        service.setNotes(notes);
        service.setProviderUrl(providerUrl);
        service.setProviderLogin(providerLogin);
        if (rawPassword != null && !rawPassword.isEmpty()) {
            service.setEncryptedProviderPassword(encryptionService.encrypt(rawPassword));
        }
        return repository.save(service);
    }

    public FixedService update(Long id, BigDecimal monthlyAmount, LocalDate validFrom, 
                              LocalDate validTo, String notes, String providerUrl, String providerLogin, String rawPassword) {
        FixedService existing = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Услуга не найдена"));

        existing.setMonthlyAmount(monthlyAmount);
        existing.setValidFrom(validFrom);
        existing.setValidTo(validTo);
        existing.setNotes(notes);
        existing.setProviderUrl(providerUrl);
        existing.setProviderLogin(providerLogin);
        if (rawPassword != null && !rawPassword.isEmpty()) {
            existing.setEncryptedProviderPassword(encryptionService.encrypt(rawPassword));
        }
        return repository.save(existing);
    }

    public void deleteById(Long id) { 
        repository.deleteById(id); 
    }

    public String getDecryptedPassword(Long serviceId) {
        FixedService service = findById(serviceId);
        if (service == null || service.getEncryptedProviderPassword() == null) return "";
        return encryptionService.decrypt(service.getEncryptedProviderPassword());
    }
}