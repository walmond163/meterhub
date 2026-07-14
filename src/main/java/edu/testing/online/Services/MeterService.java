package edu.testing.online.Services;

import java.time.LocalDate;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import edu.testing.online.Config.EncryptionService;
import edu.testing.online.Models.Apartment;
import edu.testing.online.Models.Meter;
import edu.testing.online.Models.MeterType;
import edu.testing.online.Repositories.MeterRepository;

@Service
public class MeterService {
    
    private final MeterRepository meterRepository;
    private final ApartmentService apartmentService;
    private final EncryptionService encryptionService;

    public MeterService(MeterRepository meterRepository, ApartmentService apartmentService, 
                       @Lazy EncryptionService encryptionService) {
        this.meterRepository = meterRepository;
        this.apartmentService = apartmentService;
        this.encryptionService = encryptionService;
    }

    public Meter findById(Long id) {
        return meterRepository.findById(id).orElse(null);
    }

    public Meter addMeter(Long apartmentId, MeterType type, String meterNumber, 
                         String installationDateStr, double initialReading,
                         String notes, String providerUrl, String providerLogin, String rawPassword) {
        Apartment apartment = apartmentService.findById(apartmentId);
        if (apartment == null) throw new RuntimeException("Квартира не найдена");

        Meter meter = new Meter();
        meter.setApartment(apartment);
        meter.setType(type);
        meter.setMeterNumber(meterNumber);
        meter.setInitialReading(initialReading);
        meter.setNotes(notes);
        meter.setProviderUrl(providerUrl);
        meter.setProviderLogin(providerLogin);
        
        if (installationDateStr != null && !installationDateStr.isEmpty()) {
            meter.setInstallationDate(LocalDate.parse(installationDateStr));
        }
        
        if (rawPassword != null && !rawPassword.isEmpty()) {
            meter.setEncryptedProviderPassword(encryptionService.encrypt(rawPassword));
        }
        
        return meterRepository.save(meter);
    }

    public Long updateMeter(Long id, MeterType type, String meterNumber, 
                           String installationDateStr, double initialReading,
                           String notes, String providerUrl, String providerLogin, String rawPassword) {
        Meter existing = meterRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Счётчик не найден"));

        existing.setType(type);
        existing.setMeterNumber(meterNumber);
        existing.setInitialReading(initialReading);
        existing.setNotes(notes);
        existing.setProviderUrl(providerUrl);
        existing.setProviderLogin(providerLogin);
        
        if (installationDateStr != null && !installationDateStr.isEmpty()) {
            existing.setInstallationDate(LocalDate.parse(installationDateStr));
        }
        
        if (rawPassword != null && !rawPassword.isEmpty()) {
            existing.setEncryptedProviderPassword(encryptionService.encrypt(rawPassword));
        }
        
        meterRepository.save(existing);
        return existing.getApartment().getId();
    }

    public Long deleteMeterAndGetApartmentId(Long id) {
        Meter meter = meterRepository.findById(id).orElse(null);
        if (meter == null) return null;
        Long apartmentId = meter.getApartment().getId();
        meterRepository.deleteById(id);
        return apartmentId;
    }

    public String getDecryptedPassword(Long meterId) {
        Meter meter = findById(meterId);
        if (meter == null || meter.getEncryptedProviderPassword() == null) return "";
        return encryptionService.decrypt(meter.getEncryptedProviderPassword());
    }
}